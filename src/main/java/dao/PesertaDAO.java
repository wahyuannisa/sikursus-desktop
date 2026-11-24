package dao;

import config.Database;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Peserta;

/** DAO Peserta - semua SQL tabel peserta berada di sini (Pertemuan 9-10). */
public class PesertaDAO {

    private static final String KOLOM
            = "id_peserta, nim, nama, jenis_kelamin, prodi, no_hp, email";

    private Peserta mapRow(ResultSet rs) throws SQLException {
        Peserta p = new Peserta(
                rs.getInt("id_peserta"),
                rs.getString("nama"),
                rs.getString("no_hp"),
                rs.getString("nim"),
                rs.getString("prodi"));
        p.setJenisKelamin(rs.getString("jenis_kelamin"));
        p.setEmail(rs.getString("email"));
        return p;
    }

    public boolean insert(Peserta p) throws SQLException {
        String sql = "INSERT INTO peserta "
                + "(nim, nama, jenis_kelamin, prodi, no_hp, email) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNim());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getJenisKelamin());
            ps.setString(4, p.getProdi());
            ps.setString(5, p.getNoHp());
            ps.setString(6, p.getEmail());
            return ps.executeUpdate() == 1;
        }
    }

    public List<Peserta> findAll() throws SQLException {
        return query("SELECT " + KOLOM + " FROM peserta ORDER BY id_peserta", null);
    }

    /** Cari berdasarkan NIM, nama, atau prodi (LIKE berparameter). */
    public List<Peserta> search(String keyword) throws SQLException {
        return query("SELECT " + KOLOM + " FROM peserta "
                + "WHERE nim LIKE ? OR nama LIKE ? OR prodi LIKE ? "
                + "ORDER BY id_peserta", "%" + keyword.trim() + "%");
    }

    private List<Peserta> query(String sql, String pattern) throws SQLException {
        List<Peserta> data = new ArrayList<>();
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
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

    public boolean update(Peserta p) throws SQLException {
        String sql = "UPDATE peserta SET nim=?, nama=?, jenis_kelamin=?, "
                + "prodi=?, no_hp=?, email=? WHERE id_peserta=?";
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getNim());
            ps.setString(2, p.getNama());
            ps.setString(3, p.getJenisKelamin());
            ps.setString(4, p.getProdi());
            ps.setString(5, p.getNoHp());
            ps.setString(6, p.getEmail());
            ps.setInt(7, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idPeserta) throws SQLException {
        try (Connection conn = Database.getConnection();
                PreparedStatement ps = conn.prepareStatement(
                        "DELETE FROM peserta WHERE id_peserta=?")) {
            ps.setInt(1, idPeserta);
            return ps.executeUpdate() > 0;
        }
    }
}

