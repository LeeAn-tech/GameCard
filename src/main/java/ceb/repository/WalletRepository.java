package ceb.repository;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ceb.model.WalletTransaction;

@Repository
public class WalletRepository {

    @Autowired
    private JdbcTemplate jdbc;

    public void recordTransaction(Integer userId, String type, BigDecimal amount, BigDecimal balanceAfter, String desc) {
        jdbc.update(
                "INSERT INTO WALLET_TRANSACTION (MaNguoiDung, LoaiGiaoDich, SoTien, SoDuSau, MoTa) VALUES (?, ?, ?, ?, ?)",
                userId, type, amount, balanceAfter, desc);
    }

    public List<WalletTransaction> findByUserId(Integer userId) {
        String sql = """
            SELECT MaGiaoDich, MaNguoiDung, LoaiGiaoDich, SoTien, SoDuSau, MoTa, NgayTao
            FROM WALLET_TRANSACTION
            WHERE MaNguoiDung = ?
            ORDER BY MaGiaoDich DESC
            """;
        return jdbc.query(sql, (rs, i) -> {
            WalletTransaction tx = new WalletTransaction();
            tx.setMaGiaoDich(rs.getInt("MaGiaoDich"));
            tx.setMaNguoiDung(rs.getInt("MaNguoiDung"));
            tx.setLoaiGiaoDich(rs.getString("LoaiGiaoDich"));
            tx.setSoTien(rs.getBigDecimal("SoTien"));
            tx.setSoDuSau(rs.getBigDecimal("SoDuSau"));
            tx.setMoTa(rs.getString("MoTa"));
            Timestamp ts = rs.getTimestamp("NgayTao");
            if (ts != null) tx.setNgayTao(ts.toLocalDateTime());
            return tx;
        }, userId);
    }
}
