package dao;

import db.DBconnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.HexFormat;
import model.User;

public class UserDAO {

    /** The recovery PIN is made of digits only and is 6 digits long. */
    private static final String CODE_CHARS = "0123456789";
    private static final int CODE_LENGTH = 6;
    private static final SecureRandom RANDOM = new SecureRandom();

    /** Returns the user, or null if the username or password is wrong. */
    public User login(String username, String password) throws SQLException {
        String sql = "SELECT user_id, username, full_name FROM users WHERE username = ? AND password_hash = ?";
        try (Connection con = DBconnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, hash(password));
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new User(rs.getInt(1), rs.getString(2), rs.getString(3)) : null;
            }
        }
    }

    /**
     * Creates an account. Returns the recovery code to show the person once
     * (only its hash is stored), or null if the username is already taken.
     */
    public String register(String username, String fullName, String password) throws SQLException {
        String code = newCode();
        String sql = "INSERT INTO users (username, password_hash, full_name, recovery_code_hash) VALUES (?, ?, ?, ?)";
        try (Connection con = DBconnection.getConnection()) {
            ensureRecoveryColumn(con);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, username);
                ps.setString(2, hash(password));
                ps.setString(3, fullName);
                ps.setString(4, hash(code));
                ps.executeUpdate();
            }
        } catch (SQLException e) {
            if (isDuplicate(e)) {
                return null;
            }
            throw e;
        }
        return format(code);
    }

    /**
     * Sets a new password when the username and recovery code match. A recovery code works once:
     * on success a fresh one is stored and returned. Returns null if the username or code is wrong.
     */
    public String resetPassword(String username, String recoveryCode, String newPassword) throws SQLException {
        String newCode = newCode();
        String sql = "UPDATE users SET password_hash = ?, recovery_code_hash = ? "
                + "WHERE username = ? AND recovery_code_hash = ?";
        try (Connection con = DBconnection.getConnection()) {
            ensureRecoveryColumn(con);
            try (PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, hash(newPassword));
                ps.setString(2, hash(newCode));
                ps.setString(3, username);
                ps.setString(4, hash(normalize(recoveryCode)));
                return ps.executeUpdate() == 1 ? format(newCode) : null;
            }
        }
    }

    public boolean hasRecoveryCode(int userId) throws SQLException {
        try (Connection con = DBconnection.getConnection()) {
            ensureRecoveryColumn(con);
            try (PreparedStatement ps = con.prepareStatement(
                    "SELECT recovery_code_hash FROM users WHERE user_id = ?")) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() && rs.getString(1) != null;
                }
            }
        }
    }

    /** Stores and returns a new recovery code for an account that has none (such as the default admin). */
    public String issueRecoveryCode(int userId) throws SQLException {
        String code = newCode();
        try (Connection con = DBconnection.getConnection()) {
            ensureRecoveryColumn(con);
            try (PreparedStatement ps = con.prepareStatement(
                    "UPDATE users SET recovery_code_hash = ? WHERE user_id = ?")) {
                ps.setString(1, hash(code));
                ps.setInt(2, userId);
                ps.executeUpdate();
            }
        }
        return format(code);
    }

    // ---------- helpers ----------

    /** Databases imported from the older SQL file get the new column added automatically. */
    private static void ensureRecoveryColumn(Connection con) throws SQLException {
        try (ResultSet rs = con.getMetaData().getColumns(con.getCatalog(), null, "users", "recovery_code_hash")) {
            if (rs.next()) {
                return;
            }
        }
        try (Statement st = con.createStatement()) {
            st.executeUpdate("ALTER TABLE users ADD COLUMN recovery_code_hash CHAR(64) NULL");
        } catch (SQLException e) {
            if (e.getErrorCode() != 1060) { // 1060 = the column already exists
                throw e;
            }
        }
    }

    private static boolean isDuplicate(SQLException e) {
        return e instanceof java.sql.SQLIntegrityConstraintViolationException || e.getErrorCode() == 1062;
    }

    /** 6 random digits, e.g. "482915". */
    private static String newCode() {
        StringBuilder code = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            code.append(CODE_CHARS.charAt(RANDOM.nextInt(CODE_CHARS.length())));
        }
        return code.toString();
    }

    /** Shown to the person as K7QD-2MXP-4WNA. */
    private static String format(String code) {
        return code;
    }

    /** Accepts the code typed in any case, with or without dashes and spaces. */
    private static String normalize(String code) {
        return code == null ? "" : code.replaceAll("[\\s-]", "").toUpperCase();
    }

    private static String hash(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
