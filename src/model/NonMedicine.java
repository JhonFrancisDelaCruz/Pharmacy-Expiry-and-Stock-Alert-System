package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Items such as cotton or masks. The expiry date is optional. */
public class NonMedicine extends Product {

    public static final String CATEGORY = "Non-medicine";

    public NonMedicine(int id, String name, BigDecimal price, int reorderLevel) {
        super(id, name, CATEGORY, price, reorderLevel);
    }

    @Override
    public boolean requiresExpiry() {
        return false;
    }

    @Override
    public boolean canSell(LocalDate expiry, LocalDate today) {
        return expiry == null || !expiry.isBefore(today);
    }
}
