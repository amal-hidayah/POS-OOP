package com.pos.views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import com.pos.dao.PenjualanDAO;
import com.pos.models.Penjualan;
import com.pos.exceptions.DatabaseException;

public class LaporanFrame extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private PenjualanDAO dao = new PenjualanDAO();

    public LaporanFrame() {
        setTitle("Laporan Penjualan");
        setSize(800, 500);
        setLocationRelativeTo(null);
        initComponents();
        loadData();
    }

    private void initComponents() {
        tableModel = new DefaultTableModel(new String[]{"ID Penjualan", "Tanggal", "Pelanggan", "Kasir", "Total Harga"}, 0);
        table = new JTable(tableModel);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JLabel("Laporan Semua Penjualan (Mengambil dari View v_laporan_penjualan)", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        
        JButton btnRefresh = new JButton("Refresh");
        btnRefresh.addActionListener(e -> loadData());
        panel.add(btnRefresh, BorderLayout.SOUTH);

        add(panel);
    }

    private void loadData() {
        try {
            tableModel.setRowCount(0);
            List<Penjualan> list = dao.getLaporanPenjualan();
            for (Penjualan p : list) {
                tableModel.addRow(new Object[]{p.getIdPenjualan(), p.getTanggal(), p.getNamaPelanggan(), p.getNamaKasir(), p.getTotalHarga()});
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
