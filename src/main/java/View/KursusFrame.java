package view;

import dao.KursusDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import model.Kursus;

/** Master Kursus - CRUD lengkap (Pertemuan 11). */
public class KursusFrame extends MasterFrame {

    private final KursusDAO dao = new KursusDAO();
    private List<Kursus> data = new ArrayList<>();
    private boolean modeUbah = false;

    private final JTextField txtKode = new JTextField();
    private final JTextField txtNama = new JTextField();
    private final JComboBox<String> cmbLevel = new JComboBox<>(
            new String[]{"Pemula", "Menengah", "Lanjut"});
    private final JTextField txtBiaya = new JTextField();

    public KursusFrame() {
        super("Master Data Kursus",
                new String[]{"Kode", "Nama Kursus", "Level", "Biaya"});
        addRow("Kode Kursus", txtKode);
        addRow("Nama Kursus", txtNama);
        addRow("Level", cmbLevel);
        addRow("Biaya (Rp)", txtBiaya);
        finishLayout("Cari Kode / Nama");
    }

    private void tampil(List<Kursus> list) {
        data = list;
        List<Object[]> rows = new ArrayList<>();
        for (Kursus k : list) {
            rows.add(new Object[]{k.getKode(), k.getNama(), k.getLevel(),
                String.format("%,.0f", k.getBiaya())});
        }
        setRows(rows);
    }

    private Kursus dariForm() {
        double biaya;
        try {
            biaya = Double.parseDouble(txtBiaya.getText().trim());
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException(
                    "Biaya harus berupa angka (contoh: 750000).");
        }
        return new Kursus(txtKode.getText(), txtNama.getText(),
                String.valueOf(cmbLevel.getSelectedItem()), biaya);
    }

    @Override
    protected void onLoad() throws SQLException {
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
        dao.update(dariForm());
    }

    @Override
    protected void onHapus() throws SQLException {
        dao.delete(txtKode.getText().trim());
    }

    @Override
    protected void onSelect(int row) {
        Kursus k = data.get(row);
        txtKode.setText(k.getKode());
        txtKode.setEnabled(false); // kode = primary key, tidak boleh diubah
        txtNama.setText(k.getNama());
        cmbLevel.setSelectedItem(k.getLevel());
        txtBiaya.setText(String.valueOf((long) k.getBiaya()));
        modeUbah = true;
    }

    @Override
    protected void onClear() {
        modeUbah = false;
        txtKode.setEnabled(true);
        txtKode.setText("");
        txtNama.setText("");
        cmbLevel.setSelectedIndex(0);
        txtBiaya.setText("");
        txtKode.requestFocus();
    }
}
