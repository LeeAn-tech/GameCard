package ceb.repository;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ceb.model.Voucher;

@Repository
public class VoucherRepository {

    @Autowired
    private JdbcTemplate jdbc;

    public List<Voucher> findAll() {
        return jdbc.query("SELECT * FROM VOUCHER ORDER BY MaVoucher DESC", (rs, i) -> mapVoucher(rs));
    }

    public List<Voucher> findActiveVouchers() {
        return jdbc.query(
                "SELECT * FROM VOUCHER WHERE TrangThai = 1 AND SoLuotConLai > 0 AND (HanSuDung IS NULL OR HanSuDung > GETDATE()) ORDER BY MaVoucher DESC",
                (rs, i) -> mapVoucher(rs));
    }

    public Voucher findByCode(String code) {
        if (code == null || code.isBlank()) return null;
        try {
            return jdbc.queryForObject(
                    "SELECT * FROM VOUCHER WHERE UPPER(Code) = UPPER(?)",
                    (rs, i) -> mapVoucher(rs), code.trim());
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    public int decrementUsage(Integer voucherId) {
        return jdbc.update(
                "UPDATE VOUCHER SET SoLuotConLai = SoLuotConLai - 1 WHERE MaVoucher = ? AND SoLuotConLai > 0",
                voucherId);
    }

    public int save(Voucher v) {
        return jdbc.update(
                "INSERT INTO VOUCHER (Code, LoaiGiam, GiaTriGiam, DonToiThieu, SoLuotConLai, HanSuDung, TrangThai) VALUES (?, ?, ?, ?, ?, ?, ?)",
                v.getCode().trim().toUpperCase(),
                v.getLoaiGiam(),
                v.getGiaTriGiam(),
                v.getDonToiThieu(),
                v.getSoLuotConLai(),
                v.getHanSuDung() != null ? Timestamp.valueOf(v.getHanSuDung()) : null,
                v.getTrangThai());
    }

    public int toggleActive(Integer id) {
        return jdbc.update("UPDATE VOUCHER SET TrangThai = CASE WHEN TrangThai = 1 THEN 0 ELSE 1 END WHERE MaVoucher = ?", id);
    }

    public int delete(Integer id) {
        return jdbc.update("DELETE FROM VOUCHER WHERE MaVoucher = ?", id);
    }

    private Voucher mapVoucher(java.sql.ResultSet rs) throws java.sql.SQLException {
        Voucher v = new Voucher();
        v.setMaVoucher(rs.getInt("MaVoucher"));
        v.setCode(rs.getString("Code"));
        v.setLoaiGiam(rs.getString("LoaiGiam"));
        v.setGiaTriGiam(rs.getBigDecimal("GiaTriGiam"));
        v.setDonToiThieu(rs.getBigDecimal("DonToiThieu"));
        v.setSoLuotConLai(rs.getInt("SoLuotConLai"));
        Timestamp ts = rs.getTimestamp("HanSuDung");
        if (ts != null) v.setHanSuDung(ts.toLocalDateTime());
        v.setTrangThai(rs.getBoolean("TrangThai"));
        return v;
    }
}
