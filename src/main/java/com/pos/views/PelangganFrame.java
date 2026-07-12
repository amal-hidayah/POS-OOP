package com.pos.views;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import com.pos.dao.PelangganDAO;
import com.pos.models.Pelanggan;
import com.pos.exceptions.DatabaseException;

public class PelangganFrame extends JFrame {
    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField txtId, txtNama, txtNoTelp;
    private JTextArea txtAlamat;
    private JButton btnTambah, btnSimpan, btnHapus, btnClear;
    private PelangganDAO dao = new PelangganDAO();

    public PelangganFrame() {
        setTitle("Data Pelanggan");
        setSize(800, 500);
        setLocationRelativeTo(null);
        initComponents();
        loadData("");
    }

    private void initComponents() {
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Pelanggan"));
        
        formPanel.add(new JLabel("ID Pelanggan:"));
        txtId = new JTextField(); txtId.setEditable(false);
        formPanel.add(txtId);

        formPanel.add(new JLabel("Nama Pelanggan:"));
        txtNama = new JTextField();
        formPanel.add(txtNama);

        formPanel.add(new JLabel("No Telepon:"));
        txtNoTelp = new JTextField();
        formPanel.add(txtNoTelp);

        formPanel.add(new JLabel("Alamat:"));
        txtAlamat = new JTextArea(3, 20);
        formPanel.add(new JScrollPane(txtAlamat));

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnTambah = new JButton("Tambah");
        btnSimpan = new JButton("Update");
        btnHapus = new JButton("Hapus");
        btnClear = new JButton("Clear");
        btnPanel.add(btnTambah); btnPanel.add(btnSimpan); btnPanel.add(btnHapus); btnPanel.add(btnClear);
        formPanel.add(btnPanel);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Nama Pelanggan", "No Telp", "Alamat"}, 0);
        table = new JTable(tableModel);
        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int row = table.getSelectedRow();
                txtId.setText(table.getValueAt(row, 0).toString());
                txtNama.setText(table.getValueAt(row, 1).toString());
                txtNoTelp.setText(table.getValueAt(row, 2).toString());
                txtAlamat.setText(table.getValueAt(row, 3).toString());
            }
        });

        // Search panel
        JPanel searchPanel = new JPanel(new BorderLayout());
        searchPanel.setBorder(BorderFactory.createTitledBorder("Cari Data"));
        JTextField txtCari = new JTextField();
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
            List<Pelanggan> list = keyword.isEmpty() ? dao.getAll() : dao.search(keyword);
            for (Pelanggan p : list) {
                tableModel.addRow(new Object[]{p.getIdPelanggan(), p.getNama(), p.getNoTelp(), p.getAlamat()});
            }
        } catch (DatabaseException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void save(boolean isNew) {
        try {
            Pelanggan p = new Pelanggan();
            if (!isNew) {
                if (txtId.getText().isEmpty()) return;
                p.setIdPelanggan(Integer.parseInt(txtId.getText()));
            }
            p.setNama(txtNama.getText());
            p.setNoTelp(txtNoTelp.getText());
            p.setAlamat(txtAlamat.getText());

            if (isNew) dao.insert(p);
            else dao.update(p);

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
        txtId.setText(""); txtNama.setText(""); txtNoTelp.setText(""); txtAlamat.setText(""); table.clearSelection();
    }
}
