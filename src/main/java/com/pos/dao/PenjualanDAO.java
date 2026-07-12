package com.pos.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.pos.config.Database;
import com.pos.exceptions.DatabaseException;
import com.pos.models.DetailPenjualan;
import com.pos.models.Penjualan;

public class PenjualanDAO {

    public void insertTransaksi(Penjualan p, List<DetailPenjualan> details) throws DatabaseException {
        Connection conn = null;
        try {
            conn = Database.getConnection();
            conn.setAutoCommit(false); // Start transaction

            // 1. Insert ke tabel penjualan
            String sqlPenjualan = "INSERT INTO penjualan (id_pelanggan, id_user, total_harga) VALUES (?, ?, ?)";
            PreparedStatement stmtP = conn.prepareStatement(sqlPenjualan, Statement.RETURN_GENERATED_KEYS);
            if (p.getIdPelanggan() == 0) {
                stmtP.setNull(1, java.sql.Types.INTEGER);
            } else {
                stmtP.setInt(1, p.getIdPelanggan());
            }
            stmtP.setInt(2, p.getIdUser());
            stmtP.setDouble(3, p.getTotalHarga());
            stmtP.executeUpdate();

            ResultSet rs = stmtP.getGeneratedKeys();
            int idPenjualan = 0;
            if (rs.next()) {
                idPenjualan = rs.getInt(1);
            }

            // 2. Insert ke detail_penjualan
            String sqlDetail = "INSERT INTO detail_penjualan (id_penjualan, id_barang, harga, jumlah, subtotal) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement stmtD = conn.prepareStatement(sqlDetail);
            for (DetailPenjualan d : details) {
                stmtD.setInt(1, idPenjualan);
                stmtD.setInt(2, d.getIdBarang());
                stmtD.setDouble(3, d.getHarga());
                stmtD.setInt(4, d.getJumlah());
                stmtD.setDouble(5, d.getSubtotal());
                stmtD.executeUpdate();
            }

            conn.commit(); // Commit transaction
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new DatabaseException("Gagal rollback transaksi: " + ex.getMessage());
                }
            }
            throw new DatabaseException("Gagal menyimpan transaksi penjualan: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                } catch (SQLException e) {}
            }
        }
    }

    // Method to read from View (v_laporan_penjualan)
    public List<Penjualan> getLaporanPenjualan() throws DatabaseException {
        List<Penjualan> list = new ArrayList<>();
        String sql = "SELECT * FROM v_laporan_penjualan";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Penjualan p = new Penjualan();
                p.setIdPenjualan(rs.getInt("id_penjualan"));
                p.setTanggal(rs.getTimestamp("tanggal"));
                p.setNamaPelanggan(rs.getString("nama_pelanggan") != null ? rs.getString("nama_pelanggan") : "Umum");
                p.setNamaKasir(rs.getString("kasir"));
                p.setTotalHarga(rs.getDouble("total_harga"));
                list.add(p);
            }
        } catch (SQLException e) {
            throw new DatabaseException("Gagal mengambil laporan penjualan: " + e.getMessage());
        }
        return list;
    }
}
