package model;

import java.time.LocalDate;

/** Model Pendaftaran: menghubungkan satu peserta dengan satu kelas. */
public class Pendaftaran {

    private int idPendaftaran;
    private int idPeserta;
    private int idKelas;
    private LocalDate tanggalDaftar;
    private String status;
    // Hanya untuk tampilan tabel (hasil JOIN), tidak disimpan.
    private String nim = "";
    private String namaPeserta = "";
    private String namaKelas = "";
    private String namaKursus = "";

    public Pendaftaran() {
    }

    public Pendaftaran(int idPendaftaran, int idPeserta, int idKelas,
            LocalDate tanggalDaftar, String status) {
        this.idPendaftaran = idPendaftaran;
        setIdPeserta(idPeserta);
        setIdKelas(idKelas);
        setTanggalDaftar(tanggalDaftar);
        setStatus(status);
    }

    public int getIdPendaftaran() {
        return idPendaftaran;
    }

    public void setIdPendaftaran(int idPendaftaran) {
        this.idPendaftaran = idPendaftaran;
    }

    public int getIdPeserta() {
        return idPeserta;
    }

    public final void setIdPeserta(int idPeserta) {
        if (idPeserta <= 0) {
            throw new IllegalArgumentException("Peserta wajib dipilih");
        }
        this.idPeserta = idPeserta;
    }

    public int getIdKelas() {
        return idKelas;
    }

    public final void setIdKelas(int idKelas) {
        if (idKelas <= 0) {
            throw new IllegalArgumentException("Kelas wajib dipilih");
        }
        this.idKelas = idKelas;
    }

    public LocalDate getTanggalDaftar() {
        return tanggalDaftar;
    }

    public final void setTanggalDaftar(LocalDate tanggalDaftar) {
        if (tanggalDaftar == null) {
            throw new IllegalArgumentException("Tanggal daftar wajib diisi");
        }
        this.tanggalDaftar = tanggalDaftar;
    }

    public String getStatus() {
        return status;
    }

    public final void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status wajib dipilih");
        }
        this.status = status.trim();
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim == null ? "" : nim;
    }

    public String getNamaPeserta() {
        return namaPeserta;
    }

    public void setNamaPeserta(String namaPeserta) {
        this.namaPeserta = namaPeserta == null ? "" : namaPeserta;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public void setNamaKelas(String namaKelas) {
        this.namaKelas = namaKelas == null ? "" : namaKelas;
    }

    public String getNamaKursus() {
        return namaKursus;
    }

    public void setNamaKursus(String namaKursus) {
        this.namaKursus = namaKursus == null ? "" : namaKursus;
    }
}
