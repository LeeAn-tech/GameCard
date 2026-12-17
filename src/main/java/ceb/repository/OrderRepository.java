package ceb.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import ceb.model.Order;
import ceb.model.User;

@Repository
public class OrderRepository {

    @Autowired
    private JdbcTemplate jdbc;

    private static final String BASE_SELECT = """
        SELECT o.MaDonHang, o.OrderCode, o.MaNguoiDung, o.NgayDat, o.TongTien, o.GiamGia,
               o.VoucherCode, o.PaymentMethod, o.TrangThai,
               u.MaNguoiDung AS userId, u.TenDangNhap, u.MatKhau, u.Email, u.VaiTro
        FROM ORDERS o
        JOIN USERS u ON o.MaNguoiDung = u.MaNguoiDung
        """;

    public List<Order> findAll() {
        return jdbc.query(BASE_SELECT + " ORDER BY o.MaDonHang DESC", (rs, i) -> mapOrder(rs));
    }

    public List<Order> findRecent(int limit) {
        String sql = "SELECT TOP (?) o.MaDonHang, o.OrderCode, o.MaNguoiDung, o.NgayDat, o.TongTien, o.GiamGia, "
                + "o.VoucherCode, o.PaymentMethod, o.TrangThai, "
                + "u.MaNguoiDung AS userId, u.TenDangNhap, u.MatKhau, u.Email, u.VaiTro "
                + "FROM ORDERS o JOIN USERS u ON o.MaNguoiDung = u.MaNguoiDung ORDER BY o.MaDonHang DESC";
        return jdbc.query(sql, (rs, i) -> mapOrder(rs), limit);
    }

    public Order findById(Integer id) {
        try {
            return jdbc.queryForObject(BASE_SELECT + " WHERE o.MaDonHang = ?", (rs, i) -> mapOrder(rs), id);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    public List<Order> findByUserId(Integer userId) {
        return jdbc.query(BASE_SELECT + " WHERE o.MaNguoiDung = ? ORDER BY o.MaDonHang DESC", (rs, i) -> mapOrder(rs), userId);
    }

    public int save(Order order) {
        String sql = """
            INSERT INTO ORDERS (MaNguoiDung, NgayDat, TongTien, GiamGia, VoucherCode, PaymentMethod, TrangThai)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbc.update(conn -> {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, order.getUser().getId());
            ps.setTimestamp(2, Timestamp.valueOf(order.getNgayDat()));
            ps.setDouble(3, order.getTongTien());
            ps.setDouble(4, order.getGiamGia());
            ps.setString(5, order.getVoucherCode());
            ps.setString(6, order.getPaymentMethod());
            ps.setString(7, order.getTrangThai());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            int generatedId = keyHolder.getKey().intValue();
            order.setId(generatedId);
            String code = String.format("GC-%06d", generatedId);
            order.setOrderCode(code);
            jdbc.update("UPDATE ORDERS SET OrderCode = ? WHERE MaDonHang = ?", code, generatedId);
        }
        return rows;
    }

    public int updateStatus(Integer id, String status) {
        return jdbc.update("UPDATE ORDERS SET TrangThai = ? WHERE MaDonHang = ?", status, id);
    }

    public int delete(Integer id) {
        return jdbc.update("DELETE FROM ORDERS WHERE MaDonHang = ?", id);
    }

    public int countOrders() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM ORDERS", Integer.class);
        return count == null ? 0 : count;
    }

    public double totalRevenue() {
        Double sum = jdbc.queryForObject(
                "SELECT COALESCE(SUM(TongTien), 0) FROM ORDERS WHERE TrangThai IN ('PAID', 'DELIVERED', 'DA_THANH_TOAN', N'Hoàn tất')",
                Double.class);
        return sum == null ? 0.0 : sum;
    }

    private Order mapOrder(ResultSet rs) throws SQLException {
        User user = new User(
                rs.getInt("userId"),
                rs.getString("TenDangNhap"),
                rs.getString("MatKhau"),
                rs.getString("Email"),
                rs.getString("VaiTro")
        );

        Order order = new Order();
        order.setId(rs.getInt("MaDonHang"));
        order.setOrderCode(rs.getString("OrderCode"));
        order.setUser(user);
        Timestamp ts = rs.getTimestamp("NgayDat");
        if (ts != null) {
            order.setNgayDat(ts.toLocalDateTime());
        }
        order.setTongTien(rs.getDouble("TongTien"));
        order.setGiamGia(rs.getDouble("GiamGia"));
        order.setVoucherCode(rs.getString("VoucherCode"));
        order.setPaymentMethod(rs.getString("PaymentMethod"));
        order.setTrangThai(rs.getString("TrangThai"));
        return order;
    }
}
