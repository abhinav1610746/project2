package com.medicare.hospital.models;

import java.io.Serializable;

public class Admission implements Serializable {
    private String admissionId;
    private String patientId;
    private String patientName;
    private String doctorId;
    private String doctorName;
    private String bedId;
    private String bedNumber;
    private String wardName;
    private String reason;
    private String admittedDate;
    private String dischargedDate;
    private String status; // active, discharged
    private long admittedAt;
    private long dischargedAt;

    public Admission() {}

    public String getAdmissionId() { return admissionId; }
    public void setAdmissionId(String admissionId) { this.admissionId = admissionId; }
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getBedId() { return bedId; }
    public void setBedId(String bedId) { this.bedId = bedId; }
    public String getBedNumber() { return bedNumber; }
    public void setBedNumber(String bedNumber) { this.bedNumber = bedNumber; }
    public String getWardName() { return wardName; }
    public void setWardName(String wardName) { this.wardName = wardName; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public String getAdmittedDate() { return admittedDate; }
    public void setAdmittedDate(String admittedDate) { this.admittedDate = admittedDate; }
    public String getDischargedDate() { return dischargedDate; }
    public void setDischargedDate(String dischargedDate) { this.dischargedDate = dischargedDate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public long getAdmittedAt() { return admittedAt; }
    public void setAdmittedAt(long admittedAt) { this.admittedAt = admittedAt; }
    public long getDischargedAt() { return dischargedAt; }
    public void setDischargedAt(long dischargedAt) { this.dischargedAt = dischargedAt; }
}
