package com.pos.views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import com.pos.dao.BarangDAO;
import com.pos.dao.PelangganDAO;
import com.pos.dao.PenjualanDAO;
import com.pos.models.*;
import com.pos.exceptions.DatabaseException;

public class PenjualanFrame extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> cbPelanggan;
    private JTextField txtIdBarang, txtNamaBarang, txtHarga, txtJumlah;
    private JLabel lblTotal;
    private double totalBelanja = 0;
    
    private List<Pelanggan> listPelanggan;
    private List<DetailPenjualan> listDetail = new ArrayList<>();
    private BarangDAO barangDAO = new BarangDAO();
    private PelangganDAO pelangganDAO = new PelangganDAO();
    private PenjualanDAO penjualanDAO = new PenjualanDAO();
    private User currentUser;

    public PenjualanFrame(User user) {
        this.currentUser = user;
        setTitle("Transaksi Penjualan - Kasir: " + user.getNama());
        setSize(900, 600);
        setLocationRelativeTo(null);
        initComponents();
        loadPelanggan();
    }

    private void initComponents() {
        JPanel topPanel = new JPanel(new GridLayout(2, 1));
        
        // Pelanggan Panel
        JPanel pelangganPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        pelangganPanel.add(new JLabel("Pilih Pelanggan:"));
        cbPelanggan = new JComboBox<>();
        pelangganPanel.add(cbPelanggan);
        topPanel.add(pelangganPanel);

        // Input Barang Panel
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("ID Barang:"));
        txtIdBarang = new JTextField(5);
        inputPanel.add(txtIdBarang);
        
        JButton btnCariBarang = new JButton("Cari");
        inputPanel.add(btnCariBarang);

        txtNamaBarang = new JTextField(15);
        txtNamaBarang.setEditable(false);
        inputPanel.add(txtNamaBarang);

        inputPanel.add(new JLabel("Harga:"));
        txtHarga = new JTextField(8);
        txtHarga.setEditable(false);
        inputPanel.add(txtHarga);

        inputPanel.add(new JLabel("Jumlah:"));
        txtJumlah = new JTextField(3);
        inputPanel.add(txtJumlah);

        JButton btnTambah = new JButton("Tambah ke Keranjang");
        inputPanel.add(btnTambah);
        topPanel.add(inputPanel);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID Barang", "Nama Barang", "Harga", "Jumlah", "Subtotal"}, 0);
        table = new JTable(tableModel);

        // Bottom Panel
        JPanel bottomPanel = new JPanel(new BorderLayout());
        lblTotal = new JLabel("Total: Rp 0", SwingConstants.RIGHT);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 20));
        lblTotal.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        bottomPanel.add(lblTotal, BorderLayout.CENTER);

        JButton btnSimpan = new JButton("Simpan Transaksi");
        bottomPanel.add(btnSimpan, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        // Listeners
        btnCariBarang.addActionListener(e -> cariBarang());
        btnTambah.addActionListener(e -> tambahKeranjang());
        btnSimpan.addActionListener(e -> simpanTransaksi());
    }

    private void loadPelanggan() {
        try {
            listPelanggan = pelangganDAO.getAll();
            cbPelanggan.addItem("0 - Umum");
            for (Pelanggan p : listPelanggan) {
                cbPelanggan.addItem(p.getIdPelanggan() + " - " + p.getNama());
            }
        } catch (DatabaseException ex) {}
    }

    private void cariBarang() {
        try {
            int id = Integer.parseInt(txtIdBarang.getText());
            Barang b = barangDAO.getById(id);
            if (b != null) {
                txtNamaBarang.setText(b.getNamaBarang());
                txtHarga.setText(String.valueOf(b.getHargaJual()));
            } else {
                JOptionPane.showMessageDialog(this, "Barang tidak ditemukan!");
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "ID Barang tidak valid!");
        }
    }

    private void tambahKeranjang() {
        try {
            int id = Integer.parseInt(txtIdBarang.getText());
            String nama = txtNamaBarang.getText();
            double harga = Double.parseDouble(txtHarga.getText());
            int jumlah = Integer.parseInt(txtJumlah.getText());
            
            // Check stock manually before adding to cart (Optional, but good practice)
            Barang b = barangDAO.getById(id);
            if (b.getStok() < jumlah) {
                JOptionPane.showMessageDialog(this, "Stok tidak mencukupi! Sisa stok: " + b.getStok());
                return;
            }

            double subtotal = harga * jumlah;

            DetailPenjualan d = new DetailPenjualan();
            d.setIdBarang(id);
            d.setNamaBarang(nama);
            d.setHarga(harga);
            d.setJumlah(jumlah);
            d.setSubtotal(subtotal);

            listDetail.add(d);
            tableModel.addRow(new Object[]{id, nama, harga, jumlah, subtotal});
            
            totalBelanja += subtotal;
            lblTotal.setText("Total: Rp " + totalBelanja);
            
            txtIdBarang.setText(""); txtNamaBarang.setText(""); txtHarga.setText(""); txtJumlah.setText("");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Input tidak valid!");
        }
    }

    private void simpanTransaksi() {
        if (listDetail.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Keranjang kosong!");
            return;
        }
        
        try {
            Penjualan p = new Penjualan();
            String pel = cbPelanggan.getSelectedItem().toString();
            int idPelanggan = Integer.parseInt(pel.split(" - ")[0]);
            
            p.setIdPelanggan(idPelanggan);
            p.setIdUser(currentUser.getIdUser());
            p.setTotalHarga(totalBelanja);
            
            // Insert transaction will trigger stock deduction in database
            penjualanDAO.insertTransaksi(p, listDetail);
            
            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan!\nStok barang telah otomatis dikurangi via Trigger Database.");
            listDetail.clear();
            tableModel.setRowCount(0);
            totalBelanja = 0;
            lblTotal.setText("Total: Rp 0");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + ex.getMessage());
        }
    }
}
