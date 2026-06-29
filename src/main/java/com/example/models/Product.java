package com.example.models;

import java.time.LocalDate;

public class Product {
    private final int id;
    private final String name;
    private final int categoryId;
    private final String categoryName;   // хүснэгтэд харуулах
    private final double price;
    private final int quantity;
    private final LocalDate expiryDate;
    private final int supplierId;
    private final String supplierName;
    private final int lowStockThreshold;

    public Product(int id, String name, int categoryId, String categoryName,
                   double price, int quantity, LocalDate expiryDate,
                   int supplierId, String supplierName, int lowStockThreshold) {
        this.id = id; this.name = name;
        this.categoryId = categoryId; this.categoryName = categoryName;
        this.price = price; this.quantity = quantity; this.expiryDate = expiryDate;
        this.supplierId = supplierId; this.supplierName = supplierName;
        this.lowStockThreshold = lowStockThreshold;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public int getCategoryId() { return categoryId; }
    public String getCategoryName() { return categoryName; }
    public double getPrice() { return price; }
    public int getQuantity() { return quantity; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public int getSupplierId() { return supplierId; }
    public String getSupplierName() { return supplierName; }
    public int getLowStockThreshold() { return lowStockThreshold; }
}