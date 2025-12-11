package dao;

import model.Member;
import util.DatabaseConnection;

import javax.swing.*;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    // INSERT ke member_gym
    public boolean addMember(Member member) {
        String sql = """
                INSERT INTO member_gym
                (id_member, nama_member, alamat, no_telepon, email, tanggal_daftar, jenis_member, catatan)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, Integer.parseInt(member.getId()));
            pstmt.setString(2, member.getNama());
            pstmt.setString(3, member.getAlamat());
            pstmt.setString(4, member.getNoTelepon());
            pstmt.setString(5, member.getEmail());

            LocalDate tgl = member.getTanggalDaftar();
            if (tgl == null) {
                tgl = LocalDate.now();
            }
            pstmt.setDate(6, Date.valueOf(tgl));

            pstmt.setString(7, member.getJenisMember());
            pstmt.setString(8, member.getCatatan());

            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error Add Member: " + e.getMessage());
            return false;
        }
    }

    // SELECT semua member dari member_gym
    public List<Member> getAllMembers() {
        List<Member> members = new ArrayList<>();
        String sql = """
                SELECT id_member, nama_member, alamat, no_telepon, email,
                       tanggal_daftar, jenis_member, catatan
                FROM member_gym
                ORDER BY nama_member
                """;

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {

                Member member = new Member();
                member.setId(String.valueOf(rs.getInt("id_member")));
                member.setNama(rs.getString("nama_member"));
                member.setAlamat(rs.getString("alamat"));
                member.setNoTelepon(rs.getString("no_telepon"));
                member.setEmail(rs.getString("email"));

                Date tgl = rs.getDate("tanggal_daftar");
                if (tgl != null) {
                    member.setTanggalDaftar(tgl.toLocalDate());
                }

                member.setJenisMember(rs.getString("jenis_member"));
                member.setCatatan(rs.getString("catatan"));

                members.add(member);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error Get Members: " + e.getMessage());
        }
        return members;
    }

    // DELETE member_gym
    public boolean deleteMember(String id) {
        String sql = "DELETE FROM member_gym WHERE id_member = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, Integer.parseInt(id));
            return pstmt.executeUpdate() > 0;

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error Delete Member: " + e.getMessage());
            return false;
        }
    }

    // Generate ID baru dari MAX(id_member) + 1
    public String generateId() {
        String sql = "SELECT MAX(id_member) AS max_id FROM member_gym";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                int maxId = rs.getInt("max_id");
                return String.valueOf(maxId + 1);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Error Generate ID Member: " + e.getMessage());
        }

        return "1";
    }

    // OPSIONAL: sample data, kalau mau tetap dipakai bisa disesuaikan lagi.
    public void insertSampleData() {
        // bisa diisi lagi kalau kamu masih butuh dummy data
    }
}
