package com.college.service;

import com.college.model.Department;
import com.college.repository.CourseRepository;
import com.college.repository.DepartmentRepository;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;

/**
 * Run as a Java application in Eclipse, or from the project root with JDK 17/21:
 * mvn test-compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.classpathScope=test -Dexec.mainClass=com.college.service.DepartmentDeletionChecks
 * Tests the service rule with in-memory repositories, without Spring or MySQL startup.
 */
public final class DepartmentDeletionChecks {
    private final Map<Integer, Department> departments = new HashMap<>();
    private final Map<Integer, Integer> courseOwners = new HashMap<>();
    private int deleteCalls;

    private PortalService service() {
        var loader = getClass().getClassLoader();
        var departmentRepo = (DepartmentRepository) Proxy.newProxyInstance(loader,
            new Class<?>[]{DepartmentRepository.class}, (proxy, method, args) -> switch (method.getName()) {
                case "findById" -> Optional.ofNullable(departments.get(args[0]));
                case "delete" -> {
                    deleteCalls++;
                    Department target = (Department) args[0];
                    if (!departments.remove(target.getId(), target))
                        throw new AssertionError("Unexpected deletion target");
                    yield null;
                }
                default -> throw new AssertionError(method);
            });
        var courseRepo = (CourseRepository) Proxy.newProxyInstance(loader,
            new Class<?>[]{CourseRepository.class}, (proxy, method, args) -> {
                if (!method.getName().equals("existsByDepartmentId"))
                    throw new AssertionError("Unexpected course operation: " + method);
                return courseOwners.containsValue(args[0]);
            });
        return new PortalService(departmentRepo, courseRepo);
    }

    private void blocked(PortalService service, int id) {
        int before = deleteCalls;
        try {
            service.deleteDepartment(id);
            throw new AssertionError("Deleted a department with linked courses");
        } catch (IllegalArgumentException expected) {
            if (expected.getMessage() == null || !expected.getMessage().contains("courses"))
                throw new AssertionError("Missing course guidance", expected);
        }
        if (deleteCalls != before || !departments.containsKey(id))
            throw new AssertionError("A blocked operation attempted a delete");
    }

    private void run() {
        for (int id : new int[]{7, 42}) {
            Department department = new Department();
            department.setId(id);
            departments.put(id, department);
        }
        courseOwners.put(101, 7);
        courseOwners.put(102, 7);
        PortalService service = service();
        blocked(service, 7);
        courseOwners.put(101, 42);
        blocked(service, 7); // One course still belongs to department 7.
        blocked(service, 42);
        courseOwners.remove(102);
        service.deleteDepartment(7);
        if (deleteCalls != 1 || departments.containsKey(7) || !departments.containsKey(42))
            throw new AssertionError("Only the empty department should be deleted");
        blocked(service, 42);
        try {
            service.deleteDepartment(7);
            throw new AssertionError("Missing department accepted");
        } catch (NoSuchElementException expected) {
            if (deleteCalls != 1) throw new AssertionError("Repeated delete reached the repository");
        }
        if (!courseOwners.equals(Map.of(101, 42)))
            throw new AssertionError("Linked course was modified");
    }

    public static void main(String[] args) {
        new DepartmentDeletionChecks().run();
        System.out.println("Department deletion regression checks passed.");
    }
}
