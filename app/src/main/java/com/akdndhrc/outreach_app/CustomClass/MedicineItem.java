package com.akdndhrc.outreach_app.CustomClass;

public class MedicineItem {
    private String uid;
    private String itemName;
    private double price;
    private String expiryDate;
    private int quantity;
    private String batchNumber;
    private String itemCode;
    private String itemUnit;


    public MedicineItem(String uid, String itemName, double price, String expiryDate, String batchNumber, String itemCode,String itemUnit) {
        this.uid = uid;
        this.itemName = itemName;
        this.price = price;
        this.expiryDate = expiryDate;
        this.quantity = 0; // Default quantity
        this.batchNumber = batchNumber;
        this.itemCode = itemCode;
        this.itemUnit = itemUnit;
    }

    public String getUid() {
        return uid;
    }

    public String getItemName() {
        return itemName;
    }

    public double getPrice() {
        return price;
    }

    public String getExpiryDate() {
        return expiryDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public String getBatchNumber() {
        return batchNumber;
    }

    public String getItemCode() {
        return itemCode;
    }

    public String getItemUnit() {
        return itemUnit;
    }

}
