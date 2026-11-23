package model;

/** Model Kelas: satu kelas = satu kursus yang diajar satu instruktur. */
public class Kelas {

    private int idKelas;
    private String namaKelas;
    private int idKursus;
    private int idInstruktur;
    private String hari;
    private String jam;
    // Hanya untuk tampilan tabel (hasil JOIN), tidak disimpan.
    private String namaKursus = "";
    private String namaInstruktur = "";

    public Kelas() {
    }

    public Kelas(int idKelas, String namaKelas, int idKursus, int idInstruktur,
            String hari, String jam) {
        this.idKelas = idKelas;
        setNamaKelas(namaKelas);
        this.idKursus = idKursus;
        this.idInstruktur = idInstruktur;
        setHari(hari);
        setJam(jam);
    }

    public int getIdKelas() {
        return idKelas;
    }

    public void setIdKelas(int idKelas) {
        this.idKelas = idKelas;
    }

    public String getNamaKelas() {
        return namaKelas;
    }

    public final void setNamaKelas(String namaKelas) {
        if (namaKelas == null || namaKelas.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama kelas wajib diisi");
        }
        this.namaKelas = namaKelas.trim();
    }

    public int getIdKursus() {
        return idKursus;
    }

    public void setIdKursus(int idKursus) {
        this.idKursus = idKursus;
    }

    public int getIdInstruktur() {
        return idInstruktur;
    }

    public void setIdInstruktur(int idInstruktur) {
        this.idInstruktur = idInstruktur;
    }

    public String getHari() {
        return hari;
    }

    public final void setHari(String hari) {
        if (hari == null || hari.trim().isEmpty()) {
            throw new IllegalArgumentException("Hari wajib diisi");
        }
        this.hari = hari.trim();
    }

    public String getJam() {
        return jam;
    }

    public final void setJam(String jam) {
        if (jam == null || jam.trim().isEmpty()) {
            throw new IllegalArgumentException("Jam wajib diisi");
        }
        this.jam = jam.trim();
    }

    public String getNamaKursus() {
        return namaKursus;
    }

    public void setNamaKursus(String namaKursus) {
        this.namaKursus = namaKursus == null ? "" : namaKursus;
    }

    public String getNamaInstruktur() {
        return namaInstruktur;
    }

    public void setNamaInstruktur(String namaInstruktur) {
        this.namaInstruktur = namaInstruktur == null ? "" : namaInstruktur;
    }
}
