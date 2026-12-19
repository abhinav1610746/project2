package com.medicare.hospital.models;

import java.io.Serializable;

public class Medicine implements Serializable {
    private String medicineId;
    private String name;
    private String category; // Antibiotic, Analgesic, Cardiac, Diabetes, Vitamin, Emergency
    private String manufacturer;
    private double price;
    private int stockQuantity;
    private int reorderLevel;
    private String expiryDate; // yyyy-MM-dd
    private String unit; // Tablets, Bottles, Vials, Strips
    private long updatedAt;

    public Medicine() {}

    public String getMedicineId() { return medicineId; }
    public void setMedicineId(String medicineId) { this.medicineId = medicineId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public int getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(int stockQuantity) { this.stockQuantity = stockQuantity; }
    public int getReorderLevel() { return reorderLevel; }
    public void setReorderLevel(int reorderLevel) { this.reorderLevel = reorderLevel; }
    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
    public String getUnit() { return unit; }
    public void setUnit(String unit) { this.unit = unit; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public boolean isLowStock() {
        return stockQuantity <= reorderLevel;
    }
}
