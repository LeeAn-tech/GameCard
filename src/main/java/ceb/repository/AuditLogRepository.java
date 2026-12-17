package ceb.repository;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ceb.model.AuditLog;

@Repository
public class AuditLogRepository {

    @Autowired
    private JdbcTemplate jdbc;

    public void log(String actor, String action, String detail) {
        jdbc.update(
                "INSERT INTO AUDIT_LOG (NguoiThucHien, HanhDong, ChiTiet) VALUES (?, ?, ?)",
                actor == null ? "system" : actor, action, detail);
    }

    public List<AuditLog> findRecent() {
        return jdbc.query("SELECT TOP 100 Id, NguoiThucHien, HanhDong, ChiTiet, NgayTao FROM AUDIT_LOG ORDER BY Id DESC",
                (rs, i) -> {
                    AuditLog log = new AuditLog();
                    log.setId(rs.getLong("Id"));
                    log.setNguoiThucHien(rs.getString("NguoiThucHien"));
                    log.setHanhDong(rs.getString("HanhDong"));
                    log.setChiTiet(rs.getString("ChiTiet"));
                    Timestamp ts = rs.getTimestamp("NgayTao");
                    if (ts != null) log.setNgayTao(ts.toLocalDateTime());
                    return log;
                });
    }
}
