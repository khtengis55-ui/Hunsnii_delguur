package com.example.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    // Өгөгдлийн сангийн мэдээлэл
    private static final String URL =
        "jdbc:mysql://localhost:3306/grocery_db"   // ← DB нэрээ ШАЛГА (доороос харна уу)
        + "?useSSL=false"
        + "&allowPublicKeyRetrieval=true"          // MySQL 8 "Public Key" алдаанаас сэргийлнэ
        + "&serverTimezone=UTC"
        + "&characterEncoding=UTF-8";              // кирилл бичиг зөв хадгална
    private static final String USER = "root";
    private static final String PASSWORD = "T86890174t.";

    private static Connection connection = null;

    // Singleton — гаднаас шинээр үүсгэхийг хориглоно
    private DatabaseConnection() {}

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("MySQL connection established.");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL driver not found! Check pom.xml & module-info.");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("DB connection error! Check password, URL or DB name.");
            e.printStackTrace();
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                System.out.println("DB connection closed.");
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}