package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Instruktur;

/** DAO Instruktur - semua SQL tabel instruktur berada di sini. */
public class InstrukturDAO {

    private Instruktur mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_instruktur");
        try {
            return new Instruktur(id, rs.getString("nama"),
                    rs.getString("no_hp"), rs.getString("keahlian"));
        } catch (IllegalArgumentException ex) {
            throw new SQLException("Data instruktur ID " + id
                    + " tidak valid: " + ex.getMessage(), ex);
        }
    }

    public boolean insert(Instruktur i) throws SQLException {
        String sql = "INSERT INTO instruktur (nama, no_hp, keahlian) VALUES (?,?,?)";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, i.getNama());
            ps.setString(2, i.getNoHp());
            ps.setString(3, i.getKeahlian());
            return ps.executeUpdate() == 1;
        }
    }

    public List<Instruktur> findAll() throws SQLException {
        return query("SELECT id_instruktur, nama, no_hp, keahlian "
                + "FROM instruktur ORDER BY nama", null);
    }

    public List<Instruktur> search(String keyword) throws SQLException {
        return query("SELECT id_instruktur, nama, no_hp, keahlian FROM instruktur "
                + "WHERE nama LIKE ? OR keahlian LIKE ? ORDER BY nama",
                "%" + keyword.trim() + "%");
    }

    private List<Instruktur> query(String sql, String pattern) throws SQLException {
        List<Instruktur> data = new ArrayList<>();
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

    public boolean update(Instruktur i) throws SQLException {
        String sql = "UPDATE instruktur SET nama=?, no_hp=?, keahlian=? "
                + "WHERE id_instruktur=?";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, i.getNama());
            ps.setString(2, i.getNoHp());
            ps.setString(3, i.getKeahlian());
            ps.setInt(4, i.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM instruktur WHERE id_instruktur=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
