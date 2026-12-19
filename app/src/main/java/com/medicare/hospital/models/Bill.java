package com.medicare.hospital.models;

import java.io.Serializable;

public class Bill implements Serializable {
    private String billId;
    private String invoiceNumber;
    private String patientId;
    private String patientName;
    private String appointmentId;
    private double consultationCharges;
    private double medicineCharges;
    private double laboratoryCharges;
    private double roomCharges;
    private double treatmentCharges;
    private double totalAmount;
    private String paymentStatus; // pending, paid
    private String paymentMethod; // cash, simulated_online
    private String billDate;
    private String notes;
    private long createdAt;
    private long paidAt;

    public Bill() {}

    public void recalculateTotal() {
        this.totalAmount = consultationCharges + medicineCharges + laboratoryCharges + roomCharges + treatmentCharges;
    }

    public String getBillId() { return billId; }
    public void setBillId(String billId) { this.billId = billId; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getAppointmentId() { return appointmentId; }
    public void setAppointmentId(String appointmentId) { this.appointmentId = appointmentId; }
    public double getConsultationCharges() { return consultationCharges; }
    public void setConsultationCharges(double consultationCharges) { this.consultationCharges = consultationCharges; }
    public double getMedicineCharges() { return medicineCharges; }
    public void setMedicineCharges(double medicineCharges) { this.medicineCharges = medicineCharges; }
    public double getLaboratoryCharges() { return laboratoryCharges; }
    public void setLaboratoryCharges(double laboratoryCharges) { this.laboratoryCharges = laboratoryCharges; }
    public double getRoomCharges() { return roomCharges; }
    public void setRoomCharges(double roomCharges) { this.roomCharges = roomCharges; }
    public double getTreatmentCharges() { return treatmentCharges; }
    public void setTreatmentCharges(double treatmentCharges) { this.treatmentCharges = treatmentCharges; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getBillDate() { return billDate; }
    public void setBillDate(String billDate) { this.billDate = billDate; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getPaidAt() { return paidAt; }
    public void setPaidAt(long paidAt) { this.paidAt = paidAt; }
}
