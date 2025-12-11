// src/service/JadwalKelasService.java
package service;

import dao.JadwalKelasDAO;
import model.JadwalKelas;

import java.util.List;

public class JadwalKelasService {

    private final JadwalKelasDAO jadwalKelasDAO;

    public JadwalKelasService() {
        this.jadwalKelasDAO = new JadwalKelasDAO();
    }

    // =============== CREATE ===============
    public boolean addJadwal(JadwalKelas jadwal) {
        if (jadwal == null) return false;
        return jadwalKelasDAO.insert(jadwal);
    }

    // =============== READ ===============
    public List<JadwalKelas> getAllJadwal() {
        return jadwalKelasDAO.getAll();
    }

    public JadwalKelas findById(int idKelas) {
        return jadwalKelasDAO.findById(idKelas);
    }

    public JadwalKelas findByNamaAndHari(String namaKelas, String hari) {
        return jadwalKelasDAO.findByNamaAndHari(namaKelas, hari);
    }

    // =============== UPDATE ===============
    public boolean updateJadwal(JadwalKelas jadwal) {
        if (jadwal == null) return false;
        return jadwalKelasDAO.update(jadwal);
    }

    // =============== DELETE ===============
    public boolean deleteJadwal(int idKelas) {
        return jadwalKelasDAO.delete(idKelas);
    }
}
