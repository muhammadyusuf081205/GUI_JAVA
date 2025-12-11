package dao;

import model.Instruktur;
import util.DatabaseConnection;

import javax.swing.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InstrukturDAO {

    // ========================= INSERT =========================
    public boolean addInstruktur(Instruktur instruktur) {
        // id_instruktur AUTO (IDENTITY) → tidak perlu di-INSERT
        String sql = """
                INSERT INTO instruktur_gym
                (nama_instruktur, jenis_kelamin, email, usia, keahlian, no_telepon)
                VALUES (?, ?::jenis_kelamin_enum, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, instruktur.getNamaInstruktur());
            pstmt.setString(2, instruktur.getJenisKelamin()); // "L" atau "P"
            pstmt.setString(3, instruktur.getEmail());

            // usia boleh kosong → null di DB
            if (instruktur.getUsia() > 0) {
                pstmt.setInt(4, instruktur.getUsia());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }

            pstmt.setString(5, instruktur.getKeahlian());
            pstmt.setString(6, instruktur.getNoTelepon());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error Add Instruktur: " + e.getMessage(),
                    "DB Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // ========================= SELECT ALL =========================
    public List<Instruktur> getAllInstrukturs() {
        List<Instruktur> list = new ArrayList<>();

        String sql = """
                SELECT id_instruktur, nama_instruktur, jenis_kelamin,
                       email, usia, keahlian, no_telepon
                FROM instruktur_gym
                ORDER BY id_instruktur
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Instruktur i = new Instruktur();

                // model kamu pakai String untuk idInstruktur → kita konversi
                i.setIdInstruktur(String.valueOf(rs.getInt("id_instruktur")));
                i.setNamaInstruktur(rs.getString("nama_instruktur"));
                i.setJenisKelamin(rs.getString("jenis_kelamin"));
                i.setEmail(rs.getString("email"));
                i.setUsia(rs.getInt("usia")); // kalau null → 0
                i.setKeahlian(rs.getString("keahlian"));
                i.setNoTelepon(rs.getString("no_telepon"));

                list.add(i);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error Get Instruktur: " + e.getMessage(),
                    "DB Error", JOptionPane.ERROR_MESSAGE);
        }

        return list;
    }

    // ========================= FIND BY ID =========================
    public Instruktur findById(int idInstruktur) {
        String sql = """
                SELECT id_instruktur, nama_instruktur, jenis_kelamin,
                       email, usia, keahlian, no_telepon
                FROM instruktur_gym
                WHERE id_instruktur = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idInstruktur);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Instruktur i = new Instruktur();
                    i.setIdInstruktur(String.valueOf(rs.getInt("id_instruktur")));
                    i.setNamaInstruktur(rs.getString("nama_instruktur"));
                    i.setJenisKelamin(rs.getString("jenis_kelamin"));
                    i.setEmail(rs.getString("email"));
                    i.setUsia(rs.getInt("usia"));
                    i.setKeahlian(rs.getString("keahlian"));
                    i.setNoTelepon(rs.getString("no_telepon"));
                    return i;
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error Find Instruktur: " + e.getMessage(),
                    "DB Error", JOptionPane.ERROR_MESSAGE);
        }

        return null;
    }

    // ========================= UPDATE =========================
    public boolean updateInstruktur(Instruktur instruktur) {
        String sql = """
                UPDATE instruktur_gym SET
                    nama_instruktur = ?,
                    jenis_kelamin   = ?::jenis_kelamin_enum,
                    email           = ?,
                    usia            = ?,
                    keahlian        = ?,
                    no_telepon      = ?
                WHERE id_instruktur = ?
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, instruktur.getNamaInstruktur());
            pstmt.setString(2, instruktur.getJenisKelamin());
            pstmt.setString(3, instruktur.getEmail());

            if (instruktur.getUsia() > 0) {
                pstmt.setInt(4, instruktur.getUsia());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }

            pstmt.setString(5, instruktur.getKeahlian());
            pstmt.setString(6, instruktur.getNoTelepon());
            pstmt.setInt(7, Integer.parseInt(instruktur.getIdInstruktur()));

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error Update Instruktur: " + e.getMessage(),
                    "DB Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // ========================= DELETE =========================
    public boolean deleteInstruktur(String id) {
        String sql = "DELETE FROM instruktur_gym WHERE id_instruktur = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, Integer.parseInt(id));

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "Error Delete Instruktur: " + e.getMessage(),
                    "DB Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }

    // ========================= GENERATE ID (opsional, utk display saja) =========================
    public String generateId() {
        String sql = "SELECT MAX(id_instruktur) AS max_id FROM instruktur_gym";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                int max = rs.getInt("max_id");
                return String.valueOf(max + 1); // hanya untuk ditampilkan, bukan dipaksa
            }

        } catch (SQLException e) {
            // kalau error, biarkan kosong
        }

        return "";
    }
}
