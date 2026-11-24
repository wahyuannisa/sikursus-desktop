package app;

import java.io.File;
import net.sf.jasperreports.engine.JasperCompileManager;
import report.ReportService;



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
