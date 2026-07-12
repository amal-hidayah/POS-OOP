package com.pos.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import com.pos.exceptions.DatabaseException;

public class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/pos_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static Connection connection;

    public static Connection getConnection() throws DatabaseException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
            }
            return connection;
        } catch (ClassNotFoundException | SQLException e) {
            throw new DatabaseException("Koneksi database gagal: " + e.getMessage());
        }
    }
}
