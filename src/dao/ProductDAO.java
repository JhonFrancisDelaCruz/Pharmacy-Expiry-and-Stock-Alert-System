package dao;

import db.DBconnection;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import model.Batch;
import model.Product;

/** Create, read, update and delete for products. */
public class ProductDAO {

    /** All active products whose name or category contains the keyword. */
    public List<Product> search(String keyword) throws SQLException {
        String sql = "SELECT p.product_id, p.name, p.category, p.price, p.reorder_level, "
                + "COALESCE(SUM(CASE WHEN b.expiry_date IS NULL OR b.expiry_date >= ? THEN b.quantity ELSE 0 END), 0) "
                + "FROM products p LEFT JOIN batches b ON b.product_id = p.product_id "
                + "WHERE p.active = 1 AND (p.name LIKE ? OR p.category LIKE ?) "
                + "GROUP BY p.product_id, p.name, p.category, p.price, p.reorder_level ORDER BY p.product_id";
        List<Product> list = new ArrayList<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(LocalDate.now()));
            ps.setString(2, "%" + keyword.trim() + "%");
            ps.setString(3, "%" + keyword.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product p = Product.create(rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getBigDecimal(4), rs.getInt(5));
                    p.setStock(rs.getInt(6));
                    list.add(p);
                }
            }
        }
        return list;
    }

    /** The active product with exactly this name, or null. */
    public Product findByName(String name) throws SQLException {
        for (Product p : search(name)) {
            if (p.getName().equalsIgnoreCase(name.trim())) {
                return p;
            }
        }
        return null;
    }

    /** Saves a new product together with its first batch (both or neither). */
    public void insert(Product p, Batch batch) throws SQLException {
        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int id = reactivate(con, p);
                if (id == 0) {
                    String sql = "INSERT INTO products (name, category, price, reorder_level) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        fill(ps, p);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            keys.next();
                            id = keys.getInt(1);
                        }
                    }
                }
                batch.setProductId(id);
                new BatchDAO().insert(con, batch);
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** If a deleted product has the same name, bring it back instead of adding a duplicate. */
    private int reactivate(Connection con, Product p) throws SQLException {
        String find = "SELECT product_id FROM products WHERE name = ? AND active = 0";
        try (PreparedStatement ps = con.prepareStatement(find)) {
            ps.setString(1, p.getName());
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return 0;
                }
                int id = rs.getInt(1);
                String sql = "UPDATE products SET name = ?, category = ?, price = ?, reorder_level = ?, active = 1 "
                        + "WHERE product_id = ?";
                try (PreparedStatement update = con.prepareStatement(sql)) {
                    fill(update, p);
                    update.setInt(5, id);
                    update.executeUpdate();
                }
                return id;
            }
        }
    }

    public void update(Product p) throws SQLException {
        String sql = "UPDATE products SET name = ?, category = ?, price = ?, reorder_level = ? WHERE product_id = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            fill(ps, p);
            ps.setInt(5, p.getId());
            ps.executeUpdate();
        }
    }

    /** Hides the product and empties its stock. Past sales stay in the reports. */
    public void delete(int productId) throws SQLException {
        try (Connection con = DBconnection.getConnection()) {
            con.setAutoCommit(false);
            try (PreparedStatement product = con.prepareStatement("UPDATE products SET active = 0 WHERE product_id = ?");
                    PreparedStatement stock = con.prepareStatement("UPDATE batches SET quantity = 0 WHERE product_id = ?")) {
                product.setInt(1, productId);
                product.executeUpdate();
                stock.setInt(1, productId);
                stock.executeUpdate();
                con.commit();
            } catch (SQLException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private void fill(PreparedStatement ps, Product p) throws SQLException {
        ps.setString(1, p.getName());
        ps.setString(2, p.getCategory());
        ps.setBigDecimal(3, p.getPrice());
        ps.setInt(4, p.getReorderLevel());
    }
}
