package com.medicare.hospital.models;

import java.io.Serializable;

public class User implements Serializable {
    private String uid;
    private String email;
    private String fullName;
    private String role; // "patient", "doctor", "admin"
    private String phone;
    private String photoUrl;
    private boolean emailVerified;
    private boolean active;
    private long createdAt;
    private long updatedAt;

    public User() {}

    public User(String uid, String email, String fullName, String role, String phone) {
        this.uid = uid;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.phone = phone;
        this.photoUrl = "";
        this.emailVerified = false;
        this.active = true;
        this.createdAt = System.currentTimeMillis();
        this.updatedAt = System.currentTimeMillis();
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getPhotoUrl() { return photoUrl; }
    public void setPhotoUrl(String photoUrl) { this.photoUrl = photoUrl; }
    public boolean isEmailVerified() { return emailVerified; }
    public void setEmailVerified(boolean emailVerified) { this.emailVerified = emailVerified; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }
}
