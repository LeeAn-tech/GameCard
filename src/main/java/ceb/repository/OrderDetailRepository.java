package ceb.repository;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import ceb.model.Category;
import ceb.model.Order;
import ceb.model.OrderDetail;
import ceb.model.Product;
import ceb.model.User;

@Repository
public class OrderDetailRepository {

    @Autowired
    private JdbcTemplate jdbc;

    private static final String BASE_SELECT = """
        SELECT ct.MaChiTiet, ct.MaDonHang, ct.MaThe, ct.SoLuong, ct.DonGia,
               o.NgayDat, o.TongTien, o.TrangThai,
               u.MaNguoiDung AS userId, u.TenDangNhap, u.Email, u.VaiTro,
               p.TenThe, p.MenhGia, p.GiaBan, p.HinhAnh, p.MaLoaiThe,
               c.TenLoaiThe
        FROM ORDERDETAIL ct
        JOIN ORDERS o ON ct.MaDonHang = o.MaDonHang
        JOIN USERS u ON o.MaNguoiDung = u.MaNguoiDung
        JOIN PRODUCT p ON ct.MaThe = p.MaThe
        LEFT JOIN CATEGORY c ON p.MaLoaiThe = c.MaLoaiThe
        """;

    public List<OrderDetail> findAll() {
        return jdbc.query(BASE_SELECT + " ORDER BY ct.MaChiTiet DESC", (rs, i) -> mapOrderDetail(rs));
    }

    public List<OrderDetail> findByOrderId(Integer orderId) {
        return jdbc.query(BASE_SELECT + " WHERE ct.MaDonHang = ?", (rs, i) -> mapOrderDetail(rs), orderId);
    }

    public int save(OrderDetail detail) {
        String sql = "INSERT INTO ORDERDETAIL (MaDonHang, MaThe, SoLuong, DonGia) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();
        int rows = jdbc.update(conn -> {
            PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, detail.getOrder().getId());
            ps.setInt(2, detail.getProduct().getId());
            ps.setInt(3, detail.getSoLuong());
            ps.setDouble(4, detail.getDonGia());
            return ps;
        }, keyHolder);

        if (keyHolder.getKey() != null) {
            detail.setId(keyHolder.getKey().intValue());
        }
        return rows;
    }

    public int deleteByOrderId(Integer orderId) {
        return jdbc.update("DELETE FROM ORDERDETAIL WHERE MaDonHang = ?", orderId);
    }

    public int delete(Integer id) {
        return jdbc.update("DELETE FROM ORDERDETAIL WHERE MaChiTiet = ?", id);
    }

    private OrderDetail mapOrderDetail(ResultSet rs) throws SQLException {
        User user = new User(
                rs.getInt("userId"),
                rs.getString("TenDangNhap"),
                "",
                rs.getString("Email"),
                rs.getString("VaiTro")
        );

        Order order = new Order();
        order.setId(rs.getInt("MaDonHang"));
        order.setUser(user);
        Timestamp ts = rs.getTimestamp("NgayDat");
        if (ts != null) {
            order.setNgayDat(ts.toLocalDateTime());
        }
        order.setTongTien(rs.getDouble("TongTien"));
        order.setTrangThai(rs.getString("TrangThai"));

        Category category = null;
        int catId = rs.getInt("MaLoaiThe");
        if (!rs.wasNull()) {
            category = new Category(catId, rs.getString("TenLoaiThe"));
        }

        Product product = new Product(
                rs.getInt("MaThe"),
                rs.getString("TenThe"),
                rs.getBigDecimal("MenhGia") != null ? rs.getBigDecimal("MenhGia").toPlainString() : "0",
                rs.getString("HinhAnh"),
                category
        );
        product.setGiaBan(rs.getBigDecimal("GiaBan"));

        return new OrderDetail(
                rs.getInt("MaChiTiet"),
                order,
                product,
                rs.getInt("SoLuong"),
                rs.getDouble("DonGia"),
                null
        );
    }
}
