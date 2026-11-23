package dao;

import config.Database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Pendaftaran;

/**
 * DAO Pendaftaran (Pertemuan 13). Relasi:
 * pendaftaran -> peserta, pendaftaran -> kelas -> kursus/instruktur.
 * Semua SQL berada di sini, bukan di JFrame.
 */
public class PendaftaranDAO {

    /** Query JOIN yang sama dengan laporan_pendaftaran (Panduan Tahap 2). */
    private static final String SELECT_JOIN
            = "SELECT p.id_pendaftaran, p.id_peserta, p.id_kelas, "
            + "p.tanggal_daftar, p.status, ps.nim, ps.nama AS nama_peserta, "
            + "kls.nama_kelas, krs.nama_kursus "
            + "FROM pendaftaran p "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas "
            + "INNER JOIN kursus krs ON kls.id_kursus = krs.id_kursus "
            + "INNER JOIN instruktur ins ON kls.id_instruktur = ins.id_instruktur ";

    private Pendaftaran mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_pendaftaran");
        try {
            Pendaftaran d = new Pendaftaran(id, rs.getInt("id_peserta"),
                    rs.getInt("id_kelas"),
                    rs.getDate("tanggal_daftar").toLocalDate(),
                    rs.getString("status"));
            d.setNim(rs.getString("nim"));
            d.setNamaPeserta(rs.getString("nama_peserta"));
            d.setNamaKelas(rs.getString("nama_kelas"));
            d.setNamaKursus(rs.getString("nama_kursus"));
            return d;
        } catch (IllegalArgumentException ex) {
            throw new SQLException("Data pendaftaran ID " + id
                    + " tidak valid: " + ex.getMessage(), ex);
        }
    }

    // CREATE
    public boolean insert(Pendaftaran d) throws SQLException {
        String sql = "INSERT INTO pendaftaran "
                + "(id_peserta, id_kelas, tanggal_daftar, status) VALUES (?,?,?,?)";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getIdPeserta());
            ps.setInt(2, d.getIdKelas());
            ps.setDate(3, Date.valueOf(d.getTanggalDaftar()));
            ps.setString(4, d.getStatus());
            return ps.executeUpdate() == 1;
        }
    }

    // READ
    public List<Pendaftaran> findAll() throws SQLException {
        return query(SELECT_JOIN + "ORDER BY p.id_pendaftaran DESC", null);
    }

    // SEARCH nim / nama peserta / kelas / kursus
    public List<Pendaftaran> search(String keyword) throws SQLException {
        return query(SELECT_JOIN
                + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? "
                + "OR kls.nama_kelas LIKE ? OR krs.nama_kursus LIKE ? "
                + "ORDER BY p.id_pendaftaran DESC", "%" + keyword.trim() + "%");
    }

    private List<Pendaftaran> query(String sql, String pattern) throws SQLException {
        List<Pendaftaran> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            if (pattern != null) {
                for (int i = 1; i <= 4; i++) {
                    ps.setString(i, pattern);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(mapRow(rs));
                }
            }
        }
        return data;
    }

    // UPDATE berdasarkan primary key
    public boolean update(Pendaftaran d) throws SQLException {
        String sql = "UPDATE pendaftaran SET id_peserta=?, id_kelas=?, "
                + "tanggal_daftar=?, status=? WHERE id_pendaftaran=?";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, d.getIdPeserta());
            ps.setInt(2, d.getIdKelas());
            ps.setDate(3, Date.valueOf(d.getTanggalDaftar()));
            ps.setString(4, d.getStatus());
            ps.setInt(5, d.getIdPendaftaran());
            return ps.executeUpdate() > 0;
        }
    }

    // DELETE berdasarkan primary key
    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM pendaftaran WHERE id_pendaftaran=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
