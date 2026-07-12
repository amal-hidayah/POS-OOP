package com.pos.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.pos.config.Database;
import com.pos.exceptions.DatabaseException;
import com.pos.models.Pelanggan;

public class PelangganDAO implements BaseDAO<Pelanggan> {

    @Override
    public void insert(Pelanggan p) throws DatabaseException {
        String sql = "INSERT INTO pelanggan (nama_pelanggan, no_telp, alamat) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, p.getNama());
            stmt.setString(2, p.getNoTelp());
            stmt.setString(3, p.getAlamat());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambah pelanggan: " + e.getMessage());
        }
    }

    @Override
    public void update(Pelanggan p) throws DatabaseException {
        String sql = "UPDATE pelanggan SET nama_pelanggan=?, no_telp=?, alamat=? WHERE id_pelanggan=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, p.getNama());
            stmt.setString(2, p.getNoTelp());
            stmt.setString(3, p.getAlamat());
            stmt.setInt(4, p.getIdPelanggan());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengubah pelanggan: " + e.getMessage());
        }
    }

    @Override
    public void delete(int id) throws DatabaseException {
        String sql = "DELETE FROM pelanggan WHERE id_pelanggan=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus pelanggan: " + e.getMessage());
        }
    }

    @Override
    public Pelanggan getById(int id) throws DatabaseException {
        String sql = "SELECT * FROM pelanggan WHERE id_pelanggan=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Pelanggan(
                    rs.getInt("id_pelanggan"), rs.getString("nama_pelanggan"),
                    rs.getString("no_telp"), rs.getString("alamat")
                );
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil data pelanggan: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Pelanggan> getAll() throws DatabaseException {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Pelanggan(
                    rs.getInt("id_pelanggan"), rs.getString("nama_pelanggan"),
                    rs.getString("no_telp"), rs.getString("alamat")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil data pelanggan: " + e.getMessage());
        }
        return list;
    }
    
    public List<Pelanggan> search(String keyword) throws DatabaseException {
        List<Pelanggan> list = new ArrayList<>();
        String sql = "SELECT * FROM pelanggan WHERE nama_pelanggan LIKE ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + keyword + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Pelanggan(
                    rs.getInt("id_pelanggan"), rs.getString("nama_pelanggan"),
                    rs.getString("no_telp"), rs.getString("alamat")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari data pelanggan: " + e.getMessage());
        }
        return list;
    }
}
