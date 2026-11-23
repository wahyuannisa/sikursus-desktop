package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kelas;

/** DAO Kelas - SQL tabel kelas (JOIN ke kursus dan instruktur lewat id). */
public class KelasDAO {

    private static final String SELECT_JOIN
            = "SELECT k.id_kelas, k.nama_kelas, k.id_kursus, k.id_instruktur, "
            + "k.hari, k.jam, c.nama_kursus, i.nama AS nama_instruktur "
            + "FROM kelas k "
            + "JOIN kursus c ON c.id_kursus = k.id_kursus "
            + "JOIN instruktur i ON i.id_instruktur = k.id_instruktur ";

    private Kelas mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_kelas");
        try {
            Kelas k = new Kelas(id, rs.getString("nama_kelas"),
                    rs.getInt("id_kursus"), rs.getInt("id_instruktur"),
                    rs.getString("hari"), rs.getString("jam"));
            k.setNamaKursus(rs.getString("nama_kursus"));
            k.setNamaInstruktur(rs.getString("nama_instruktur"));
            return k;
        } catch (IllegalArgumentException ex) {
            throw new SQLException("Data kelas ID " + id
                    + " tidak valid: " + ex.getMessage(), ex);
        }
    }

    public boolean insert(Kelas k) throws SQLException {
        String sql = "INSERT INTO kelas (nama_kelas, id_kursus, id_instruktur, hari, jam) "
                + "VALUES (?,?,?,?,?)";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKelas());
            ps.setInt(2, k.getIdKursus());
            ps.setInt(3, k.getIdInstruktur());
            ps.setString(4, k.getHari());
            ps.setString(5, k.getJam());
            return ps.executeUpdate() == 1;
        }
    }

    public List<Kelas> findAll() throws SQLException {
        return query(SELECT_JOIN + "ORDER BY k.id_kelas DESC", null);
    }

    public List<Kelas> search(String keyword) throws SQLException {
        return query(SELECT_JOIN
                + "WHERE k.nama_kelas LIKE ? OR c.nama_kursus LIKE ? OR i.nama LIKE ? "
                + "ORDER BY k.id_kelas DESC", "%" + keyword.trim() + "%");
    }

    private List<Kelas> query(String sql, String pattern) throws SQLException {
        List<Kelas> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            if (pattern != null) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(mapRow(rs));
                }
            }
        }
        return data;
    }

    public boolean update(Kelas k) throws SQLException {
        String sql = "UPDATE kelas SET nama_kelas=?, id_kursus=?, id_instruktur=?, "
                + "hari=?, jam=? WHERE id_kelas=?";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNamaKelas());
            ps.setInt(2, k.getIdKursus());
            ps.setInt(3, k.getIdInstruktur());
            ps.setString(4, k.getHari());
            ps.setString(5, k.getJam());
            ps.setInt(6, k.getIdKelas());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM kelas WHERE id_kelas=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
