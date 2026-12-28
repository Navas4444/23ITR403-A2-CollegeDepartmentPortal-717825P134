package com.college.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name="departments")
public class Department {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
    @NotBlank @Column(unique=true,nullable=false,length=100) @Size(max=100) private String name;
    @NotBlank @Size(max=100) @Column(nullable=false,length=100) private String hod;
    @NotBlank @Size(max=50) @Column(nullable=false,length=50) private String block;
    @OneToMany(mappedBy="department") private java.util.List<Course> courses;

    public Integer getId() { return id; }
    public void setId(Integer value) { id = value; }
    public String getName() { return name; }
    public void setName(String value) { name = value; }
    public String getHod() { return hod; }
    public void setHod(String value) { hod = value; }
    public String getBlock() { return block; }
    public void setBlock(String value) { block = value; }
    public java.util.List<Course> getCourses() { return courses; }
    public void setCourses(java.util.List<Course> value) { courses = value; }
}
