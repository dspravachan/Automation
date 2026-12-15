package com.placement.dto;

import com.placement.entity.StudentProfile;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public class StudentProfileForm {

    @NotBlank(message = "Register number is required")
    @Size(max = 30, message = "Register number is too long")
    private String registerNumber;

    @NotBlank(message = "Department is required")
    @Size(max = 100)
    private String department;

    @NotBlank(message = "Semester is required")
    @Pattern(regexp = "^[1-8]$", message = "Semester must be between 1 and 8")
    private String semester;

    @NotNull(message = "CGPA is required")
    @DecimalMin(value = "0.00", message = "CGPA cannot be below 0")
    @DecimalMax(value = "10.00", message = "CGPA cannot exceed 10")
    private BigDecimal cgpa;

    @Size(max = 1000, message = "Skills cannot exceed 1000 characters")
    private String skills;

    public static StudentProfileForm from(StudentProfile profile) {
        StudentProfileForm form = new StudentProfileForm();

        form.setRegisterNumber(profile.getRegisterNumber());
        form.setDepartment(profile.getDepartment());
        form.setSemester(profile.getSemester());
        form.setCgpa(profile.getCgpa());
        form.setSkills(profile.getSkills());

        return form;
    }

    public String getRegisterNumber() {
        return registerNumber;
    }

    public void setRegisterNumber(String registerNumber) {
        this.registerNumber = registerNumber;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getSemester() {
        return semester;
    }

    public void setSemester(String semester) {
        this.semester = semester;
    }

    public BigDecimal getCgpa() {
        return cgpa;
    }

    public void setCgpa(BigDecimal cgpa) {
        this.cgpa = cgpa;
    }

    public String getSkills() {
        return skills;
    }

    public void setSkills(String skills) {
        this.skills = skills;
    }
}