package com.pos.views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import com.pos.dao.BarangDAO;
import com.pos.models.Barang;
import com.pos.exceptions.DatabaseException;

public class BarangFrame extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtNama, txtHargaBeli, txtHargaJual, txtStok, txtCari;
    private JButton btnTambah, btnSimpan, btnHapus, btnClear;
    private BarangDAO dao = new BarangDAO();

    public BarangFrame() {
        setTitle("Data Barang");
        setSize(800, 500);
        setLocationRelativeTo(null);
        initComponents();
        loadData("");
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Barang"));
        
        formPanel.add(new JLabel("ID Barang:"));
        txtId = new JTextField(); txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(new JLabel("Nama Barang:"));
        txtNama = new JTextField();
        formPanel.add(txtNama);

        formPanel.add(new JLabel("Harga Beli:"));
        txtHargaBeli = new JTextField();
        formPanel.add(txtHargaBeli);

        formPanel.add(new JLabel("Harga Jual:"));
        txtHargaJual = new JTextField();
        formPanel.add(txtHargaJual);

        formPanel.add(new JLabel("Stok:"));
        txtStok = new JTextField();
        formPanel.add(txtStok);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnTambah = new JButton("Tambah");
        btnSimpan = new JButton("Update");
        btnHapus = new JButton("Hapus");
        btnClear = new JButton("Clear");
        btnPanel.add(btnTambah); btnPanel.add(btnSimpan); btnPanel.add(btnHapus); btnPanel.add(btnClear);
        formPanel.add(btnPanel);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Barang", "Harga Beli", "Harga Jual", "Stok"}, 0);
        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtId.setText(table.getValueAt(row, 0).toString());
                txtNama.setText(table.getValueAt(row, 1).toString());
                txtHargaBeli.setText(table.getValueAt(row, 2).toString());
                txtHargaJual.setText(table.getValueAt(row, 3).toString());
                txtStok.setText(table.getValueAt(row, 4).toString());
            }
        });

        // Search panel
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBorder(BorderFactory.createTitledBorder("Cari Data"));
        txtCari = new JTextField();
        JButton btnCari = new JButton("Cari");
        searchPanel.add(txtCari, BorderLayout.CENTER);
        searchPanel.add(btnCari, BorderLayout.EAST);

        // Main Layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Listeners
        btnTambah.addActionListener(e -> save(true));
        btnSimpan.addActionListener(e -> save(false));
        btnHapus.addActionListener(e -> delete());
        btnClear.addActionListener(e -> clearForm());
        btnCari.addActionListener(e -> loadData(txtCari.getText()));
    }

    private void loadData(String keyword) {
        try {
            tableModel.setRowCount(0);
            List<Barang> list = keyword.isEmpty() ? dao.getAll() : dao.search(keyword);
            for (Barang b : list) {
                tableModel.addRow(new Object[]{b.getIdBarang(), b.getNamaBarang(), b.getHargaBeli(), b.getHargaJual(), b.getStok()});
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void save(boolean isNew) {
        try {
            Barang b = new Barang();
            if (!isNew) {
                if (txtId.getText().isEmpty()) return;
                b.setIdBarang(Integer.parseInt(txtId.getText()));
            }
            b.setNamaBarang(txtNama.getText());
            b.setHargaBeli(Double.parseDouble(txtHargaBeli.getText()));
            b.setHargaJual(Double.parseDouble(txtHargaJual.getText()));
            b.setStok(Integer.parseInt(txtStok.getText()));

            if (isNew) dao.insert(b);
            else dao.update(b);

            clearForm();
            loadData("");
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Input tidak valid: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void delete() {
        if (txtId.getText().isEmpty()) return;
        try {
            dao.delete(Integer.parseInt(txtId.getText()));
            clearForm();
            loadData("");
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        txtId.setText(""); txtNama.setText(""); txtHargaBeli.setText(""); txtHargaJual.setText(""); txtStok.setText(""); table.clearSelection();
    }
}
