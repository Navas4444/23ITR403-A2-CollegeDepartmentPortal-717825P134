package com.college.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

@Entity
@Table(name="courses")
public class Course {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Integer id;
    @NotBlank @Size(max=20) @Column(unique=true,nullable=false,length=20) private String code;
    @NotBlank @Size(max=100) @Column(nullable=false,length=100) private String title;
    @NotNull @Column(nullable=false) private Integer credits;
    @NotNull @Min(1) @Max(8) @Column(nullable=false) private Integer semester;
    @NotBlank @Size(max=20) @Column(nullable=false,length=20) private String room;
    @NotNull @Min(1) @Max(120) @Column(nullable=false) private Integer capacity;
    @NotNull @ManyToOne @JoinColumn(name="department_id",nullable=false) private Department department;

    public Integer getId() { return id; }
    public void setId(Integer value) { id = value; }
    public String getCode() { return code; }
    public void setCode(String value) { code = value; }
    public String getTitle() { return title; }
    public void setTitle(String value) { title = value; }
    public Integer getCredits() { return credits; }
    public void setCredits(Integer value) { credits = value; }
    public Integer getSemester() { return semester; }
    public void setSemester(Integer value) { semester = value; }
    public String getRoom() { return room; }
    public void setRoom(String value) { room = value; }
    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer value) { capacity = value; }
    public Department getDepartment() { return department; }
    public void setDepartment(Department value) { department = value; }
}
