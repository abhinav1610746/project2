package com.medicare.hospital.models;

import java.io.Serializable;

public class Department implements Serializable {
    private String departmentId;
    private String name;
    private String description;
    private String headDoctor;
    private String colorHex;
    private int doctorCount;
    private int floor;
    private boolean active;

    public Department() {}

    public Department(String id, String name, String description, String headDoctor, String colorHex, int doctorCount, int floor) {
        this.departmentId = id;
        this.name = name;
        this.description = description;
        this.headDoctor = headDoctor;
        this.colorHex = colorHex;
        this.doctorCount = doctorCount;
        this.floor = floor;
        this.active = true;
    }

    public String getDepartmentId() { return departmentId; }
    public void setDepartmentId(String departmentId) { this.departmentId = departmentId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getHeadDoctor() { return headDoctor; }
    public void setHeadDoctor(String headDoctor) { this.headDoctor = headDoctor; }
    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }
    public int getDoctorCount() { return doctorCount; }
    public void setDoctorCount(int doctorCount) { this.doctorCount = doctorCount; }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
