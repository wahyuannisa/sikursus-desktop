package dao;

import config.Database;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import model.Pembayaran;

/** DAO Pembayaran (Pertemuan 13): pembayaran -> pendaftaran -> peserta/kelas. */
public class PembayaranDAO {

    private static final String SELECT_JOIN
            = "SELECT pb.id_pembayaran, pb.id_pendaftaran, pb.tanggal_bayar, "
            + "pb.nominal, pb.metode, pb.status, ps.nim, ps.nama AS nama_peserta, "
            + "kls.nama_kelas "
            + "FROM pembayaran pb "
            + "INNER JOIN pendaftaran p ON pb.id_pendaftaran = p.id_pendaftaran "
            + "INNER JOIN peserta ps ON p.id_peserta = ps.id_peserta "
            + "INNER JOIN kelas kls ON p.id_kelas = kls.id_kelas ";

    private Pembayaran mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id_pembayaran");
        try {
            Pembayaran b = new Pembayaran(id, rs.getInt("id_pendaftaran"),
                    rs.getDate("tanggal_bayar").toLocalDate(),
                    rs.getBigDecimal("nominal"), rs.getString("metode"),
                    rs.getString("status"));
            b.setNim(rs.getString("nim"));
            b.setNamaPeserta(rs.getString("nama_peserta"));
            b.setNamaKelas(rs.getString("nama_kelas"));
            return b;
        } catch (IllegalArgumentException ex) {
            throw new SQLException("Data pembayaran ID " + id
                    + " tidak valid: " + ex.getMessage(), ex);
        }
    }

    public boolean insert(Pembayaran b) throws SQLException {
        String sql = "INSERT INTO pembayaran "
                + "(id_pendaftaran, tanggal_bayar, nominal, metode, status) "
                + "VALUES (?,?,?,?,?)";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, b.getIdPendaftaran());
            ps.setDate(2, Date.valueOf(b.getTanggalBayar()));
            ps.setBigDecimal(3, b.getNominal());
            ps.setString(4, b.getMetode());
            ps.setString(5, b.getStatus());
            return ps.executeUpdate() == 1;
        }
    }

    public List<Pembayaran> findAll() throws SQLException {
        return query(SELECT_JOIN + "ORDER BY pb.tanggal_bayar DESC, pb.id_pembayaran DESC", null);
    }

    public List<Pembayaran> search(String keyword) throws SQLException {
        return query(SELECT_JOIN
                + "WHERE ps.nim LIKE ? OR ps.nama LIKE ? OR kls.nama_kelas LIKE ? "
                + "ORDER BY pb.tanggal_bayar DESC, pb.id_pembayaran DESC",
                "%" + keyword.trim() + "%");
    }

    private List<Pembayaran> query(String sql, String pattern) throws SQLException {
        List<Pembayaran> data = new ArrayList<>();
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            if (pattern != null) {
                for (int i = 1; i <= 3; i++) {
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

    public boolean update(Pembayaran b) throws SQLException {
        String sql = "UPDATE pembayaran SET id_pendaftaran=?, tanggal_bayar=?, "
                + "nominal=?, metode=?, status=? WHERE id_pembayaran=?";
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, b.getIdPendaftaran());
            ps.setDate(2, Date.valueOf(b.getTanggalBayar()));
            ps.setBigDecimal(3, b.getNominal());
            ps.setString(4, b.getMetode());
            ps.setString(5, b.getStatus());
            ps.setInt(6, b.getIdPembayaran());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection c = Database.getConnection();
                PreparedStatement ps = c.prepareStatement(
                        "DELETE FROM pembayaran WHERE id_pembayaran=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
