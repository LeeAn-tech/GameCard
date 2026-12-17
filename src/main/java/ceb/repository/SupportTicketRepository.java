package ceb.repository;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ceb.model.SupportTicket;

@Repository
public class SupportTicketRepository {

    @Autowired
    private JdbcTemplate jdbc;

    private static final String BASE_SELECT = """
        SELECT t.MaTicket, t.MaNguoiDung, u.TenDangNhap, t.MaDonHang, t.MaCode,
               cc.SerialNumber, t.TieuDe, t.NoiDung, t.TrangThai, t.PhanHoiAdmin, t.NgayTao
        FROM SUPPORT_TICKET t
        JOIN USERS u ON t.MaNguoiDung = u.MaNguoiDung
        LEFT JOIN CARD_CODE cc ON t.MaCode = cc.MaCode
        """;

    public List<SupportTicket> findAll() {
        return jdbc.query(BASE_SELECT + " ORDER BY t.MaTicket DESC", (rs, i) -> mapTicket(rs));
    }

    public List<SupportTicket> findByUserId(Integer userId) {
        return jdbc.query(BASE_SELECT + " WHERE t.MaNguoiDung = ? ORDER BY t.MaTicket DESC", (rs, i) -> mapTicket(rs), userId);
    }

    public SupportTicket findById(Integer id) {
        try {
            return jdbc.queryForObject(BASE_SELECT + " WHERE t.MaTicket = ?", (rs, i) -> mapTicket(rs), id);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    public int countOpenTickets() {
        Integer cnt = jdbc.queryForObject("SELECT COUNT(*) FROM SUPPORT_TICKET WHERE TrangThai = 'OPEN'", Integer.class);
        return cnt == null ? 0 : cnt;
    }

    public int save(SupportTicket t) {
        return jdbc.update(
                "INSERT INTO SUPPORT_TICKET (MaNguoiDung, MaDonHang, MaCode, TieuDe, NoiDung, TrangThai) VALUES (?, ?, ?, ?, ?, 'OPEN')",
                t.getMaNguoiDung(), t.getMaDonHang(), t.getMaCode(), t.getTieuDe(), t.getNoiDung());
    }

    public int resolve(Integer id, String status, String adminNote) {
        return jdbc.update(
                "UPDATE SUPPORT_TICKET SET TrangThai = ?, PhanHoiAdmin = ? WHERE MaTicket = ?",
                status, adminNote, id);
    }

    private SupportTicket mapTicket(java.sql.ResultSet rs) throws java.sql.SQLException {
        SupportTicket t = new SupportTicket();
        t.setMaTicket(rs.getInt("MaTicket"));
        t.setMaNguoiDung(rs.getInt("MaNguoiDung"));
        t.setUsername(rs.getString("TenDangNhap"));
        int orderId = rs.getInt("MaDonHang");
        if (!rs.wasNull()) t.setMaDonHang(orderId);
        long codeId = rs.getLong("MaCode");
        if (!rs.wasNull()) t.setMaCode(codeId);
        t.setSerialNumber(rs.getString("SerialNumber"));
        t.setTieuDe(rs.getString("TieuDe"));
        t.setNoiDung(rs.getString("NoiDung"));
        t.setTrangThai(rs.getString("TrangThai"));
        t.setPhanHoiAdmin(rs.getString("PhanHoiAdmin"));
        Timestamp ts = rs.getTimestamp("NgayTao");
        if (ts != null) t.setNgayTao(ts.toLocalDateTime());
        return t;
    }
}
