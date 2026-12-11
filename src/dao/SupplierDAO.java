package dao;

import db.DBconnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Supplier;

public class SupplierDAO {

    public List<Supplier> search(String keyword) throws SQLException {
        String sql = "SELECT supplier_id, name, contact_person, phone, address FROM suppliers "
                + "WHERE name LIKE ? OR contact_person LIKE ? ORDER BY supplier_id";
        List<Supplier> list = new ArrayList<>();
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + keyword.trim() + "%");
            ps.setString(2, "%" + keyword.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Supplier(rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getString(4), rs.getString(5)));
                }
            }
        }
        return list;
    }

    /** Inserts when the id is 0, otherwise updates. */
    public void save(Supplier s) throws SQLException {
        String sql = s.getId() == 0
                ? "INSERT INTO suppliers (name, contact_person, phone, address) VALUES (?, ?, ?, ?)"
                : "UPDATE suppliers SET name = ?, contact_person = ?, phone = ?, address = ? WHERE supplier_id = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, s.getName());
            ps.setString(2, s.getContactPerson());
            ps.setString(3, s.getPhone());
            ps.setString(4, s.getAddress());
            if (s.getId() != 0) {
                ps.setInt(5, s.getId());
            }
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement("DELETE FROM suppliers WHERE supplier_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
