package model;

import java.math.BigDecimal;

/** One line in the cart. */
public class SaleItem {

    private final Product product;
    private int quantity;
    private String batchUsed = "";

    public SaleItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return product.getPrice().multiply(BigDecimal.valueOf(quantity));
    }

    public Product getProduct() { return product; }
    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }
    public String getBatchUsed() { return batchUsed; }
    public void setBatchUsed(String batchUsed) { this.batchUsed = batchUsed; }
}
