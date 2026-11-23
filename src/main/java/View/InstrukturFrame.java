package view;

import dao.InstrukturDAO;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JTextField;
import model.Instruktur;

/** Master Instruktur - CRUD lengkap (Pertemuan 11). */
public class InstrukturFrame extends MasterFrame {

    private final InstrukturDAO dao = new InstrukturDAO();
    private List<Instruktur> data = new ArrayList<>();
    private int selectedId = -1;

    private final JTextField txtNama = new JTextField();
    private final JTextField txtNoHp = new JTextField();
    private final JTextField txtKeahlian = new JTextField();

    public InstrukturFrame() {
        super("Master Data Instruktur",
                new String[]{"ID", "Nama", "No. HP", "Keahlian"});
        addRow("Nama Instruktur", txtNama);
        addRow("Nomor HP", txtNoHp);
        addRow("Keahlian", txtKeahlian);
        finishLayout("Cari Nama / Keahlian");
    }

    private void tampil(List<Instruktur> list) {
        data = list;
        List<Object[]> rows = new ArrayList<>();
        for (Instruktur i : list) {
            rows.add(new Object[]{i.getId(), i.getNama(), i.getNoHp(), i.getKeahlian()});
        }
        setRows(rows);
    }

    private Instruktur dariForm() {
        // Constructor memvalidasi input dan melempar IllegalArgumentException.
        return new Instruktur(Math.max(selectedId, 0), txtNama.getText(),
                txtNoHp.getText(), txtKeahlian.getText());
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
        Instruktur i = data.get(row);
        selectedId = i.getId();
        txtNama.setText(i.getNama());
        txtNoHp.setText(i.getNoHp());
        txtKeahlian.setText(i.getKeahlian());
    }

    @Override
    protected void onClear() {
        selectedId = -1;
        txtNama.setText("");
        txtNoHp.setText("");
        txtKeahlian.setText("");
        txtNama.requestFocus();
    }
}
