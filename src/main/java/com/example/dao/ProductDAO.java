package com.example.dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.example.database.DatabaseConnection;
import com.example.models.Product;

public class ProductDAO {

    // Бүх бараа — ангилал, нийлүүлэгчийн нэртэй нь (LEFT JOIN)
    public List<Product> getAll() {
        List<Product> list = new ArrayList<>();
        String sql =
            "SELECT p.id, p.name, p.price, p.quantity, p.expiry_date, p.low_stock_threshold, " +
            "       p.category_id, c.name AS category_name, " +
            "       p.supplier_id, s.name AS supplier_name " +
            "FROM products p " +
            "LEFT JOIN categories c ON p.category_id = c.id " +
            "LEFT JOIN suppliers  s ON p.supplier_id = s.id " +
            "ORDER BY p.id";
        Connection conn = DatabaseConnection.getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                Date d = rs.getDate("expiry_date");
                list.add(new Product(
                    rs.getInt("id"), rs.getString("name"),
                    rs.getInt("category_id"), rs.getString("category_name"),
                    rs.getDouble("price"), rs.getInt("quantity"),
                    (d != null) ? d.toLocalDate() : null,
                    rs.getInt("supplier_id"), rs.getString("supplier_name"),
                    rs.getInt("low_stock_threshold")
                ));
            }
        } catch (SQLException e) {
            System.err.println("ProductDAO.getAll error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }

    public boolean insert(String name, int categoryId, double price, int quantity,
                          LocalDate expiry, int supplierId, int lowStock) {
        String sql = "INSERT INTO products " +
            "(name, category_id, price, quantity, expiry_date, supplier_id, low_stock_threshold) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, categoryId);
            ps.setDouble(3, price);
            ps.setInt(4, quantity);
            if (expiry != null) ps.setDate(5, Date.valueOf(expiry)); else ps.setNull(5, Types.DATE);
            ps.setInt(6, supplierId);
            ps.setInt(7, lowStock);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("ProductDAO.insert error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean update(int id, String name, int categoryId, double price, int quantity,
                          LocalDate expiry, int supplierId, int lowStock) {
        String sql = "UPDATE products SET " +
            "name=?, category_id=?, price=?, quantity=?, expiry_date=?, supplier_id=?, low_stock_threshold=? " +
            "WHERE id=?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, categoryId);
            ps.setDouble(3, price);
            ps.setInt(4, quantity);
            if (expiry != null) ps.setDate(5, Date.valueOf(expiry)); else ps.setNull(5, Types.DATE);
            ps.setInt(6, supplierId);
            ps.setInt(7, lowStock);
            ps.setInt(8, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("ProductDAO.update error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM products WHERE id=?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("ProductDAO.delete error: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
}