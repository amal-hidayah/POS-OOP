package com.pos.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.pos.config.Database;
import com.pos.exceptions.DatabaseException;
import com.pos.models.User;

public class UserDAO implements BaseDAO<User> {

    @Override
    public void insert(User user) throws DatabaseException {
        String sql = "INSERT INTO users (username, password, role, nama) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole());
            stmt.setString(4, user.getNama());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambah user: " + e.getMessage());
        }
    }

    @Override
    public void update(User user) throws DatabaseException {
        String sql = "UPDATE users SET username=?, password=?, role=?, nama=? WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.setString(3, user.getRole());
            stmt.setString(4, user.getNama());
            stmt.setInt(5, user.getIdUser());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengubah user: " + e.getMessage());
        }
    }

    @Override
    public void delete(int id) throws DatabaseException {
        String sql = "DELETE FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus user: " + e.getMessage());
        }
    }

    @Override
    public User getById(int id) throws DatabaseException {
        String sql = "SELECT * FROM users WHERE id_user=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id_user"), rs.getString("username"),
                    rs.getString("password"), rs.getString("role"), rs.getString("nama")
                );
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil data user: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<User> getAll() throws DatabaseException {
        List<User> list = new ArrayList<>();
        String sql = "SELECT * FROM users";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new User(
                    rs.getInt("id_user"), rs.getString("username"),
                    rs.getString("password"), rs.getString("role"), rs.getString("nama")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil data user: " + e.getMessage());
        }
        return list;
    }
    
    public User login(String username, String password) throws DatabaseException {
        String sql = "SELECT * FROM users WHERE username=? AND password=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id_user"), rs.getString("username"),
                    rs.getString("password"), rs.getString("role"), rs.getString("nama")
                );
            }
        } catch (SQLException e) {
            throw new DatabaseException("Login gagal: " + e.getMessage());
        }
        return null;
    }
}
