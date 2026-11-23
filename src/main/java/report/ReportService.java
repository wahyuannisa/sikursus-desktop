package report;

import config.Database;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperExportManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.util.JRLoader;
import net.sf.jasperreports.view.JasperViewer;

/**
 * Service laporan (Pertemuan 12 dan 13).
 *
 * Alur: aplikasi Java -> Map parameter + Connection -> JasperFillManager
 * -> JasperPrint -> JasperViewer / export PDF.
 *
 * Resource report dicari di classpath folder /report/ :
 *   1) nama.jasper (hasil Compile Report di Jaspersoft Studio) - dipakai lebih dulu;
 *   2) nama.jrxml  - cadangan: dikompilasi saat dijalankan bila .jasper tidak ada
 *      atau versinya tidak cocok dengan runtime.
 */
public final class ReportService {

    public static final String LAPORAN_PESERTA = "laporan_peserta";
    public static final String LAPORAN_PENDAFTARAN = "laporan_pendaftaran";
    public static final String LAPORAN_PEMBAYARAN = "laporan_pembayaran";

    private ReportService() {
    }

    // ------------------------------------------------------------------
    // Inti: muat report + isi dengan parameter
    // ------------------------------------------------------------------
    private static JasperReport muatReport(String nama) throws Exception {
        try (InputStream in = ReportService.class
                .getResourceAsStream("/report/" + nama + ".jasper")) {
            if (in != null) {
                try {
                    return (JasperReport) JRLoader.loadObject(in);
                } catch (Exception | LinkageError ex) {
                    System.err.println("[ReportService] " + nama + ".jasper gagal dimuat ("
                            + ex + "); mencoba mengompilasi .jrxml");
                }
            }
        }
        try (InputStream src = ReportService.class
                .getResourceAsStream("/report/" + nama + ".jrxml")) {
            if (src == null) {
                throw new IllegalStateException("File " + nama
                        + ".jasper / .jrxml tidak ditemukan di folder resource /report/");
            }
            return JasperCompileManager.compileReport(src);
        }
    }

    /** Mengisi report dengan koneksi database + Map parameter. */
    public static JasperPrint isiLaporan(String nama, Map<String, Object> params)
            throws Exception {
        JasperReport report = muatReport(nama);
        try (Connection conn = Database.getConnection()) {
            return JasperFillManager.fillReport(report, params, conn);
        }
    }

    private static boolean kosong(JasperPrint print) {
        return print.getPages() == null || print.getPages().isEmpty();
    }

    private static void galat(String judul, Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(null,
                "Gagal membuka laporan: " + ex.getMessage(), judul,
                JOptionPane.ERROR_MESSAGE);
    }

    // ------------------------------------------------------------------
    // Pertemuan 12 - laporan peserta (tanpa parameter)
    // ------------------------------------------------------------------
    public static void tampilkanLaporanPeserta() {
        try {
            JasperPrint print = isiLaporan(LAPORAN_PESERTA, new HashMap<String, Object>());
            if (kosong(print)) {
                JOptionPane.showMessageDialog(null, "Data peserta belum ada.",
                        "Laporan Peserta", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JasperViewer.viewReport(print, false); // false = tutup viewer tidak menutup aplikasi
        } catch (Exception ex) {
            galat("Laporan Peserta", ex);
        }
    }

    /** Ekspor laporan peserta ke PDF (mis. Laporan_Peserta_SIKURSUS.pdf). */
    public static boolean eksporLaporanPesertaPdf(File tujuan) {
        try {
            JasperPrint print = isiLaporan(LAPORAN_PESERTA, new HashMap<String, Object>());
            if (kosong(print)) {
                JOptionPane.showMessageDialog(null, "Data peserta belum ada.");
                return false;
            }
            JasperExportManager.exportReportToPdfFile(print, tujuan.getAbsolutePath());
            return true;
        } catch (Exception ex) {
            galat("Export PDF", ex);
            return false;
        }
    }

    // ------------------------------------------------------------------
    // Pertemuan 13 - laporan pendaftaran dengan parameter ID
    // ------------------------------------------------------------------
    public static void cetakPendaftaran(int idPendaftaran) {
        try {
            Map<String, Object> params = new HashMap<>();
            // Key & tipe HARUS sama dengan parameter di laporan_pendaftaran.jrxml
            params.put("P_ID_PENDAFTARAN", idPendaftaran); // java.lang.Integer
            System.out.println("[ReportService] fill " + LAPORAN_PENDAFTARAN
                    + " P_ID_PENDAFTARAN=" + idPendaftaran);
            JasperPrint print = isiLaporan(LAPORAN_PENDAFTARAN, params);
            if (kosong(print)) {
                JOptionPane.showMessageDialog(null, "Data laporan tidak ditemukan.");
                return;
            }
            JasperViewer.viewReport(print, false);
        } catch (Exception ex) {
            galat("Laporan Pendaftaran", ex);
        }
    }

    // ------------------------------------------------------------------
    // Pertemuan 13 - laporan pembayaran dengan rentang tanggal
    // ------------------------------------------------------------------
    private static JasperPrint isiPembayaran(Date awal, Date akhir) throws Exception {
        if (awal == null || akhir == null) {
            throw new IllegalArgumentException("Tanggal awal dan akhir wajib diisi.");
        }
        if (awal.after(akhir)) {
            throw new IllegalArgumentException(
                    "Tanggal awal tidak boleh setelah tanggal akhir.");
        }
        Map<String, Object> params = new HashMap<>();
        params.put("P_TANGGAL_AWAL", awal);   // java.sql.Date
        params.put("P_TANGGAL_AKHIR", akhir); // java.sql.Date
        return isiLaporan(LAPORAN_PEMBAYARAN, params);
    }

    public static void cetakPembayaran(Date awal, Date akhir) {
        try {
            JasperPrint print = isiPembayaran(awal, akhir);
            if (kosong(print)) {
                JOptionPane.showMessageDialog(null,
                        "Tidak ada transaksi pembayaran pada periode " + awal
                        + " s/d " + akhir + ".", "Laporan Pembayaran",
                        JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            JasperViewer.viewReport(print, false);
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Validasi",
                    JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            galat("Laporan Pembayaran", ex);
        }
    }

    public static boolean eksporPembayaranPdf(Date awal, Date akhir, File tujuan) {
        try {
            JasperPrint print = isiPembayaran(awal, akhir);
            if (kosong(print)) {
                JOptionPane.showMessageDialog(null,
                        "Tidak ada transaksi pada periode tersebut; PDF tidak dibuat.");
                return false;
            }
            JasperExportManager.exportReportToPdfFile(print, tujuan.getAbsolutePath());
            return true;
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(null, ex.getMessage(), "Validasi",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        } catch (Exception ex) {
            galat("Export PDF", ex);
            return false;
        }
    }
}
