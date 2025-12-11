package view.panels;

import util.DatabaseConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Panel CRUD untuk tabel jadwal_kelas
 * (id_kelas, nama_kelas, hari: hari_enum, waktu: TIME, id_instruktur)
 */
public class JadwalKelasPanel extends JPanel {

    private JTextField txtIdKelas, txtNamaKelas, txtWaktu;
    private JComboBox<String> cmbInstruktur, cmbHari;
    private JTable table;
    private DefaultTableModel model;

    public JadwalKelasPanel() {
        setLayout(new BorderLayout());

        // ========================== FORM PANEL ==========================
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Jadwal Kelas"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblId      = new JLabel("ID Kelas:");
        JLabel lblNama    = new JLabel("Nama Kelas:");
        JLabel lblInstr   = new JLabel("Instruktur:");
        JLabel lblHari    = new JLabel("Hari:");
        JLabel lblWaktu   = new JLabel("Waktu (HH:MM):");

        txtIdKelas   = new JTextField(10);
        txtIdKelas.setEditable(false); // identity dari DB
        txtNamaKelas = new JTextField(15);
        txtWaktu     = new JTextField(10);

        cmbInstruktur = new JComboBox<>();
        cmbHari = new JComboBox<>(new String[]{
                "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"
        });

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Hapus");
        JButton btnReset  = new JButton("Reset");

        // ========= susun form =========
        addForm(formPanel, gbc, 0, lblId,    txtIdKelas);
        addForm(formPanel, gbc, 1, lblNama,  txtNamaKelas);
        addForm(formPanel, gbc, 2, lblInstr, cmbInstruktur);
        addForm(formPanel, gbc, 3, lblHari,  cmbHari);
        addForm(formPanel, gbc, 4, lblWaktu, txtWaktu);

        // ========= tombol =========
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(btnSimpan);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnReset);

        gbc.gridy = 5;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        // ========================== TABLE PANEL ==========================
        String[] columns = {"ID", "Nama Kelas", "ID Instruktur", "Hari", "Waktu"};
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // tabel readonly
            }
        };
        table = new JTable(model);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Data Jadwal Kelas"));

        add(formPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        // ========================== LOAD DATA AWAL ==========================
        loadInstruktur();
        loadTable();

        // ========================== ACTION BUTTON ==========================
        btnSimpan.addActionListener(e -> simpanData());
        btnUpdate.addActionListener(e -> updateData());
        btnDelete.addActionListener(e -> deleteData());
        btnReset.addActionListener(e -> resetForm());

        table.getSelectionModel().addListSelectionListener(e -> tableKlik());
    }

    // Helper menambah komponen ke form
    private void addForm(JPanel panel, GridBagConstraints gbc, int y,
                         JComponent label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = y;
        panel.add(label, gbc);
        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    // ============================ DB CONNECTION ============================
    private Connection getConnection() throws SQLException {
        return DatabaseConnection.getConnection();
    }

    // ============================ LOAD INSTRUKTUR ============================
    private void loadInstruktur() {
        String sql = "SELECT id_instruktur, nama_instruktur " +
                     "FROM instruktur_gym ORDER BY id_instruktur";

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            cmbInstruktur.removeAllItems();
            cmbInstruktur.addItem("- Pilih Instruktur -");

            while (rs.next()) {
                int id  = rs.getInt("id_instruktur");
                String nama = rs.getString("nama_instruktur");
                cmbInstruktur.addItem(id + " - " + nama);
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error load instruktur: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================ LOAD TABEL ============================
    private void loadTable() {
        String sql = "SELECT id_kelas, nama_kelas, id_instruktur, hari, waktu " +
                     "FROM jadwal_kelas ORDER BY id_kelas";

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id_kelas"),
                        rs.getString("nama_kelas"),
                        rs.getInt("id_instruktur"),
                        rs.getString("hari"),
                        rs.getString("waktu")
                });
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error load table: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getInstrukturId() {
        String selected = (String) cmbInstruktur.getSelectedItem();
        if (selected == null || selected.equals("- Pilih Instruktur -")) {
            return 0;
        }
        // format: "<id> - <nama>"
        return Integer.parseInt(selected.split(" - ")[0]);
    }

    // ============================ SIMPAN ============================
    private void simpanData() {
        if (txtNamaKelas.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kelas wajib diisi!");
            return;
        }
        if (cmbInstruktur.getSelectedIndex() <= 0) {
            JOptionPane.showMessageDialog(this, "Pilih instruktur!");
            return;
        }
        if (txtWaktu.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Waktu wajib diisi (format HH:MM)!");
            return;
        }

        // PERBAIKAN: cast parameter waktu ke tipe TIME
        String sql = "INSERT INTO jadwal_kelas (nama_kelas, hari, waktu, id_instruktur) " +
                     "VALUES (?, ?::hari_enum, ?::time, ?)";

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, txtNamaKelas.getText().trim());
            pst.setString(2, cmbHari.getSelectedItem().toString());    // enum hari
            pst.setString(3, txtWaktu.getText().trim());               // "07:00" atau "07:00:00"
            pst.setInt(4, getInstrukturId());

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil disimpan!");

            loadTable();
            resetForm();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error simpan: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================ UPDATE ============================
    private void updateData() {
        if (txtIdKelas.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data pada tabel terlebih dahulu!");
            return;
        }

        // PERBAIKAN: waktu juga di-cast ke TIME
        String sql = "UPDATE jadwal_kelas SET " +
                     "nama_kelas    = ?, " +
                     "hari          = ?::hari_enum, " +
                     "waktu         = ?::time, " +
                     "id_instruktur = ? " +
                     "WHERE id_kelas = ?";

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, txtNamaKelas.getText().trim());
            pst.setString(2, cmbHari.getSelectedItem().toString());
            pst.setString(3, txtWaktu.getText().trim());
            pst.setInt(4, getInstrukturId());
            pst.setInt(5, Integer.parseInt(txtIdKelas.getText().trim()));

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Data berhasil diupdate!");

            loadTable();
            resetForm();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error update: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================ DELETE ============================
    private void deleteData() {
        if (txtIdKelas.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Pilih data yang ingin dihapus!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Yakin ingin menghapus data ini?",
                "Konfirmasi", JOptionPane.YES_NO_OPTION);

        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM jadwal_kelas WHERE id_kelas = ?";

        try (Connection conn = getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, Integer.parseInt(txtIdKelas.getText().trim()));
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
            loadTable();
            resetForm();

        } catch (Exception e) {
            JOptionPane.showMessageDialog(this,
                    "Error delete: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ============================ TABLE → FORM ============================
    private void tableKlik() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        txtIdKelas.setText(model.getValueAt(row, 0).toString());
        txtNamaKelas.setText(model.getValueAt(row, 1).toString());

        int idInstruktur = (int) model.getValueAt(row, 2);
        for (int i = 0; i < cmbInstruktur.getItemCount(); i++) {
            String item = cmbInstruktur.getItemAt(i);
            if (item != null && item.startsWith(idInstruktur + " -")) {
                cmbInstruktur.setSelectedIndex(i);
                break;
            }
        }

        cmbHari.setSelectedItem(model.getValueAt(row, 3).toString());
        txtWaktu.setText(model.getValueAt(row, 4).toString());
    }

    // ============================ RESET FORM ============================
    private void resetForm() {
        txtIdKelas.setText("");
        txtNamaKelas.setText("");
        txtWaktu.setText("");
        cmbInstruktur.setSelectedIndex(0);
        cmbHari.setSelectedIndex(0);
        table.clearSelection();
    }
}
