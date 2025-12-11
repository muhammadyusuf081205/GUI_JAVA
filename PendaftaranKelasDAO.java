package dao;

import model.PendaftaranKelas;
import util.DatabaseConnection;

import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PendaftaranKelasDAO {

    public boolean addPendaftaran(PendaftaranKelas pendaftaran) {
        String sql = "INSERT INTO pendaftaran_kelas " +
                     "(id_member, id_kelas, nama_kelas, nama_member, tanggal_daftar, catatan, " +
                     " id_instruktur, nama_instruktur) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, pendaftaran.getIdMember());
            pstmt.setInt(2, pendaftaran.getIdKelas());
            pstmt.setString(3, pendaftaran.getNamaKelas());
            pstmt.setString(4, pendaftaran.getNamaMember());
            pstmt.setDate(5, Date.valueOf(pendaftaran.getTanggalDaftar()));
            pstmt.setString(6, pendaftaran.getCatatan());
            pstmt.setInt(7, pendaftaran.getIdInstruktur());
            pstmt.setString(8, pendaftaran.getNamaInstruktur());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error add pendaftaran: " + e.getMessage());
            return false;
        }
    }

    public List<PendaftaranKelas> getAll() {
        List<PendaftaranKelas> list = new ArrayList<>();

        String sql = """
                SELECT id_pendaftaran, id_member, id_kelas, nama_kelas, nama_member,
                       tanggal_daftar, catatan, id_instruktur, nama_instruktur
                FROM pendaftaran_kelas
                ORDER BY id_pendaftaran
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                PendaftaranKelas p = new PendaftaranKelas();
                p.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                p.setIdMember(rs.getInt("id_member"));
                p.setIdKelas(rs.getInt("id_kelas"));
                p.setNamaKelas(rs.getString("nama_kelas"));
                p.setNamaMember(rs.getString("nama_member"));
                p.setTanggalDaftar(rs.getDate("tanggal_daftar").toLocalDate());
                p.setCatatan(rs.getString("catatan"));
                p.setIdInstruktur(rs.getInt("id_instruktur"));
                p.setNamaInstruktur(rs.getString("nama_instruktur"));

                list.add(p);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error getAll pendaftaran: " + e.getMessage());
        }

        return list;
    }

    public boolean update(PendaftaranKelas p) {
        String sql = """
                UPDATE pendaftaran_kelas SET
                    id_member      = ?,
                    id_kelas       = ?,
                    nama_kelas     = ?,
                    nama_member    = ?,
                    tanggal_daftar = ?,
                    catatan        = ?,
                    id_instruktur  = ?,
                    nama_instruktur= ?
                WHERE id_pendaftaran = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, p.getIdMember());
            ps.setInt(2, p.getIdKelas());
            ps.setString(3, p.getNamaKelas());
            ps.setString(4, p.getNamaMember());
            ps.setDate(5, Date.valueOf(p.getTanggalDaftar()));
            ps.setString(6, p.getCatatan());
            ps.setInt(7, p.getIdInstruktur());
            ps.setString(8, p.getNamaInstruktur());
            ps.setInt(9, p.getIdPendaftaran());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error update pendaftaran: " + e.getMessage());
            return false;
        }
    }

    public boolean delete(int idPendaftaran) {
        String sql = "DELETE FROM pendaftaran_kelas WHERE id_pendaftaran = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, idPendaftaran);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error delete pendaftaran: " + e.getMessage());
            return false;
        }
    }
}
