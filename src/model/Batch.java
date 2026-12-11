package model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/** One delivery of a product, with its own quantity and expiry date. */
public class Batch {

    public static final int NEAR_EXPIRY_DAYS = 90;

    private int id;
    private int productId;
    private int supplierId;
    private String batchNumber;
    private int quantity;
    private LocalDate expiryDate; // null = does not expire
    private String productName = "";

    public Batch(int id, int productId, int supplierId, String batchNumber, int quantity, LocalDate expiryDate) {
        this.id = id;
        this.productId = productId;
        this.supplierId = supplierId;
        this.batchNumber = batchNumber;
        this.quantity = quantity;
        this.expiryDate = expiryDate;
    }

    public boolean isExpired() {
        return expiryDate != null && expiryDate.isBefore(LocalDate.now());
    }

    public boolean isNearExpiry() {
        return expiryDate != null && !isExpired()
                && ChronoUnit.DAYS.between(LocalDate.now(), expiryDate) <= NEAR_EXPIRY_DAYS;
    }

    public int getId() { return id; }
    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }
    public int getSupplierId() { return supplierId; }
    public String getBatchNumber() { return batchNumber; }
    public int getQuantity() { return quantity; }
    public LocalDate getExpiryDate() { return expiryDate; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    @Override
    public String toString() {
        return batchNumber + " (qty " + quantity + ")";
    }
}
