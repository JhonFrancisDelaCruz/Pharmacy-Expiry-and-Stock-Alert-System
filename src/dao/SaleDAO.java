package dao;

import db.DBconnection;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import model.Sale;
import model.SaleItem;

public class SaleDAO {

    /**
     * Saves the sale and deducts stock, taking the batch that expires first.
     * If anything fails, nothing is saved.
     */
    public void completeSale(Sale sale, int userId, BigDecimal cash) throws SQLException {
        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int saleId = insertSale(con, userId, sale.getTotal(), cash);
                for (SaleItem item : sale.getItems()) {
                    deduct(con, saleId, item);
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private int insertSale(Connection con, int userId, BigDecimal total, BigDecimal cash) throws SQLException {
        String sql = "INSERT INTO sales (user_id, total, cash) VALUES (?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, userId);
            ps.setBigDecimal(2, total);
            ps.setBigDecimal(3, cash);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    private void deduct(Connection con, int saleId, SaleItem item) throws SQLException {
        String select = "SELECT batch_id, quantity, expiry_date FROM batches "
                + "WHERE product_id = ? AND quantity > 0 ORDER BY expiry_date IS NULL, expiry_date FOR UPDATE";
        int needed = item.getQuantity();
        LocalDate today = LocalDate.now();
        try (PreparedStatement ps = con.prepareStatement(select)) {
            ps.setInt(1, item.getProduct().getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (needed > 0 && rs.next()) {
                    Date expiry = rs.getDate(3);
                    if (!item.getProduct().canSell(expiry == null ? null : expiry.toLocalDate(), today)) {
                        continue; // expired batches are never sold
                    }
                    int take = Math.min(needed, rs.getInt(2));
                    sellFromBatch(con, saleId, rs.getInt(1), take, item.getProduct().getPrice());
                    needed -= take;
                }
            }
        }
        if (needed > 0) {
            throw new SQLException("Not enough stock for " + item.getProduct().getName() + ".");
        }
    }

    private void sellFromBatch(Connection con, int saleId, int batchId, int quantity, BigDecimal price)
            throws SQLException {
        try (PreparedStatement item = con.prepareStatement(
                "INSERT INTO sale_items (sale_id, batch_id, quantity, price) VALUES (?, ?, ?, ?)");
                PreparedStatement stock = con.prepareStatement(
                        "UPDATE batches SET quantity = quantity - ? WHERE batch_id = ?")) {
            item.setInt(1, saleId);
            item.setInt(2, batchId);
            item.setInt(3, quantity);
            item.setBigDecimal(4, price);
            item.executeUpdate();
            stock.setInt(1, quantity);
            stock.setInt(2, batchId);
            stock.executeUpdate();
        }
    }

    public BigDecimal totalSales(YearMonth month) throws SQLException {
        return sum("SELECT COALESCE(SUM(total), 0) FROM sales WHERE sale_date >= ? AND sale_date < ?", month);
    }

    public BigDecimal expiredLoss(YearMonth month) throws SQLException {
        return sum("SELECT COALESCE(SUM(loss), 0) FROM disposals WHERE disposed_at >= ? AND disposed_at < ?", month);
    }

    /** Rows of {medicine, units sold, sales amount}, best seller first. */
    public List<Object[]> bestSellers(YearMonth month) throws SQLException {
        String sql = "SELECT p.name, SUM(i.quantity), SUM(i.quantity * i.price) FROM sale_items i "
                + "JOIN sales s ON s.sale_id = i.sale_id JOIN batches b ON b.batch_id = i.batch_id "
                + "JOIN products p ON p.product_id = b.product_id "
                + "WHERE s.sale_date >= ? AND s.sale_date < ? "
                + "GROUP BY p.product_id, p.name ORDER BY SUM(i.quantity) DESC LIMIT 10";
        List<Object[]> rows = new ArrayList<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            range(ps, month);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{rs.getString(1), rs.getInt(2), "₱" + rs.getBigDecimal(3)});
                }
            }
        }
        return rows;
    }

    private BigDecimal sum(String sql, YearMonth month) throws SQLException {
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            range(ps, month);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getBigDecimal(1).setScale(2);
            }
        }
    }

    private void range(PreparedStatement ps, YearMonth month) throws SQLException {
        ps.setTimestamp(1, Timestamp.valueOf(month.atDay(1).atStartOfDay()));
        ps.setTimestamp(2, Timestamp.valueOf(month.plusMonths(1).atDay(1).atStartOfDay()));
    }
}
