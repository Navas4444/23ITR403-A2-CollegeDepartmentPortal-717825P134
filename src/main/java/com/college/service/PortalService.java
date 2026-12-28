package com.college.service;

import com.college.model.*;
import com.college.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.data.domain.*;
import java.util.List;

@Service
@Transactional
public class PortalService {
    private final DepartmentRepository departments;
    private final CourseRepository courses;

    public PortalService(DepartmentRepository departments, CourseRepository courses) {
        this.departments=departments;
        this.courses=courses;
    }

    public List<Department> departments() { return departments.findAll(Sort.by("name")); }
    public Department department(int id) { return departments.findById(id).orElseThrow(); }
    public Course course(int id) { return courses.findById(id).orElseThrow(); }
    public List<Course> children(int id) { return courses.findByDepartmentIdOrderByCode(id); }

    public Page<Course> search(String q,int page,boolean baseline) {
        Sort order = Sort.by("code");
        Pageable request = baseline ? Pageable.unpaged(order) : PageRequest.of(Math.max(0,page),20,order);
        return courses.search(q.strip(),request);
    }

    public void save(Course c) {
        if (c.getCredits()==null || c.getCredits()<1 || c.getCredits()>5)
            throw new IllegalArgumentException("Credits must be between 1 and 5.");
        if (c.getId()!=null) course(c.getId());
        c.setDepartment(department(c.getDepartment().getId()));
        courses.saveAndFlush(c);
    }

    public void save(Department d) {
        Department target = d.getId()==null ? new Department() : department(d.getId());
        target.setName(d.getName());
        target.setHod(d.getHod());
        target.setBlock(d.getBlock());
        departments.saveAndFlush(target);
    }

    public void deleteDepartment(int id) {
        if (courses.existsByDepartmentId(id))
            throw new IllegalArgumentException("Move or delete this department’s courses first.");
        departments.delete(department(id));
    }

    public void deleteCourse(int id) { courses.delete(course(id)); }
}
