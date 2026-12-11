package model;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** A customer purchase made up of sale items. */
public class Sale {

    private final List<SaleItem> items = new ArrayList<>();

    public void add(SaleItem item) { items.add(item); }
    public void remove(int index) { items.remove(index); }
    public void clear() { items.clear(); }
    public List<SaleItem> getItems() { return items; }
    public boolean isEmpty() { return items.isEmpty(); }

    public SaleItem find(int productId) {
        for (SaleItem item : items) {
            if (item.getProduct().getId() == productId) {
                return item;
            }
        }
        return null;
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (SaleItem item : items) {
            total = total.add(item.getSubtotal());
        }
        return total;
    }

    public BigDecimal getChange(BigDecimal cash) {
        return cash.subtract(getTotal());
    }
}
