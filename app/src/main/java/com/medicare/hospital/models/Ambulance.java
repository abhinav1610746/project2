package com.medicare.hospital.models;

import java.io.Serializable;

public class Ambulance implements Serializable {
    private String ambulanceId;
    private String vehicleNumber;
    private String type; // ALS (Advanced Life Support), BLS (Basic Life Support), ICU Mobile
    private String driverName;
    private String driverPhone;
    private String status; // available, on_duty, maintenance
    private String currentLocation;

    public Ambulance() {}

    public String getAmbulanceId() { return ambulanceId; }
    public void setAmbulanceId(String ambulanceId) { this.ambulanceId = ambulanceId; }
    public String getVehicleNumber() { return vehicleNumber; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getDriverName() { return driverName; }
    public void setDriverName(String driverName) { this.driverName = driverName; }
    public String getDriverPhone() { return driverPhone; }
    public void setDriverPhone(String driverPhone) { this.driverPhone = driverPhone; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(String currentLocation) { this.currentLocation = currentLocation; }
}
