package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Kursus;

/** DAO Kursus - semua SQL tabel kursus berada di sini. */
public class KursusDAO {

    private Kursus mapRow(ResultSet rs) throws SQLException {
        String kode = rs.getString("kode_kursus");
        try {
            Kursus k = new Kursus(kode, rs.getString("nama_kursus"),
                    rs.getString("level"), rs.getDouble("biaya"));
            k.setIdKursus(rs.getInt("id_kursus"));
            return k;
        } catch (IllegalArgumentException ex) {
            throw new SQLException("Data kursus " + kode
                    + " tidak valid: " + ex.getMessage(), ex);
        }
    }

    public boolean insert(Kursus k) throws SQLException {
        String sql = "INSERT INTO kursus (kode_kursus, nama_kursus, level, biaya) "
                + "VALUES (?,?,?,?)";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getKode());
            ps.setString(2, k.getNama());
            ps.setString(3, k.getLevel());
            ps.setDouble(4, k.getBiaya());
            return ps.executeUpdate() == 1;
        }
    }

    public List<Kursus> findAll() throws SQLException {
        return query("SELECT id_kursus, kode_kursus, nama_kursus, level, biaya "
                + "FROM kursus ORDER BY kode_kursus", null);
    }

    public List<Kursus> search(String keyword) throws SQLException {
        return query("SELECT id_kursus, kode_kursus, nama_kursus, level, biaya FROM kursus "
                + "WHERE kode_kursus LIKE ? OR nama_kursus LIKE ? "
                + "ORDER BY kode_kursus", "%" + keyword.trim() + "%");
    }

    private List<Kursus> query(String sql, String pattern) throws SQLException {
        List<Kursus> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            if (pattern != null) {
                ps.setString(1, pattern);
                ps.setString(2, pattern);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    data.add(mapRow(rs));
                }
            }
        }
        return data;
    }

    public boolean update(Kursus k) throws SQLException {
        String sql = "UPDATE kursus SET nama_kursus=?, level=?, biaya=? "
                + "WHERE kode_kursus=?";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, k.getNama());
            ps.setString(2, k.getLevel());
            ps.setDouble(3, k.getBiaya());
            ps.setString(4, k.getKode());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(String kode) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM kursus WHERE kode_kursus=?")) {
            ps.setString(1, kode);
            return ps.executeUpdate() > 0;
        }
    }
}
