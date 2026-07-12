package com.pos.views;

import javax.swing.*;
import java.awt.*;
import com.pos.models.User;

public class MainFrame extends JFrame {
    private User currentUser;

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("Sistem Point of Sales (POS) - " + user.getRoleName());
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridLayout(3, 2, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));

        JButton btnBarang = new JButton("Data Barang");
        JButton btnPelanggan = new JButton("Data Pelanggan");
        JButton btnUser = new JButton("Data User (Admin)");
        JButton btnKasir = new JButton("Transaksi Penjualan");
        JButton btnLaporan = new JButton("Laporan Penjualan");
        JButton btnLogout = new JButton("Logout");

        // Role-based access control
        if (currentUser.getRole().equals("Kasir")) {
            btnBarang.setEnabled(false);
            btnUser.setEnabled(false);
        }

        btnBarang.addActionListener(e -> new BarangFrame().setVisible(true));
        btnPelanggan.addActionListener(e -> new PelangganFrame().setVisible(true));
        btnKasir.addActionListener(e -> new PenjualanFrame(currentUser).setVisible(true));
        btnLaporan.addActionListener(e -> new LaporanFrame().setVisible(true));
        
        btnLogout.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });

        panel.add(btnBarang);
        panel.add(btnPelanggan);
        panel.add(btnUser);
        panel.add(btnKasir);
        panel.add(btnLaporan);
        panel.add(btnLogout);

        add(panel, BorderLayout.CENTER);

        JLabel lblInfo = new JLabel("Login sebagai: " + currentUser.getNama() + " (" + currentUser.getRole() + ")", SwingConstants.CENTER);
        lblInfo.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        add(lblInfo, BorderLayout.SOUTH);
        
        JLabel lblTitle = new JLabel("MENU UTAMA", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
        add(lblTitle, BorderLayout.NORTH);
    }
}
