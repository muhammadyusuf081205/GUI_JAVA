package view.panels;

import dao.InstrukturDAO;
import model.Instruktur;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;
import javax.swing.table.DefaultTableModel;

public class InstrukturPanel extends JPanel {

    private JTextField txtIdInstruktur, txtNama, txtEmail, txtUsia, txtTelepon, txtKeahlian;
    private JComboBox<String> cmbGender;

    private JTable table;
    private DefaultTableModel model;

    private JButton btnSimpan, btnUpdate, btnDelete, btnReset;

    private final InstrukturDAO instrukturDAO = new InstrukturDAO();

    public InstrukturPanel() {

        setLayout(new BorderLayout());

        // ========================= PANEL FORM =========================
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Data Instruktur"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Label
        JLabel lblId = new JLabel("ID Instruktur:");
        JLabel lblNama = new JLabel("Nama Instruktur:");
        JLabel lblGender = new JLabel("Jenis Kelamin (L/P):");
        JLabel lblEmail = new JLabel("Email:");
        JLabel lblUsia = new JLabel("Usia:");
        JLabel lblKeahlian = new JLabel("Keahlian:");
        JLabel lblTelepon = new JLabel("No. Telepon:");

        // Input Fields
        txtIdInstruktur = new JTextField(15);
        txtIdInstruktur.setEnabled(false); // auto dari DB

        txtNama = new JTextField(15);
        txtEmail = new JTextField(15);
        txtUsia = new JTextField(15);
        txtKeahlian = new JTextField(15);
        txtTelepon = new JTextField(15);

        // Enum L/P
        cmbGender = new JComboBox<>(new String[] { "L", "P" });

        // Buttons
        btnSimpan = new JButton("Simpan");
        btnUpdate = new JButton("Update");
        btnDelete = new JButton("Hapus");
        btnReset = new JButton("Reset");

        // ========== POSISI FORM ==========

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblId, gbc);
        gbc.gridx = 1;
        formPanel.add(txtIdInstruktur, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(lblNama, gbc);
        gbc.gridx = 1;
        formPanel.add(txtNama, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(lblGender, gbc);
        gbc.gridx = 1;
        formPanel.add(cmbGender, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(lblEmail, gbc);
        gbc.gridx = 1;
        formPanel.add(txtEmail, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(lblUsia, gbc);
        gbc.gridx = 1;
        formPanel.add(txtUsia, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(lblKeahlian, gbc);
        gbc.gridx = 1;
        formPanel.add(txtKeahlian, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(lblTelepon, gbc);
        gbc.gridx = 1;
        formPanel.add(txtTelepon, gbc);

        // tombol
        JPanel panelButton = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelButton.add(btnSimpan);
        panelButton.add(btnUpdate);
        panelButton.add(btnDelete);
        panelButton.add(btnReset);

        gbc.gridx = 0; gbc.gridy = 7;
        gbc.gridwidth = 2;
        formPanel.add(panelButton, gbc);

        // ========================= TABEL =========================
        String[] kolom = {
                "ID Instruktur",
                "Nama Instruktur",
                "Jenis Kelamin",
                "Email",
                "Usia",
                "Keahlian",
                "No Telepon"
        };

        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // biar tabel tidak bisa di-edit langsung
            }
        };
        table = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Data Instruktur"));

        add(formPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);

        // ========================= AKSI =========================
        btnSimpan.addActionListener(e -> simpanData());
        btnReset.addActionListener(e -> resetForm());
        btnUpdate.addActionListener(e -> updateData());
        btnDelete.addActionListener(e -> hapusData());

        table.getSelectionModel().addListSelectionListener(new ListSelectionListener() {
            @Override
            public void valueChanged(ListSelectionEvent e) {
                isiFormDariTable();
            }
        });

        // Load data awal dari DB
        loadTableFromDB();
    }

    // ====================== LOAD TABLE ======================
    private void loadTableFromDB() {
        model.setRowCount(0);
        List<Instruktur> list = instrukturDAO.getAllInstrukturs();
        for (Instruktur i : list) {
            model.addRow(new Object[] {
                    i.getIdInstruktur(),
                    i.getNamaInstruktur(),
                    i.getJenisKelamin(),
                    i.getEmail(),
                    i.getUsia(),
                    i.getKeahlian(),
                    i.getNoTelepon()
            });
        }
    }

    // =========================== SIMPAN ===========================
    private void simpanData() {
        String nama = txtNama.getText().trim();
        String gender = (String) cmbGender.getSelectedItem();
        String email = txtEmail.getText().trim();
        String usiaStr = txtUsia.getText().trim();
        String keahlian = txtKeahlian.getText().trim();
        String telepon = txtTelepon.getText().trim();

        if (nama.isEmpty() || gender == null || gender.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama dan Jenis Kelamin wajib diisi!",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int usia = 0;
        if (!usiaStr.isEmpty()) {
            try {
                usia = Integer.parseInt(usiaStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Usia harus berupa angka!",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        Instruktur instruktur = new Instruktur();
        instruktur.setNamaInstruktur(nama);
        instruktur.setJenisKelamin(gender); // "L" / "P"
        instruktur.setEmail(email);
        instruktur.setUsia(usia);
        instruktur.setKeahlian(keahlian);
        instruktur.setNoTelepon(telepon);

        boolean ok = instrukturDAO.addInstruktur(instruktur);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Data instruktur berhasil disimpan!");
            loadTableFromDB();
            resetForm();
        }
    }

    // =========================== UPDATE ===========================
    private void updateData() {
        String id = txtIdInstruktur.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data instruktur pada tabel untuk diupdate!",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String nama = txtNama.getText().trim();
        String gender = (String) cmbGender.getSelectedItem();
        String email = txtEmail.getText().trim();
        String usiaStr = txtUsia.getText().trim();
        String keahlian = txtKeahlian.getText().trim();
        String telepon = txtTelepon.getText().trim();

        if (nama.isEmpty() || gender == null || gender.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Nama dan Jenis Kelamin wajib diisi!",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int usia = 0;
        if (!usiaStr.isEmpty()) {
            try {
                usia = Integer.parseInt(usiaStr);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Usia harus berupa angka!",
                        "Validasi", JOptionPane.WARNING_MESSAGE);
                return;
            }
        }

        Instruktur instruktur = new Instruktur();
        instruktur.setIdInstruktur(id);
        instruktur.setNamaInstruktur(nama);
        instruktur.setJenisKelamin(gender);
        instruktur.setEmail(email);
        instruktur.setUsia(usia);
        instruktur.setKeahlian(keahlian);
        instruktur.setNoTelepon(telepon);

        boolean ok = instrukturDAO.updateInstruktur(instruktur);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Data instruktur berhasil diupdate!");
            loadTableFromDB();
            resetForm();
        }
    }

    // =========================== HAPUS ===========================
    private void hapusData() {
        String id = txtIdInstruktur.getText().trim();
        if (id.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data instruktur yang akan dihapus!",
                    "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int konfirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus instruktur dengan ID " + id + "?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (konfirm != JOptionPane.YES_OPTION) return;

        boolean ok = instrukturDAO.deleteInstruktur(id);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Data instruktur berhasil dihapus!");
            loadTableFromDB();
            resetForm();
        }
    }

    // =========================== ISI FORM DARI TABLE ===========================
    private void isiFormDariTable() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        txtIdInstruktur.setText(model.getValueAt(row, 0).toString());
        txtNama.setText(model.getValueAt(row, 1).toString());
        cmbGender.setSelectedItem(model.getValueAt(row, 2).toString());
        txtEmail.setText(model.getValueAt(row, 3).toString());
        txtUsia.setText(model.getValueAt(row, 4) == null ? "" : model.getValueAt(row, 4).toString());
        txtKeahlian.setText(model.getValueAt(row, 5) == null ? "" : model.getValueAt(row, 5).toString());
        txtTelepon.setText(model.getValueAt(row, 6) == null ? "" : model.getValueAt(row, 6).toString());
    }

    // =========================== RESET ===========================
    private void resetForm() {
        txtIdInstruktur.setText("");
        txtNama.setText("");
        txtEmail.setText("");
        txtUsia.setText("");
        txtKeahlian.setText("");
        txtTelepon.setText("");
        cmbGender.setSelectedIndex(0);
        table.clearSelection();
    }
}
