package view;

import dao.PembayaranDAO;
import dao.PendaftaranDAO;
import java.awt.Color;
import java.awt.Dimension;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import model.Pembayaran;
import model.Pendaftaran;
import util.WindowManager;

/** Transaksi Pembayaran (Pertemuan 13): CRUD + JTable + akses laporan periode. */
public class PembayaranFrame extends MasterFrame {

    private final PembayaranDAO dao = new PembayaranDAO();
    private final PendaftaranDAO pendaftaranDao = new PendaftaranDAO();
    private List<Pembayaran> data = new ArrayList<>();
    private int selectedId = -1;

    private final JComboBox<Item> cmbPendaftaran = new JComboBox<>();
    private final JTextField txtTanggal = new JTextField();
    private final JTextField txtNominal = new JTextField();
    private final JComboBox<String> cmbMetode = new JComboBox<>(
            new String[]{"TUNAI", "TRANSFER", "QRIS"});
    private final JComboBox<String> cmbStatus = new JComboBox<>(
            new String[]{"LUNAS", "CICILAN", "PENDING"});
    private final JButton btnLaporan = tombol("Laporan Periode", new Color(22, 130, 90));

    public PembayaranFrame() {
        super("Transaksi Pembayaran",
                new String[]{"ID", "Tanggal", "NIM", "Peserta", "Kelas",
                    "Nominal", "Metode", "Status"});
        addRow("Pendaftaran", cmbPendaftaran);
        addRow("Tanggal Bayar (yyyy-MM-dd)", txtTanggal);
        addRow("Nominal (Rp)", txtNominal);
        addRow("Metode", cmbMetode);
        addRow("Status", cmbStatus);
        btnLaporan.setPreferredSize(new Dimension(150, 34));
        btnLaporan.addActionListener(e -> WindowManager.open(
                LaporanPembayaranFrame.class, LaporanPembayaranFrame::new));
        tombolTambahan.add(btnLaporan);
        finishLayout("Cari NIM / Peserta / Kelas");
    }

    private void isiCombo() throws SQLException {
        cmbPendaftaran.removeAllItems();
        for (Pendaftaran d : pendaftaranDao.findAll()) {
            cmbPendaftaran.addItem(new Item(d.getIdPendaftaran(),
                    "#" + d.getIdPendaftaran() + " - " + d.getNim() + " "
                    + d.getNamaPeserta() + " (" + d.getNamaKelas() + ")"));
        }
    }

    private void pilihPendaftaran(int id) {
        for (int i = 0; i < cmbPendaftaran.getItemCount(); i++) {
            if (cmbPendaftaran.getItemAt(i).key.equals(id)) {
                cmbPendaftaran.setSelectedIndex(i);
                return;
            }
        }
    }

    private void tampil(List<Pembayaran> list) {
        data = list;
        List<Object[]> rows = new ArrayList<>();
        for (Pembayaran b : list) {
            rows.add(new Object[]{b.getIdPembayaran(), b.getTanggalBayar(),
                b.getNim(), b.getNamaPeserta(), b.getNamaKelas(),
                String.format("%,.0f", b.getNominal()), b.getMetode(), b.getStatus()});
        }
        setRows(rows);
    }

    private Pembayaran dariForm() {
        Item pendaftaran = (Item) cmbPendaftaran.getSelectedItem();
        if (pendaftaran == null) {
            throw new IllegalArgumentException(
                    "Belum ada data pendaftaran. Isi Transaksi > Pendaftaran dulu.");
        }
        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(txtTanggal.getText().trim());
        } catch (DateTimeParseException ex) {
            throw new IllegalArgumentException(
                    "Format tanggal harus yyyy-MM-dd, contoh 2026-11-01.");
        }
        BigDecimal nominal;
        try {
            nominal = new BigDecimal(txtNominal.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Nominal harus berupa angka (contoh: 750000).");
        }
        return new Pembayaran(Math.max(selectedId, 0), (Integer) pendaftaran.key,
                tanggal, nominal, String.valueOf(cmbMetode.getSelectedItem()),
                String.valueOf(cmbStatus.getSelectedItem()));
    }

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
        Pembayaran b = data.get(row);
        selectedId = b.getIdPembayaran();
        pilihPendaftaran(b.getIdPendaftaran());
        txtTanggal.setText(b.getTanggalBayar().toString());
        txtNominal.setText(b.getNominal().toBigInteger().toString());
        cmbMetode.setSelectedItem(b.getMetode());
        cmbStatus.setSelectedItem(b.getStatus());
    }

    @Override
    protected void onClear() {
        selectedId = -1;
        if (cmbPendaftaran.getItemCount() > 0) {
            cmbPendaftaran.setSelectedIndex(0);
        }
        txtTanggal.setText(LocalDate.now().toString());
        txtNominal.setText("");
        cmbMetode.setSelectedIndex(0);
        cmbStatus.setSelectedIndex(0);
    }
}
