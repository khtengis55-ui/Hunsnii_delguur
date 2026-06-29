package com.example.dao;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.example.database.DatabaseConnection;
import com.example.models.Supplier;

public class SupplierDAO {
    public List<Supplier> getAll() {
        List<Supplier> list = new ArrayList<>();
        String sql = "SELECT id, name FROM suppliers ORDER BY name";
        Connection conn = DatabaseConnection.getConnection();
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                list.add(new Supplier(rs.getInt("id"), rs.getString("name")));
        } catch (SQLException e) {
            System.err.println("SupplierDAO error: " + e.getMessage());
            e.printStackTrace();
        }
        return list;
    }
}
