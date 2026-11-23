package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Model Pembayaran: milik satu pendaftaran. */
public class Pembayaran {

    private int idPembayaran;
    private int idPendaftaran;
    private LocalDate tanggalBayar;
    private BigDecimal nominal;
    private String metode;
    private String status;
    // Hanya untuk tampilan tabel (hasil JOIN), tidak disimpan.
    private String nim = "";
    private String namaPeserta = "";
    private String namaKelas = "";

    public Pembayaran() {
    }

    public Pembayaran(int idPembayaran, int idPendaftaran, LocalDate tanggalBayar,
            BigDecimal nominal, String metode, String status) {
        this.idPembayaran = idPembayaran;
        setIdPendaftaran(idPendaftaran);
        setTanggalBayar(tanggalBayar);
        setNominal(nominal);
        setMetode(metode);
        setStatus(status);
    }

    public int getIdPembayaran() {
        return idPembayaran;
    }

    public void setIdPembayaran(int idPembayaran) {
        this.idPembayaran = idPembayaran;
    }

    public int getIdPendaftaran() {
        return idPendaftaran;
    }

    public final void setIdPendaftaran(int idPendaftaran) {
        if (idPendaftaran <= 0) {
            throw new IllegalArgumentException("Pendaftaran wajib dipilih");
        }
        this.idPendaftaran = idPendaftaran;
    }

    public LocalDate getTanggalBayar() {
        return tanggalBayar;
    }

    public final void setTanggalBayar(LocalDate tanggalBayar) {
        if (tanggalBayar == null) {
            throw new IllegalArgumentException("Tanggal bayar wajib diisi");
        }
        this.tanggalBayar = tanggalBayar;
    }

    public BigDecimal getNominal() {
        return nominal;
    }

    public final void setNominal(BigDecimal nominal) {
        if (nominal == null || nominal.signum() <= 0) {
            throw new IllegalArgumentException("Nominal harus lebih besar dari 0");
        }
        this.nominal = nominal;
    }

    public String getMetode() {
        return metode;
    }

    public final void setMetode(String metode) {
        if (metode == null || metode.trim().isEmpty()) {
            throw new IllegalArgumentException("Metode pembayaran wajib dipilih");
        }
        this.metode = metode.trim();
    }

    public String getStatus() {
        return status;
    }

    public final void setStatus(String status) {
        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Status pembayaran wajib dipilih");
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
}
