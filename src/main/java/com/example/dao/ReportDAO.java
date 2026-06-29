package com.example.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.example.database.DatabaseConnection;
import com.example.models.Product;

public class ReportDAO {

    // Нийт тооллогын дүн
    public static class Summary {
        public final int totalProducts;    // нийт нэр төрөл
        public final long totalQuantity;   // нийт ширхэг
        public final double totalValue;    // нийт үнэлгээ (үнэ × тоо)
        public Summary(int p, long q, double v) {
            totalProducts = p; totalQuantity = q; totalValue = v;
        }
    }

    public Summary getSummary() {
        String sql = "SELECT COUNT(*) AS cnt, "
                   + "COALESCE(SUM(quantity), 0) AS qty, "
                   + "COALESCE(SUM(price * quantity), 0) AS val FROM products";
        Connection conn = DatabaseConnection.getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next())
                return new Summary(rs.getInt("cnt"), rs.getLong("qty"), rs.getDouble("val"));
        } catch (SQLException e) {
            System.err.println("ReportDAO.getSummary error: " + e.getMessage());
            e.printStackTrace();
        }
        return new Summary(0, 0, 0);
    }

    // Хугацаа дуусах гэж буй (мөн дууссан) бараа — N хоногийн дотор
    public List<Product> getExpiringSoon(int days) {
        String sql = baseSelect()
            + "WHERE p.expiry_date IS NOT NULL "
            + "AND p.expiry_date <= (CURDATE() + INTERVAL ? DAY) "
            + "ORDER BY p.expiry_date";
        List<Product> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, days);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(map(rs));
            }
        } catch (SQLException e) {
            System.err.println("ReportDAO.getExpiringSoon error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    // Дутагдалтай бараа — үлдэгдэл нь босгоос бага/тэнцүү
    public List<Product> getLowStock() {
        String sql = baseSelect()
            + "WHERE p.quantity <= p.low_stock_threshold "
            + "ORDER BY p.quantity";
        List<Product> list = new ArrayList<>();
        Connection conn = DatabaseConnection.getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) {
            System.err.println("ReportDAO.getLowStock error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    private String baseSelect() {
        return "SELECT p.id, p.name, p.price, p.quantity, p.expiry_date, p.low_stock_threshold, "
             + "p.category_id, c.name AS category_name, "
             + "p.supplier_id, s.name AS supplier_name "
             + "FROM products p "
             + "LEFT JOIN categories c ON p.category_id = c.id "
             + "LEFT JOIN suppliers  s ON p.supplier_id = s.id ";
    }

    private Product map(ResultSet rs) throws SQLException {
        Date d = rs.getDate("expiry_date");
        return new Product(
            rs.getInt("id"), rs.getString("name"),
            rs.getInt("category_id"), rs.getString("category_name"),
            rs.getDouble("price"), rs.getInt("quantity"),
            (d != null) ? d.toLocalDate() : null,
            rs.getInt("supplier_id"), rs.getString("supplier_name"),
            rs.getInt("low_stock_threshold"));
    }
}