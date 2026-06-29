package com.example.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.example.database.DatabaseConnection;
import com.example.models.User;
import com.example.util.PasswordUtil;

public class UserDAO {

    // Нэр+нууц үгээр шалгаж, тохирвол User буцаана. Үгүй бол null.
    public User login(String username, String password) {
        String sql = "SELECT id, username, password_hash, full_name, role "
                   + "FROM users WHERE username = ?";
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement ps = conn.prepareStatement(sql);   // SQL injection-аас хамгаална
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                if (PasswordUtil.verify(password, storedHash)) {
                    return new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("role")
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Login query error: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }
}