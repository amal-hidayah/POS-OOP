package com.pos.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.pos.config.Database;
import com.pos.exceptions.DatabaseException;
import com.pos.models.Barang;

public class BarangDAO implements BaseDAO<Barang> {

    @Override
    public void insert(Barang barang) throws DatabaseException {
        String sql = "INSERT INTO barang (nama_barang, harga_beli, harga_jual, stok) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, barang.getNamaBarang());
            stmt.setDouble(2, barang.getHargaBeli());
            stmt.setDouble(3, barang.getHargaJual());
            stmt.setInt(4, barang.getStok());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menambah barang: " + e.getMessage());
        }
    }

    @Override
    public void update(Barang barang) throws DatabaseException {
        String sql = "UPDATE barang SET nama_barang=?, harga_beli=?, harga_jual=?, stok=? WHERE id_barang=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, barang.getNamaBarang());
            stmt.setDouble(2, barang.getHargaBeli());
            stmt.setDouble(3, barang.getHargaJual());
            stmt.setInt(4, barang.getStok());
            stmt.setInt(5, barang.getIdBarang());
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengubah barang: " + e.getMessage());
        }
    }

    @Override
    public void delete(int id) throws DatabaseException {
        String sql = "DELETE FROM barang WHERE id_barang=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (SQLException e) {
            throw new DatabaseException("Gagal menghapus barang: " + e.getMessage());
        }
    }

    @Override
    public Barang getById(int id) throws DatabaseException {
        String sql = "SELECT * FROM barang WHERE id_barang=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Barang(
                    rs.getInt("id_barang"), rs.getString("nama_barang"),
                    rs.getDouble("harga_beli"), rs.getDouble("harga_jual"), rs.getInt("stok")
                );
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil data barang: " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Barang> getAll() throws DatabaseException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT * FROM barang";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Barang(
                    rs.getInt("id_barang"), rs.getString("nama_barang"),
                    rs.getDouble("harga_beli"), rs.getDouble("harga_jual"), rs.getInt("stok")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil data barang: " + e.getMessage());
        }
        return list;
    }
    
    public List<Barang> search(String keyword) throws DatabaseException {
        List<Barang> list = new ArrayList<>();
        String sql = "SELECT * FROM barang WHERE nama_barang LIKE ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + keyword + "%");
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(new Barang(
                    rs.getInt("id_barang"), rs.getString("nama_barang"),
                    rs.getDouble("harga_beli"), rs.getDouble("harga_jual"), rs.getInt("stok")
                ));
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mencari data barang: " + e.getMessage());
        }
        return list;
    }
}
