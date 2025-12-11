package model;

import java.time.LocalTime;

public class JadwalKelas {
    private int idKelas;
    private String namaKelas;
    private String hari;        // enum hari_enum
    private LocalTime waktu;
    private int idInstruktur;

    public int getIdKelas() { return idKelas; }
    public void setIdKelas(int idKelas) { this.idKelas = idKelas; }

    public String getNamaKelas() { return namaKelas; }
    public void setNamaKelas(String namaKelas) { this.namaKelas = namaKelas; }

    public String getHari() { return hari; }
    public void setHari(String hari) { this.hari = hari; }

    public LocalTime getWaktu() { return waktu; }
    public void setWaktu(LocalTime waktu) { this.waktu = waktu; }

    public int getIdInstruktur() { return idInstruktur; }
    public void setIdInstruktur(int idInstruktur) { this.idInstruktur = idInstruktur; }
}
