package view;

import dao.KelasDAO;
import dao.PendaftaranDAO;
import dao.PesertaDAO;
import java.awt.Color;
import java.awt.Dimension;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import model.Kelas;
import model.Pendaftaran;
import model.Peserta;
import report.ReportService;

/**
 * Transaksi Pendaftaran (Pertemuan 13): CRUD + JTable + tombol Cetak Terpilih.
 * Kolom pertama JTable = id_pendaftaran (dipakai sebagai parameter report).
 */
public class PendaftaranFrame extends MasterFrame {

    private final PendaftaranDAO dao = new PendaftaranDAO();
    private final PesertaDAO pesertaDao = new PesertaDAO();
    private final KelasDAO kelasDao = new KelasDAO();
    private List<Pendaftaran> data = new ArrayList<>();
    private int selectedId = -1;

    private final JComboBox<Item> cmbPeserta = new JComboBox<>();
    private final JComboBox<Item> cmbKelas = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField();
    private final JComboBox<String> cmbStatus = new JComboBox<>(
            new String[]{"AKTIF", "SELESAI", "BATAL"});
    private final JButton btnCetakTerpilih = tombol("Cetak Terpilih", new Color(22, 130, 90));

    public PendaftaranFrame() {
        super("Transaksi Pendaftaran Kursus",
                new String[]{"ID", "NIM", "Peserta", "Kelas", "Kursus",
                    "Tanggal Daftar", "Status"});
        addRow("Peserta", cmbPeserta);
        addRow("Kelas", cmbKelas);
        addRow("Tanggal Daftar (yyyy-MM-dd)", txtTanggal);
        addRow("Status", cmbStatus);
        btnCetakTerpilih.setPreferredSize(new Dimension(150, 34));
        btnCetakTerpilih.addActionListener(e -> btnCetakTerpilihActionPerformed());
        tombolTambahan.add(btnCetakTerpilih);
        finishLayout("Cari NIM / Peserta / Kelas / Kursus");
    }

    // ------------------------------------------------------------------
    // Data pendukung
    // ------------------------------------------------------------------
    private void isiCombo() throws SQLException {
        cmbPeserta.removeAllItems();
        for (Peserta p : pesertaDao.findAll()) {
            cmbPeserta.addItem(new Item(p.getId(), p.getNim() + " - " + p.getNama()));
        }
        cmbKelas.removeAllItems();
        for (Kelas k : kelasDao.findAll()) {
            cmbKelas.addItem(new Item(k.getIdKelas(),
                    k.getNamaKelas() + " - " + k.getNamaKursus()));
        }
    }

    private void pilih(JComboBox<Item> combo, Object key) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).key.equals(key)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void tampil(List<Pendaftaran> list) {
        data = list;
        List<Object[]> rows = new ArrayList<>();
        for (Pendaftaran d : list) {
            rows.add(new Object[]{d.getIdPendaftaran(), d.getNim(),
                d.getNamaPeserta(), d.getNamaKelas(), d.getNamaKursus(),
                d.getTanggalDaftar(), d.getStatus()});
        }
        setRows(rows);
    }

    private Pendaftaran dariForm() {
        Item peserta = (Item) cmbPeserta.getSelectedItem();
        Item kelas = (Item) cmbKelas.getSelectedItem();
        if (peserta == null || kelas == null) {
            throw new IllegalArgumentException(
                    "Isi data Peserta dan Kelas (Master) terlebih dahulu.");
        }
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(txtTanggal.getText().trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Format tanggal harus yyyy-MM-dd, contoh 2026-11-01.");
        }
        return new Pendaftaran(Math.max(selectedId, 0), (Integer) peserta.key,
                (Integer) kelas.key, tanggal,
                String.valueOf(cmbStatus.getSelectedItem()));
    }

    // ------------------------------------------------------------------
    // Cetak laporan terpilih (Panduan Tahap 6 + 7)
    // ------------------------------------------------------------------
    private void btnCetakTerpilihActionPerformed() {
        int row = tabel.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Pilih satu data pendaftaran terlebih dahulu.");
            return;
        }
        // Kolom 0 = id_pendaftaran (index mulai dari 0, bukan 1)
        int idPendaftaran = Integer.parseInt(tabel.getValueAt(row, 0).toString());
        System.out.println("ID terpilih: " + idPendaftaran);
        ReportService.cetakPendaftaran(idPendaftaran);
    }

    // ------------------------------------------------------------------
    // Hook MasterFrame
    // ------------------------------------------------------------------
    @Override
    protected void onLoad() throws SQLException {
        isiCombo();
        tampil(dao.findAll());
    }

    @Override
    protected void onCari(String keyword) throws SQLException {
        tampil(dao.search(keyword));
    }

    @Override
    protected void onSimpan() throws SQLException {
        dao.insert(dariForm());
    }

    @Override
    protected void onUbah() throws SQLException {
        if (selectedId <= 0) {
            throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu.");
        }
        dao.update(dariForm());
    }

    @Override
    protected void onHapus() throws SQLException {
        if (selectedId <= 0) {
            throw new SQLException("Pilih data pada tabel terlebih dahulu.");
        }
        dao.delete(selectedId);
    }

    @Override
    protected void onSelect(int row) {
        Pendaftaran d = data.get(row);
        selectedId = d.getIdPendaftaran();
        pilih(cmbPeserta, d.getIdPeserta());
        pilih(cmbKelas, d.getIdKelas());
        txtTanggal.setText(d.getTanggalDaftar().toString());
        cmbStatus.setSelectedItem(d.getStatus());
    }

    @Override
    protected void onClear() {
        selectedId = -1;
        if (cmbPeserta.getItemCount() > 0) {
            cmbPeserta.setSelectedIndex(0);
        }
        if (cmbKelas.getItemCount() > 0) {
            cmbKelas.setSelectedIndex(0);
        }
        txtTanggal.setText(LocalDate.now().toString());
        cmbStatus.setSelectedIndex(0);
    }
}
