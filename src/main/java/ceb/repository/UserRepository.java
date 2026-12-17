package ceb.repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ceb.model.User;

@Repository
public class UserRepository {

    @Autowired
    private JdbcTemplate jdbc;

    public List<User> findAll() {
        String sql = "SELECT MaNguoiDung, TenDangNhap, MatKhau, Email, VaiTro, SoDuVi, TrangThai, NgayTao FROM USERS ORDER BY MaNguoiDung DESC";
        return jdbc.query(sql, this::mapRowToUser);
    }

    public User findById(Integer id) {
        try {
            String sql = "SELECT MaNguoiDung, TenDangNhap, MatKhau, Email, VaiTro, SoDuVi, TrangThai, NgayTao FROM USERS WHERE MaNguoiDung = ?";
            return jdbc.queryForObject(sql, this::mapRowToUser, id);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    public User findByUsername(String username) {
        try {
            String sql = "SELECT MaNguoiDung, TenDangNhap, MatKhau, Email, VaiTro, SoDuVi, TrangThai, NgayTao FROM USERS WHERE TenDangNhap = ?";
            return jdbc.queryForObject(sql, this::mapRowToUser, username);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    public User findByEmail(String email) {
        try {
            String sql = "SELECT MaNguoiDung, TenDangNhap, MatKhau, Email, VaiTro, SoDuVi, TrangThai, NgayTao FROM USERS WHERE LOWER(Email) = LOWER(?)";
            return jdbc.queryForObject(sql, this::mapRowToUser, email);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    public int save(User user) {
        String sql = "INSERT INTO USERS (TenDangNhap, MatKhau, Email, VaiTro, SoDuVi, TrangThai) VALUES (?, ?, ?, ?, ?, ?)";
        return jdbc.update(sql,
                user.getUsername(),
                user.getPassword(),
                user.getEmail(),
                user.getRole() == null ? "USER" : user.getRole(),
                user.getWalletBalance(),
                user.getStatus());
    }

    public int update(User user) {
        String sql = "UPDATE USERS SET TenDangNhap = ?, MatKhau = ?, Email = ?, VaiTro = ?, TrangThai = ? WHERE MaNguoiDung = ?";
        return jdbc.update(sql,
                user.getUsername(),
                user.getPassword(),
                user.getEmail(),
                user.getRole(),
                user.getStatus(),
                user.getId());
    }

    public int updatePassword(Integer userId, String encodedPassword) {
        return jdbc.update("UPDATE USERS SET MatKhau = ? WHERE MaNguoiDung = ?", encodedPassword, userId);
    }

    public int updateStatus(Integer userId, String status) {
        return jdbc.update("UPDATE USERS SET TrangThai = ? WHERE MaNguoiDung = ?", status, userId);
    }

    public int updateRole(Integer userId, String role) {
        return jdbc.update("UPDATE USERS SET VaiTro = ? WHERE MaNguoiDung = ?", role, userId);
    }

    public int creditWallet(Integer userId, BigDecimal amount) {
        return jdbc.update("UPDATE USERS SET SoDuVi = SoDuVi + ? WHERE MaNguoiDung = ?", amount, userId);
    }

    public int debitWalletIfEnough(Integer userId, BigDecimal amount) {
        return jdbc.update(
                "UPDATE USERS SET SoDuVi = SoDuVi - ? WHERE MaNguoiDung = ? AND SoDuVi >= ?",
                amount, userId, amount);
    }

    public int delete(Integer id) {
        return jdbc.update("DELETE FROM USERS WHERE MaNguoiDung = ?", id);
    }

    public int countUsers() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM USERS", Integer.class);
        return count == null ? 0 : count;
    }

    private User mapRowToUser(ResultSet rs, int rowNum) throws SQLException {
        User u = new User(
                rs.getInt("MaNguoiDung"),
                rs.getString("TenDangNhap"),
                rs.getString("MatKhau"),
                rs.getString("Email"),
                rs.getString("VaiTro")
        );
        u.setWalletBalance(rs.getBigDecimal("SoDuVi"));
        u.setStatus(rs.getString("TrangThai"));
        Timestamp ts = rs.getTimestamp("NgayTao");
        if (ts != null) {
            u.setCreatedAt(ts.toLocalDateTime());
        }
        return u;
    }
}
