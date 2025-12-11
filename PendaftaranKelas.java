package model;

import java.time.LocalDate;

public class PendaftaranKelas {
    private int idPendaftaran;
    private int idMember;
    private int idKelas;
    private String namaKelas;
    private String namaMember;
    private LocalDate tanggalDaftar;
    private String catatan;
    private int idInstruktur;
    private String namaInstruktur;

    public int getIdPendaftaran() { return idPendaftaran; }
    public void setIdPendaftaran(int idPendaftaran) { this.idPendaftaran = idPendaftaran; }

    public int getIdMember() { return idMember; }
    public void setIdMember(int idMember) { this.idMember = idMember; }

    public int getIdKelas() { return idKelas; }
    public void setIdKelas(int idKelas) { this.idKelas = idKelas; }

    public String getNamaKelas() { return namaKelas; }
    public void setNamaKelas(String namaKelas) { this.namaKelas = namaKelas; }

    public String getNamaMember() { return namaMember; }
    public void setNamaMember(String namaMember) { this.namaMember = namaMember; }

    public LocalDate getTanggalDaftar() { return tanggalDaftar; }
    public void setTanggalDaftar(LocalDate tanggalDaftar) { this.tanggalDaftar = tanggalDaftar; }

    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }

    public int getIdInstruktur() { return idInstruktur; }
    public void setIdInstruktur(int idInstruktur) { this.idInstruktur = idInstruktur; }

    public String getNamaInstruktur() { return namaInstruktur; }
    public void setNamaInstruktur(String namaInstruktur) { this.namaInstruktur = namaInstruktur; }
}
