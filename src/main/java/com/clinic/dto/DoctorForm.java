package com.clinic.dto;

import com.clinic.model.Doctor;

public class DoctorForm {

    private String name;
    private String specialty;
    private String departmentId;
    private String image;

    public DoctorForm() {
    }

    public DoctorForm(String name, String specialty, String departmentId, String image) {
        this.name = name;
        this.specialty = specialty;
        this.departmentId = departmentId;
        this.image = image;
    }

    public static DoctorForm fromDoctor(Doctor doctor) {
        return new DoctorForm(
                doctor.getName(),
                doctor.getSpecialty(),
                doctor.getDepartmentId(),
                doctor.getImage()
        );
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getSpecialty() {
        return specialty;
    }

    public void setSpecialty(String specialty) {
        this.specialty = specialty;
    }

    public String getDepartmentId() {
        return departmentId;
    }

    public void setDepartmentId(String departmentId) {
        this.departmentId = departmentId;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}
