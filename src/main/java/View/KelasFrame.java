package view;

import dao.InstrukturDAO;
import dao.KelasDAO;
import dao.KursusDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import model.Instruktur;
import model.Kelas;
import model.Kursus;

/** Master Kelas - CRUD lengkap; memilih Kursus dan Instruktur dari ComboBox. */
public class KelasFrame extends MasterFrame {

    private final KelasDAO dao = new KelasDAO();
    private final KursusDAO kursusDao = new KursusDAO();
    private final InstrukturDAO instrukturDao = new InstrukturDAO();
    private List<Kelas> data = new ArrayList<>();
    private int selectedId = -1;

    private final JComboBox<Item> cmbKursus = new JComboBox<>();
    private final JComboBox<Item> cmbInstruktur = new JComboBox<>();
    private final JComboBox<String> cmbHari = new JComboBox<>(new String[]{
        "Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu"});
    private final JTextField txtNamaKelas = new JTextField();
    private final JTextField txtJam = new JTextField();

    public KelasFrame() {
        super("Master Data Kelas",
                new String[]{"ID", "Nama Kelas", "Kursus", "Instruktur", "Hari", "Jam"});
        addRow("Nama Kelas (mis. Java-A)", txtNamaKelas);
        addRow("Kursus", cmbKursus);
        addRow("Instruktur", cmbInstruktur);
        addRow("Hari", cmbHari);
        addRow("Jam (08:00 - 10:00)", txtJam);
        finishLayout("Cari Kursus / Instruktur");
    }

    private void isiCombo() throws SQLException {
        cmbKursus.removeAllItems();
        for (Kursus k : kursusDao.findAll()) {
            cmbKursus.addItem(new Item(k.getIdKursus(), k.getKode() + " - " + k.getNama()));
        }
        cmbInstruktur.removeAllItems();
        for (Instruktur i : instrukturDao.findAll()) {
            cmbInstruktur.addItem(new Item(i.getId(), i.getNama()));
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

    private void tampil(List<Kelas> list) {
        data = list;
        List<Object[]> rows = new ArrayList<>();
        for (Kelas k : list) {
            rows.add(new Object[]{k.getIdKelas(), k.getNamaKelas(), k.getNamaKursus(),
                k.getNamaInstruktur(), k.getHari(), k.getJam()});
        }
        setRows(rows);
    }

    private Kelas dariForm() {
        Item kursus = (Item) cmbKursus.getSelectedItem();
        Item instruktur = (Item) cmbInstruktur.getSelectedItem();
        if (kursus == null || instruktur == null) {
            throw new IllegalArgumentException(
                    "Isi data Kursus dan Instruktur terlebih dahulu.");
        }
        String jam = txtJam.getText().trim();
        if (!jam.matches("\\d{2}:\\d{2}\\s*-\\s*\\d{2}:\\d{2}")) {
            throw new IllegalArgumentException(
                    "Format jam harus 08:00 - 10:00.");
        }
        return new Kelas(Math.max(selectedId, 0), txtNamaKelas.getText(),
                (Integer) kursus.key, (Integer) instruktur.key,
                String.valueOf(cmbHari.getSelectedItem()), jam);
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
        if (selectedId < 0) {
            throw new IllegalArgumentException("Pilih data pada tabel terlebih dahulu.");
        }
        dao.update(dariForm());
    }

    @Override
    protected void onHapus() throws SQLException {
        dao.delete(selectedId);
    }

    @Override
    protected void onSelect(int row) {
        Kelas k = data.get(row);
        selectedId = k.getIdKelas();
        txtNamaKelas.setText(k.getNamaKelas());
        pilih(cmbKursus, k.getIdKursus());
        pilih(cmbInstruktur, k.getIdInstruktur());
        cmbHari.setSelectedItem(k.getHari());
        txtJam.setText(k.getJam());
    }

    @Override
    protected void onClear() {
        selectedId = -1;
        txtNamaKelas.setText("");
        if (cmbKursus.getItemCount() > 0) {
            cmbKursus.setSelectedIndex(0);
        }
        if (cmbInstruktur.getItemCount() > 0) {
            cmbInstruktur.setSelectedIndex(0);
        }
        cmbHari.setSelectedIndex(0);
        txtJam.setText("");
    }
}
