package com.college.service;

import com.college.model.Course;
import com.college.model.Department;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * AI-assisted validation checks generated with ChatGPT Codex.
 * Run from the project root without a database or web server:
 * mvn test-compile org.codehaus.mojo:exec-maven-plugin:3.5.0:java -Dexec.classpathScope=test -Dexec.mainClass=com.college.service.PortalValidationChecks
 * Or run this class as a Java application in Eclipse.
 */
public final class PortalValidationChecks {
    private static int checks;

    private static void expect(Validator validator, Object model, String... fields) {
        var actual = validator.validate(model).stream()
            .map(v -> v.getPropertyPath().toString()).collect(Collectors.toSet());
        if (!actual.equals(Set.of(fields))) {
            throw new AssertionError("Expected " + Set.of(fields) + ", got " + actual);
        }
        checks++;
    }

    private static void rejectCredits(Course course, Integer credits) {
        course.setCredits(credits);
        // Invalid credits must be rejected before either repository is accessed.
        PortalService service = new PortalService(null, null);
        try {
            service.save(course);
            throw new AssertionError("Accepted invalid credits " + credits);
        } catch (IllegalArgumentException expected) {
            if (!"Credits must be between 1 and 5.".equals(expected.getMessage())) throw expected;
            checks++;
        }
    }

    public static void main(String[] args) {
        checks = 0;
        try (var factory = Validation.buildDefaultValidatorFactory()) {
            Validator v = factory.getValidator();
            Department d = new Department();
            expect(v, d, "name", "hod", "block");
            d.setName("Computer Science");
            d.setHod("Demo");
            d.setBlock("A".repeat(50));
            expect(v, d);
            d.setBlock("A".repeat(51));
            expect(v, d, "block");
            d.setBlock("A");

            Course c = new Course();
            expect(v, c, "code", "title", "room", "credits", "capacity", "semester", "department");
            c.setCode("CS101");
            c.setTitle("Programming");
            c.setCredits(3);
            c.setSemester(1);
            c.setCapacity(1);
            c.setRoom("R".repeat(20));
            c.setDepartment(d);
            expect(v, c);
            c.setSemester(8);
            c.setCapacity(120);
            expect(v, c);
            for (int capacity : new int[]{0, 121}) {
                c.setCapacity(capacity);
                expect(v, c, "capacity");
            }
            c.setCapacity(60);
            for (int semester : new int[]{0, 9}) {
                c.setSemester(semester);
                expect(v, c, "semester");
            }
            c.setSemester(4);
            for (String room : new String[]{"  ", "R".repeat(21)}) {
                c.setRoom(room);
                expect(v, c, "room");
            }
            c.setRoom("A201");
            c.setDepartment(null);
            expect(v, c, "department");
            c.setDepartment(d);
            c.setCode("X".repeat(21));
            c.setTitle(" ");
            expect(v, c, "code", "title");
            c.setCode("CS101");
            c.setTitle("Programming");
            expect(v, c);
            for (Integer value : new Integer[]{null, 0, 6}) rejectCredits(c, value);
        }
        System.out.println("Passed " + checks + " portal validation checks.");
    }
}
