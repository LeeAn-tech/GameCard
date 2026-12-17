package ceb.repository;

import java.math.BigDecimal;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import ceb.model.CardBatch;
import ceb.model.CardCode;
import ceb.model.DeliveredCard;
import ceb.security.CardCryptoService;

@Repository
public class CardVaultRepository {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private CardCryptoService crypto;

    public int countAvailableByProduct(Integer productId) {
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM CARD_CODE WHERE MaThe = ? AND TrangThai = 'AVAILABLE'",
                Integer.class, productId);
        return cnt == null ? 0 : cnt;
    }

    public int countTotalAvailable() {
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM CARD_CODE WHERE TrangThai = 'AVAILABLE'", Integer.class);
        return cnt == null ? 0 : cnt;
    }

    public int countTotalSold() {
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM CARD_CODE WHERE TrangThai = 'SOLD'", Integer.class);
        return cnt == null ? 0 : cnt;
    }

    public boolean existsSerialOrPinHash(String serial, String pinHash) {
        Integer cnt = jdbc.queryForObject(
                "SELECT COUNT(*) FROM CARD_CODE WHERE SerialNumber = ? OR PinHash = ?",
                Integer.class, serial, pinHash);
        return cnt != null && cnt > 0;
    }

    public Integer createBatch(Integer maThe, String supplier, int qty, BigDecimal importPrice, String importedBy, String note) {
        String sql = "INSERT INTO CARD_BATCH (MaThe, NhaCungCap, SoLuong, GiaNhap, NguoiNhap, GhiChu) VALUES (?, ?, ?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbc.update(conn -> {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, maThe);
            ps.setString(2, supplier);
            ps.setInt(3, qty);
            ps.setBigDecimal(4, importPrice);
            ps.setString(5, importedBy);
            ps.setString(6, note);
            return ps;
        }, keyHolder);
        return keyHolder.getKey() != null ? keyHolder.getKey().intValue() : null;
    }

    public void insertCardCode(Integer maThe, Integer maLo, String serial, String encryptedPin, String pinHash, LocalDateTime expiry) {
        jdbc.update(
                "INSERT INTO CARD_CODE (MaThe, MaLo, SerialNumber, PinEncrypted, PinHash, TrangThai, HanSuDung) VALUES (?, ?, ?, ?, ?, 'AVAILABLE', ?)",
                maThe, maLo, serial, encryptedPin, pinHash,
                expiry != null ? Timestamp.valueOf(expiry) : null);
    }

    /**
     * Atomically locks and reserves N available cards using SQL Server UPDLOCK + ROWLOCK + READPAST.
     */
    public List<CardCode> lockAndReserveCards(Integer productId, int quantity, Integer orderId) {
        String selectSql = """
            SELECT TOP (?) MaCode, MaThe, MaLo, SerialNumber, PinEncrypted, PinHash, TrangThai, HanSuDung
            FROM CARD_CODE WITH (UPDLOCK, ROWLOCK, READPAST)
            WHERE MaThe = ? AND TrangThai = 'AVAILABLE'
            ORDER BY MaCode ASC
            """;
        List<CardCode> cards = jdbc.query(selectSql, this::mapCardCode, quantity, productId);
        if (cards.size() < quantity) {
            return List.of();
        }
        LocalDateTime reservedUntil = LocalDateTime.now().plusMinutes(10);
        for (CardCode c : cards) {
            jdbc.update(
                    "UPDATE CARD_CODE SET TrangThai = 'RESERVED', ReservedOrderId = ?, ReservedUntil = ? WHERE MaCode = ?",
                    orderId, Timestamp.valueOf(reservedUntil), c.getMaCode());
            c.setTrangThai("RESERVED");
        }
        return cards;
    }

    public void markCardsSoldAndLink(Integer orderDetailId, List<CardCode> cards) {
        for (CardCode c : cards) {
            jdbc.update(
                    "UPDATE CARD_CODE SET TrangThai = 'SOLD', ReservedOrderId = NULL, ReservedUntil = NULL WHERE MaCode = ?",
                    c.getMaCode());
            jdbc.update(
                    "INSERT INTO ORDER_DELIVERED_CARD (MaChiTiet, MaCode) VALUES (?, ?)",
                    orderDetailId, c.getMaCode());
        }
    }

    public void releaseReservedByOrder(Integer orderId) {
        jdbc.update(
                "UPDATE CARD_CODE SET TrangThai = 'AVAILABLE', ReservedOrderId = NULL, ReservedUntil = NULL WHERE ReservedOrderId = ? AND TrangThai = 'RESERVED'",
                orderId);
    }

    public int releaseExpiredReservations() {
        return jdbc.update(
                "UPDATE CARD_CODE SET TrangThai = 'AVAILABLE', ReservedOrderId = NULL, ReservedUntil = NULL WHERE TrangThai = 'RESERVED' AND ReservedUntil < GETDATE()");
    }

    public List<DeliveredCard> findDeliveredCardsByOrderDetailId(Integer maChiTiet) {
        String sql = """
            SELECT odc.Id, odc.MaChiTiet, odc.MaCode, odc.NgayGiao,
                   cc.SerialNumber, cc.PinEncrypted, cc.TrangThai AS CardStatus, cc.HanSuDung,
                   p.TenThe
            FROM ORDER_DELIVERED_CARD odc
            JOIN CARD_CODE cc ON odc.MaCode = cc.MaCode
            JOIN PRODUCT p ON cc.MaThe = p.MaThe
            WHERE odc.MaChiTiet = ?
            ORDER BY odc.Id ASC
            """;
        return jdbc.query(sql, (rs, i) -> {
            DeliveredCard dc = new DeliveredCard();
            dc.setId(rs.getInt("Id"));
            dc.setMaChiTiet(rs.getInt("MaChiTiet"));
            dc.setMaCode(rs.getLong("MaCode"));
            dc.setProductName(rs.getString("TenThe"));
            dc.setSerialNumber(rs.getString("SerialNumber"));
            String plain = crypto.decrypt(rs.getString("PinEncrypted"));
            dc.setPinPlain(plain);
            dc.setPinMasked(crypto.maskPin(plain));
            dc.setCardStatus(rs.getString("CardStatus"));
            Timestamp exp = rs.getTimestamp("HanSuDung");
            if (exp != null) dc.setHanSuDung(exp.toLocalDateTime());
            Timestamp deliv = rs.getTimestamp("NgayGiao");
            if (deliv != null) dc.setNgayGiao(deliv.toLocalDateTime());
            return dc;
        }, maChiTiet);
    }

    public List<CardBatch> findAllBatches() {
        String sql = """
            SELECT b.MaLo, b.MaThe, p.TenThe, b.NhaCungCap, b.SoLuong, b.GiaNhap, b.NguoiNhap, b.NgayNhap, b.GhiChu
            FROM CARD_BATCH b
            JOIN PRODUCT p ON b.MaThe = p.MaThe
            ORDER BY b.MaLo DESC
            """;
        return jdbc.query(sql, (rs, i) -> {
            CardBatch b = new CardBatch();
            b.setMaLo(rs.getInt("MaLo"));
            b.setMaThe(rs.getInt("MaThe"));
            b.setTenThe(rs.getString("TenThe"));
            b.setNhaCungCap(rs.getString("NhaCungCap"));
            b.setSoLuong(rs.getInt("SoLuong"));
            b.setGiaNhap(rs.getBigDecimal("GiaNhap"));
            b.setNguoiNhap(rs.getString("NguoiNhap"));
            Timestamp ts = rs.getTimestamp("NgayNhap");
            if (ts != null) b.setNgayNhap(ts.toLocalDateTime());
            b.setGhiChu(rs.getString("GhiChu"));
            return b;
        });
    }

    public List<CardCode> findRecentCodes(String keyword, String status) {
        String sql = """
            SELECT TOP 100 cc.MaCode, cc.MaThe, p.TenThe, cc.MaLo, cc.SerialNumber, cc.PinEncrypted, cc.PinHash, cc.TrangThai, cc.HanSuDung
            FROM CARD_CODE cc
            JOIN PRODUCT p ON cc.MaThe = p.MaThe
            WHERE (? = '' OR cc.SerialNumber LIKE ? OR p.TenThe LIKE ?)
              AND (? = '' OR cc.TrangThai = ?)
            ORDER BY cc.MaCode DESC
            """;
        String kw = keyword == null ? "" : keyword.trim();
        String like = "%" + kw + "%";
        String st = status == null ? "" : status.trim();
        return jdbc.query(sql, (rs, i) -> {
            CardCode c = mapCardCode(rs, i);
            c.setTenThe(rs.getString("TenThe"));
            return c;
        }, kw, like, like, st, st);
    }

    public void updateCardStatus(Long maCode, String status) {
        jdbc.update("UPDATE CARD_CODE SET TrangThai = ? WHERE MaCode = ?", status, maCode);
    }

    public List<Map<String, Object>> stockSummaryByProduct() {
        String sql = """
            SELECT p.MaThe, p.TenThe, p.MenhGia, p.NguongCanhBao,
                   SUM(CASE WHEN cc.TrangThai = 'AVAILABLE' THEN 1 ELSE 0 END) AS AvailableCount,
                   SUM(CASE WHEN cc.TrangThai = 'RESERVED' THEN 1 ELSE 0 END) AS ReservedCount,
                   SUM(CASE WHEN cc.TrangThai = 'SOLD' THEN 1 ELSE 0 END) AS SoldCount,
                   SUM(CASE WHEN cc.TrangThai = 'DEFECTIVE' THEN 1 ELSE 0 END) AS DefectiveCount
            FROM PRODUCT p
            LEFT JOIN CARD_CODE cc ON p.MaThe = cc.MaThe
            GROUP BY p.MaThe, p.TenThe, p.MenhGia, p.NguongCanhBao
            ORDER BY AvailableCount ASC, p.MaThe ASC
            """;
        return jdbc.queryForList(sql);
    }

    private CardCode mapCardCode(ResultSet rs, int rowNum) throws SQLException {
        CardCode c = new CardCode();
        c.setMaCode(rs.getLong("MaCode"));
        c.setMaThe(rs.getInt("MaThe"));
        c.setMaLo(rs.getInt("MaLo"));
        c.setSerialNumber(rs.getString("SerialNumber"));
        c.setPinEncrypted(rs.getString("PinEncrypted"));
        c.setPinHash(rs.getString("PinHash"));
        c.setTrangThai(rs.getString("TrangThai"));
        Timestamp exp = rs.getTimestamp("HanSuDung");
        if (exp != null) c.setHanSuDung(exp.toLocalDateTime());
        return c;
    }
}
