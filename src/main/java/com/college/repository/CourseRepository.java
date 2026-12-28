package com.college.repository;

import com.college.model.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.domain.*;
import org.springframework.data.repository.query.Param;

public interface CourseRepository extends JpaRepository<Course,Integer> {
    @EntityGraph(attributePaths="department")
    @Query("select c from Course c where locate(lower(:q),lower(c.title)) > 0 or locate(lower(:q),lower(c.department.name)) > 0")
    Page<Course> search(@Param("q") String q, Pageable page);
    boolean existsByDepartmentId(Integer id);
    java.util.List<Course> findByDepartmentIdOrderByCode(Integer id);
}
