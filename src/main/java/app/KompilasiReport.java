package app;

import java.io.File;
import net.sf.jasperreports.engine.JasperCompileManager;
import report.ReportService;

/**
 * Alat bantu Pertemuan 12 & 13: mengompilasi semua .jrxml menjadi .jasper
 * memakai library JasperReports 6.21.5 milik project ini (versi sama dengan
 * runtime, jadi tidak akan terjadi InvalidClass / compatibility error),
 * lalu membuat Laporan_Peserta_SIKURSUS.pdf.
 *
 * Cara pakai (NetBeans): klik kanan file ini > Run File.
 * Hasil:
 *   src/main/resources/report/*.jasper
 *   Laporan_Peserta_SIKURSUS.pdf  (di folder project; butuh MySQL aktif)
 * Setelah itu lakukan Clean and Build.
 *
 * Catatan: untuk panduan dosen, .jasper idealnya dikompilasi di Jaspersoft
 * Studio 6.21.5. File dari class ini setara dan boleh dipakai bila Studio
 * belum tersedia.
 */
public class KompilasiReport {

    private static final String DIR = "src/main/resources/report/";
    private static final String[] NAMA = {
        "laporan_peserta", "laporan_pendaftaran", "laporan_pembayaran"
    };

    public static void main(String[] args) {
        for (String n : NAMA) {
            try {
                JasperCompileManager.compileReportToFile(
                        DIR + n + ".jrxml", DIR + n + ".jasper");
                System.out.println("[OK]    " + n + ".jasper dibuat");
            } catch (Exception ex) {
                System.out.println("[GAGAL] " + n + " : " + ex.getMessage());
                ex.printStackTrace();
            }
        }
        File pdf = new File("Laporan_Peserta_SIKURSUS.pdf");
        if (ReportService.eksporLaporanPesertaPdf(pdf)) {
            System.out.println("[OK]    PDF dibuat: " + pdf.getAbsolutePath());
        } else {
            System.out.println("[GAGAL] PDF tidak dibuat. Pastikan MySQL (Laragon) aktif "
                    + "dan db_sikursus sudah di-import.");
        }
    }
}
