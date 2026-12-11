package dao;

import db.DBconnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Batch;

public class BatchDAO {

    private static final String SELECT = "SELECT b.batch_id, b.product_id, b.supplier_id, b.batch_number, "
            + "b.quantity, b.expiry_date, p.name FROM batches b JOIN products p ON p.product_id = b.product_id ";

    /** Batches that still have stock, earliest expiry first. */
    public List<Batch> findInStock() throws SQLException {
        String sql = SELECT + "WHERE p.active = 1 AND b.quantity > 0 "
                + "ORDER BY b.expiry_date IS NULL, b.expiry_date";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            return read(ps);
        }
    }

    /** Every batch of one product, earliest expiry first. */
    public List<Batch> findByProduct(int productId) throws SQLException {
        String sql = SELECT + "WHERE b.product_id = ? ORDER BY b.quantity = 0, b.expiry_date IS NULL, b.expiry_date";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, productId);
            return read(ps);
        }
    }

    public void insert(Batch batch) throws SQLException {
        try (Connection con = DBconnection.getConnection()) {
            insert(con, batch);
        }
    }

    void insert(Connection con, Batch b) throws SQLException {
        String sql = "INSERT INTO batches (supplier_id, batch_number, quantity, expiry_date, product_id) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, b);
            ps.setInt(5, b.getProductId());
            ps.executeUpdate();
        }
    }

    public void update(Batch b) throws SQLException {
        String sql = "UPDATE batches SET supplier_id = ?, batch_number = ?, quantity = ?, expiry_date = ? "
                + "WHERE batch_id = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, b);
            ps.setInt(5, b.getId());
            ps.executeUpdate();
        }
    }

    /** Removes an expired batch from stock and records the loss at selling price. */
    public void dispose(int batchId) throws SQLException {
        String record = "INSERT INTO disposals (batch_id, quantity, loss) "
                + "SELECT b.batch_id, b.quantity, b.quantity * p.price FROM batches b "
                + "JOIN products p ON p.product_id = b.product_id "
                + "WHERE b.batch_id = ? AND b.quantity > 0 AND b.expiry_date < ?";
        String empty = "UPDATE batches SET quantity = 0 WHERE batch_id = ? AND expiry_date < ?";
        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement first = con.prepareStatement(record);
                    PreparedStatement second = con.prepareStatement(empty)) {
                for (PreparedStatement ps : new PreparedStatement[]{first, second}) {
                    ps.setInt(1, batchId);
                    ps.setDate(2, Date.valueOf(LocalDate.now()));
                    ps.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void fill(PreparedStatement ps, Batch b) throws SQLException {
        ps.setInt(1, b.getSupplierId());
        ps.setString(2, b.getBatchNumber());
        ps.setInt(3, b.getQuantity());
        if (b.getExpiryDate() == null) {
            ps.setNull(4, Types.DATE);
        } else {
            ps.setDate(4, Date.valueOf(b.getExpiryDate()));
        }
    }

    private List<Batch> read(PreparedStatement ps) throws SQLException {
        List<Batch> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Date expiry = rs.getDate(6);
                Batch b = new Batch(rs.getInt(1), rs.getInt(2), rs.getInt(3), rs.getString(4),
                        rs.getInt(5), expiry == null ? null : expiry.toLocalDate());
                b.setProductName(rs.getString(7));
                list.add(b);
            }
        }
        return list;
    }
}
