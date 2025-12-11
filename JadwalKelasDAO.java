package dao;

import model.JadwalKelas;
import util.DatabaseConnection;

import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JadwalKelasDAO {

    // ========================= INSERT =========================
    public boolean insert(JadwalKelas jadwal) {
        String sql = """
                INSERT INTO jadwal_kelas
                (nama_kelas, hari, waktu, id_instruktur)
                VALUES (?, ?::hari_enum, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, jadwal.getNamaKelas());
            ps.setString(2, jadwal.getHari());                // "Senin", "Selasa", dst
            ps.setTime(3, Time.valueOf(jadwal.getWaktu()));   // LocalTime -> Time
            ps.setInt(4, jadwal.getIdInstruktur());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Error insert jadwal_kelas: " + e.getMessage(),
                    "DB Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    // ========================= UPDATE =========================
    public boolean update(JadwalKelas jadwal) {
        String sql = """
                UPDATE jadwal_kelas SET
                    nama_kelas    = ?,
                    hari          = ?::hari_enum,
                    waktu         = ?,
                    id_instruktur = ?
                WHERE id_kelas = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, jadwal.getNamaKelas());
            ps.setString(2, jadwal.getHari());
            ps.setTime(3, Time.valueOf(jadwal.getWaktu()));
            ps.setInt(4, jadwal.getIdInstruktur());
            ps.setInt(5, jadwal.getIdKelas());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Error update jadwal_kelas: " + e.getMessage(),
                    "DB Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    // ========================= DELETE =========================
    public boolean delete(int idKelas) {
        String sql = "DELETE FROM jadwal_kelas WHERE id_kelas = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idKelas);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Error delete jadwal_kelas: " + e.getMessage(),
                    "DB Error",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    // ========================= GET ALL =========================
    public List<JadwalKelas> getAll() {
        List<JadwalKelas> list = new ArrayList<>();

        String sql = """
                SELECT id_kelas, nama_kelas, hari, waktu, id_instruktur
                FROM jadwal_kelas
                ORDER BY id_kelas
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                JadwalKelas j = new JadwalKelas();
                j.setIdKelas(rs.getInt("id_kelas"));
                j.setNamaKelas(rs.getString("nama_kelas"));
                j.setHari(rs.getString("hari"));

                Time t = rs.getTime("waktu");
                if (t != null) {
                    j.setWaktu(t.toLocalTime());
                }

                j.setIdInstruktur(rs.getInt("id_instruktur"));
                list.add(j);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Error getAll jadwal_kelas: " + e.getMessage(),
                    "DB Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        return list;
    }

    // ========================= FIND BY ID =========================
    public JadwalKelas findById(int idKelas) {
        String sql = """
                SELECT id_kelas, nama_kelas, hari, waktu, id_instruktur
                FROM jadwal_kelas
                WHERE id_kelas = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idKelas);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    JadwalKelas j = new JadwalKelas();
                    j.setIdKelas(rs.getInt("id_kelas"));
                    j.setNamaKelas(rs.getString("nama_kelas"));
                    j.setHari(rs.getString("hari"));

                    Time t = rs.getTime("waktu");
                    if (t != null) {
                        j.setWaktu(t.toLocalTime());
                    }

                    j.setIdInstruktur(rs.getInt("id_instruktur"));
                    return j;
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Error findById jadwal_kelas: " + e.getMessage(),
                    "DB Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        return null;
    }

    // ========================= FIND BY NAMA + HARI =========================
    public JadwalKelas findByNamaAndHari(String namaKelas, String hari) {
        String sql = """
                SELECT id_kelas, nama_kelas, hari, waktu, id_instruktur
                FROM jadwal_kelas
                WHERE nama_kelas = ? AND hari = ?::hari_enum
                LIMIT 1
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, namaKelas);
            ps.setString(2, hari);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    JadwalKelas j = new JadwalKelas();
                    j.setIdKelas(rs.getInt("id_kelas"));
                    j.setNamaKelas(rs.getString("nama_kelas"));
                    j.setHari(rs.getString("hari"));

                    Time t = rs.getTime("waktu");
                    if (t != null) {
                        j.setWaktu(t.toLocalTime());
                    }

                    j.setIdInstruktur(rs.getInt("id_instruktur"));
                    return j;
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    null,
                    "Error findByNamaAndHari jadwal_kelas: " + e.getMessage(),
                    "DB Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }

        return null;
    }
}
