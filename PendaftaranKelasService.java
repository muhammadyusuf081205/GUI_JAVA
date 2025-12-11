package service;

import model.PendaftaranKelas;
import util.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PendaftaranKelasService {

    // =================== AMBIL SEMUA DATA UNTUK TABEL ===================
    public List<PendaftaranKelas> getAll() {
        List<PendaftaranKelas> list = new ArrayList<>();

        String sql =
            "SELECT p.id_pendaftaran, " +
            "       p.id_member, m.nama_member, " +
            "       p.id_kelas,  k.nama_kelas, " +
            "       p.tanggal_daftar, " +
            "       k.id_instruktur, i.nama_instruktur, " +
            "       p.catatan " +
            "FROM pendaftaran_kelas p " +
            "JOIN member_gym m      ON p.id_member = m.id_member " +
            "JOIN jadwal_kelas k    ON p.id_kelas  = k.id_kelas " +
            "JOIN instruktur_gym i  ON k.id_instruktur = i.id_instruktur " +
            "ORDER BY p.id_pendaftaran";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                PendaftaranKelas p = new PendaftaranKelas();
                p.setIdPendaftaran(rs.getInt("id_pendaftaran"));
                p.setIdMember(rs.getInt("id_member"));
                p.setNamaMember(rs.getString("nama_member"));
                p.setIdKelas(rs.getInt("id_kelas"));
                p.setNamaKelas(rs.getString("nama_kelas"));

                Date tgl = rs.getDate("tanggal_daftar");
                if (tgl != null) {
                    p.setTanggalDaftar(tgl.toLocalDate());
                }

                p.setIdInstruktur(rs.getInt("id_instruktur"));
                p.setNamaInstruktur(rs.getString("nama_instruktur"));
                p.setCatatan(rs.getString("catatan"));

                list.add(p);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    // =================== DAFTAR KELAS ===================
    /**
     * Insert satu baris ke pendaftaran_kelas.
     * Tabel-mu:
     *  id_pendaftaran  INT GENERATED ALWAYS AS IDENTITY,
     *  id_member       INT NOT NULL,
     *  id_kelas        INT NOT NULL,
     *  nama_kelas      VARCHAR(100),
     *  nama_member     VARCHAR(100),
     *  tanggal_daftar  DATE NOT NULL,
     *  catatan         TEXT,
     *  id_instruktur   INT NOT NULL,
     *  nama_instruktur VARCHAR(100)
     */
    public boolean daftar(int idMember, int idKelas, String catatan) throws SQLException {

        // Kita isi nama_member, nama_kelas, id_instruktur, nama_instruktur
        // dulu lewat SELECT, baru INSERT ke pendaftaran_kelas.
        String sqlMember =
            "SELECT nama_member FROM member_gym WHERE id_member = ?";
        String sqlKelas =
            "SELECT k.nama_kelas, k.id_instruktur, i.nama_instruktur " +
            "FROM jadwal_kelas k " +
            "JOIN instruktur_gym i ON i.id_instruktur = k.id_instruktur " +
            "WHERE k.id_kelas = ?";

        String namaMember;
        String namaKelas;
        int idInstruktur;
        String namaInstruktur;

        try (Connection conn = DatabaseConnection.getConnection()) {
            conn.setAutoCommit(false); // biar aman, pakai transaks

            // --- ambil nama member ---
            try (PreparedStatement pst = conn.prepareStatement(sqlMember)) {
                pst.setInt(1, idMember);
                try (ResultSet rs = pst.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Member dengan ID " + idMember + " tidak ditemukan.");
                    }
                    namaMember = rs.getString("nama_member");
                }
            }

            // --- ambil data kelas + instruktur ---
            try (PreparedStatement pst = conn.prepareStatement(sqlKelas)) {
                pst.setInt(1, idKelas);
                try (ResultSet rs = pst.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Kelas dengan ID " + idKelas + " tidak ditemukan.");
                    }
                    namaKelas      = rs.getString("nama_kelas");
                    idInstruktur   = rs.getInt("id_instruktur");
                    namaInstruktur = rs.getString("nama_instruktur");
                }
            }

            // --- INSERT ke pendaftaran_kelas ---
            String sqlInsert =
                "INSERT INTO pendaftaran_kelas " +
                " (id_member, id_kelas, nama_kelas, nama_member, " +
                "  tanggal_daftar, catatan, id_instruktur, nama_instruktur) " +
                "VALUES (?, ?, ?, ?, CURRENT_DATE, ?, ?, ?)";

            try (PreparedStatement pst = conn.prepareStatement(sqlInsert)) {
                pst.setInt(1, idMember);
                pst.setInt(2, idKelas);
                pst.setString(3, namaKelas);
                pst.setString(4, namaMember);

                if (catatan == null || catatan.isBlank()) {
                    pst.setNull(5, Types.VARCHAR);
                } else {
                    pst.setString(5, catatan);
                }

                pst.setInt(6, idInstruktur);
                pst.setString(7, namaInstruktur);

                pst.executeUpdate();
            }

            conn.commit();
            return true;

        } catch (SQLException e) {
            e.printStackTrace();
            throw e; // biar pesan aslinya muncul di dialog "Error daftar: ..."
        }
    }

    // =================== UPDATE CATATAN ===================
    public boolean updateCatatan(int idPendaftaran, String catatan) {
        String sql =
            "UPDATE pendaftaran_kelas " +
            "SET catatan = ? " +
            "WHERE id_pendaftaran = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            if (catatan == null || catatan.isBlank()) {
                pst.setNull(1, Types.VARCHAR);
            } else {
                pst.setString(1, catatan);
            }
            pst.setInt(2, idPendaftaran);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // =================== HAPUS PENDAFTARAN ===================
    public boolean delete(int idPendaftaran) {
        String sql = "DELETE FROM pendaftaran_kelas WHERE id_pendaftaran = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, idPendaftaran);
            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
