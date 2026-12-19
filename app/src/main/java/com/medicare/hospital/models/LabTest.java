package com.medicare.hospital.models;

import java.io.Serializable;

public class LabTest implements Serializable {
    private String testId;
    private String name;
    private String category; // Pathology, Radiology, Biochemistry, Microbiology
    private double price;
    private String normalRange;
    private String turnaroundTime; // e.g., "6 hours"
    private boolean active;

    public LabTest() {}

    public String getTestId() { return testId; }
    public void setTestId(String testId) { this.testId = testId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getNormalRange() { return normalRange; }
    public void setNormalRange(String normalRange) { this.normalRange = normalRange; }
    public String getTurnaroundTime() { return turnaroundTime; }
    public void setTurnaroundTime(String turnaroundTime) { this.turnaroundTime = turnaroundTime; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
