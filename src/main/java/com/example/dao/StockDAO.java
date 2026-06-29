package com.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Types;

import com.example.database.DatabaseConnection;
import com.example.util.SessionManager;

public class StockDAO {

    // type = "IN" (ирэх) эсвэл "OUT" (гарах).
    // stock_movements + products.quantity-г НЭГ transaction-аар зэрэг шинэчилнэ.
    public boolean recordMovement(int productId, String type, int quantity, String note) {
        Connection conn = DatabaseConnection.getConnection();
        try {
            conn.setAutoCommit(false);   // ← transaction эхлүүлэх

            // 1) Хөдөлгөөн бүртгэх
            String insSql = "INSERT INTO stock_movements "
                + "(product_id, movement_type, quantity, user_id, note) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insSql)) {
                ps.setInt(1, productId);
                ps.setString(2, type);
                ps.setInt(3, quantity);
                Integer uid = (SessionManager.getUser() != null)
                    ? SessionManager.getUser().getId() : null;
                if (uid != null) ps.setInt(4, uid); else ps.setNull(4, Types.INTEGER);
                ps.setString(5, note);
                ps.executeUpdate();
            }

            // 2) Үлдэгдэл шинэчлэх
            String updSql = type.equals("IN")
                ? "UPDATE products SET quantity = quantity + ? WHERE id = ?"
                : "UPDATE products SET quantity = quantity - ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(updSql)) {
                ps.setInt(1, quantity);
                ps.setInt(2, productId);
                ps.executeUpdate();
            }

            conn.commit();     // ← хоёулаа амжилттай бол батлах
            return true;

        } catch (SQLException e) {
            try { conn.rollback(); }    // ← алдаа гарвал бүгдийг буцаах
            catch (SQLException ex) { ex.printStackTrace(); }
            System.err.println("StockDAO error: " + e.getMessage());
            e.printStackTrace();
            return false;
        } finally {
            try { conn.setAutoCommit(true); }   // ← буцааж энгийн горимд оруулах
            catch (SQLException e) { e.printStackTrace(); }
        }
    }
}