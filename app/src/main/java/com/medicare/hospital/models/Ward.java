package com.medicare.hospital.models;

import java.io.Serializable;

public class Ward implements Serializable {
    private String wardId;
    private String name; // General Ward, Private Ward, ICU, Emergency Ward
    private String type;
    private int floor;
    private int totalBeds;
    private double dailyRate;

    public Ward() {}

    public Ward(String wardId, String name, String type, int floor, int totalBeds, double dailyRate) {
        this.wardId = wardId;
        this.name = name;
        this.type = type;
        this.floor = floor;
        this.totalBeds = totalBeds;
        this.dailyRate = dailyRate;
    }

    public String getWardId() { return wardId; }
    public void setWardId(String wardId) { this.wardId = wardId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public int getFloor() { return floor; }
    public void setFloor(int floor) { this.floor = floor; }
    public int getTotalBeds() { return totalBeds; }
    public void setTotalBeds(int totalBeds) { this.totalBeds = totalBeds; }
    public double getDailyRate() { return dailyRate; }
    public void setDailyRate(double dailyRate) { this.dailyRate = dailyRate; }
}
