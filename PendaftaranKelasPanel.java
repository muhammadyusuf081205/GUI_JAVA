package view.panels;

import model.PendaftaranKelas;
import service.PendaftaranKelasService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PendaftaranKelasPanel extends JPanel {

    private JTextField txtIdMember, txtIdKelas, txtCatatan, txtIdPendaftaran;
    private JTable table;
    private DefaultTableModel model;

    private final PendaftaranKelasService service = new PendaftaranKelasService();

    public PendaftaranKelasPanel() {
        setLayout(new BorderLayout());

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Pendaftaran Kelas"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblIdPendaftaran = new JLabel("ID Pendaftaran:");
        JLabel lblIdMember      = new JLabel("ID Member:");
        JLabel lblIdKelas       = new JLabel("ID Kelas:");
        JLabel lblCatatan       = new JLabel("Catatan:");

        txtIdPendaftaran = new JTextField(10);
        txtIdPendaftaran.setEditable(false);

        txtIdMember = new JTextField(10);
        txtIdKelas  = new JTextField(10);
        txtCatatan  = new JTextField(15);

        JButton btnDaftar = new JButton("Daftar");
        JButton btnUpdate = new JButton("Update Catatan");
        JButton btnDelete = new JButton("Hapus");
        JButton btnReset  = new JButton("Reset");

        int y = 0;
        gbc.gridx = 0; gbc.gridy = y; formPanel.add(lblIdPendaftaran, gbc);
        gbc.gridx = 1; formPanel.add(txtIdPendaftaran, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; formPanel.add(lblIdMember, gbc);
        gbc.gridx = 1; formPanel.add(txtIdMember, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; formPanel.add(lblIdKelas, gbc);
        gbc.gridx = 1; formPanel.add(txtIdKelas, gbc); y++;

        gbc.gridx = 0; gbc.gridy = y; formPanel.add(lblCatatan, gbc);
        gbc.gridx = 1; formPanel.add(txtCatatan, gbc); y++;

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnPanel.add(btnDaftar);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnReset);

        gbc.gridx = 0; gbc.gridy = y; gbc.gridwidth = 2;
        formPanel.add(btnPanel, gbc);

        String[] kolom = {
                "ID Pendaftaran",
                "ID Member",
                "Nama Member",
                "ID Kelas",
                "Nama Kelas",
                "Tanggal Daftar",
                "ID Instruktur",
                "Nama Instruktur",
                "Catatan"
        };
        model = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createTitledBorder("Data Pendaftaran Kelas"));

        add(formPanel, BorderLayout.NORTH);
        add(scroll, BorderLayout.CENTER);

        loadTable();

        btnDaftar.addActionListener(e -> doDaftar());
        btnUpdate.addActionListener(e -> doUpdate());
        btnDelete.addActionListener(e -> doDelete());
        btnReset.addActionListener(e -> resetForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) isiFormDariTable();
        });
    }

    private void loadTable() {
        model.setRowCount(0);
        List<PendaftaranKelas> list = service.getAll();
        for (PendaftaranKelas p : list) {
            model.addRow(new Object[]{
                    p.getIdPendaftaran(),
                    p.getIdMember(),
                    p.getNamaMember(),
                    p.getIdKelas(),
                    p.getNamaKelas(),
                    p.getTanggalDaftar(),
                    p.getIdInstruktur(),
                    p.getNamaInstruktur(),
                    p.getCatatan()
            });
        }
    }

    private void doDaftar() {
        String idMemberStr = txtIdMember.getText().trim();
        String idKelasStr  = txtIdKelas.getText().trim();
        String catatan     = txtCatatan.getText().trim();

        if (idMemberStr.isEmpty() || idKelasStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "ID Member dan ID Kelas wajib diisi!");
            return;
        }

        try {
            int idMember = Integer.parseInt(idMemberStr);
            int idKelas  = Integer.parseInt(idKelasStr);

            boolean ok = service.daftar(idMember, idKelas, catatan);
            if (ok) {
                JOptionPane.showMessageDialog(this, "Pendaftaran berhasil!");
                loadTable();
                resetForm();
            } else {
                JOptionPane.showMessageDialog(this, "Pendaftaran gagal (cek log).");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "ID harus berupa angka!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error daftar: " + ex.getMessage());
        }
    }

    private void doUpdate() {
        String idPStr = txtIdPendaftaran.getText().trim();
        if (idPStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data dari tabel dulu!");
            return;
        }

        int idP = Integer.parseInt(idPStr);
        String catatan = txtCatatan.getText().trim();

        boolean ok = service.updateCatatan(idP, catatan);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Catatan berhasil diupdate!");
            loadTable();
            resetForm();
        } else {
            JOptionPane.showMessageDialog(this, "Update gagal.");
        }
    }

    private void doDelete() {
        String idPStr = txtIdPendaftaran.getText().trim();
        if (idPStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih data dari tabel dulu!");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this, "Hapus pendaftaran ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        int idP = Integer.parseInt(idPStr);
        boolean ok = service.delete(idP);
        if (ok) {
            JOptionPane.showMessageDialog(this, "Data berhasil dihapus!");
            loadTable();
            resetForm();
        } else {
            JOptionPane.showMessageDialog(this, "Hapus gagal.");
        }
    }

    private void isiFormDariTable() {
        int row = table.getSelectedRow();
        if (row == -1) return;

        txtIdPendaftaran.setText(model.getValueAt(row, 0).toString());
        txtIdMember.setText(model.getValueAt(row, 1).toString());
        txtIdKelas.setText(model.getValueAt(row, 3).toString());
        txtCatatan.setText(model.getValueAt(row, 8) == null ? "" : model.getValueAt(row, 8).toString());
    }

    private void resetForm() {
        txtIdPendaftaran.setText("");
        txtIdMember.setText("");
        txtIdKelas.setText("");
        txtCatatan.setText("");
        table.clearSelection();
    }
}
