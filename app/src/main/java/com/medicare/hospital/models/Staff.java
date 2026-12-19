package com.medicare.hospital.models;

import java.io.Serializable;

public class Staff implements Serializable {
    private String staffId;
    private String fullName;
    private String roleTitle; // Nurse, Receptionist, Lab Technician, Pharmacist, Security
    private String departmentName;
    private String phone;
    private String email;
    private String shiftSchedule; // e.g. "Morning 07:00-15:00"
    private boolean active;
    private long joinedAt;

    public Staff() {}

    public String getStaffId() { return staffId; }
    public void setStaffId(String staffId) { this.staffId = staffId; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRoleTitle() { return roleTitle; }
    public void setRoleTitle(String roleTitle) { this.roleTitle = roleTitle; }
    public String getDepartmentName() { return departmentName; }
    public void setDepartmentName(String departmentName) { this.departmentName = departmentName; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getShiftSchedule() { return shiftSchedule; }
    public void setShiftSchedule(String shiftSchedule) { this.shiftSchedule = shiftSchedule; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public long getJoinedAt() { return joinedAt; }
    public void setJoinedAt(long joinedAt) { this.joinedAt = joinedAt; }
}
