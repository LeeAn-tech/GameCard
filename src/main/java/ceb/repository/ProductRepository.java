package ceb.repository;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ceb.model.Category;
import ceb.model.Product;

@Repository
public class ProductRepository {

    @Autowired
    private JdbcTemplate jdbc;

    private static final String BASE_SELECT = """
        SELECT p.MaThe AS id, p.TenThe, p.MenhGia, p.GiaBan, p.HinhAnh,
               p.NhaPhatHanh, p.MoTa, p.NguongCanhBao, p.TrangThai,
               c.MaLoaiThe AS category_id, c.TenLoaiThe AS category_name,
               c.NhaPhatHanh AS category_publisher,
               COALESCE((SELECT COUNT(*) FROM CARD_CODE cc WHERE cc.MaThe = p.MaThe AND cc.TrangThai = 'AVAILABLE'), 0) AS available_stock
        FROM PRODUCT p
        LEFT JOIN CATEGORY c ON p.MaLoaiThe = c.MaLoaiThe
        """;

    private Product mapRowToProduct(ResultSet rs, int rowNum) throws SQLException {
        Category category = null;
        int catId = rs.getInt("category_id");
        if (!rs.wasNull()) {
            category = new Category(catId, rs.getString("category_name"));
            category.setNhaPhatHanh(rs.getString("category_publisher"));
        }

        Product product = new Product(
                rs.getInt("id"),
                rs.getString("TenThe"),
                rs.getBigDecimal("MenhGia") != null ? rs.getBigDecimal("MenhGia").toPlainString() : "0",
                rs.getString("HinhAnh"),
                category
        );
        product.setGiaBan(rs.getBigDecimal("GiaBan"));
        product.setNhaPhatHanh(rs.getString("NhaPhatHanh"));
        product.setMoTa(rs.getString("MoTa"));
        product.setNguongCanhBao(rs.getInt("NguongCanhBao"));
        product.setActive(rs.getBoolean("TrangThai"));
        product.setAvailableStock(rs.getInt("available_stock"));
        return product;
    }

    public List<Product> findAll() {
        return jdbc.query(BASE_SELECT + " ORDER BY p.MaLoaiThe, p.MenhGia ASC", this::mapRowToProduct);
    }

    public List<Product> findAllActive() {
        return jdbc.query(BASE_SELECT + " WHERE p.TrangThai = 1 ORDER BY p.MaLoaiThe, p.MenhGia ASC", this::mapRowToProduct);
    }

    public List<Product> findLowStockProducts() {
        return jdbc.query("""
            SELECT * FROM (
                SELECT p.MaThe AS id, p.TenThe, p.MenhGia, p.GiaBan, p.HinhAnh,
                       p.NhaPhatHanh, p.MoTa, p.NguongCanhBao, p.TrangThai,
                       c.MaLoaiThe AS category_id, c.TenLoaiThe AS category_name,
                       c.NhaPhatHanh AS category_publisher,
                       COALESCE((SELECT COUNT(*) FROM CARD_CODE cc WHERE cc.MaThe = p.MaThe AND cc.TrangThai = 'AVAILABLE'), 0) AS available_stock
                FROM PRODUCT p
                LEFT JOIN CATEGORY c ON p.MaLoaiThe = c.MaLoaiThe
                WHERE p.TrangThai = 1
            ) t
            WHERE t.available_stock <= t.NguongCanhBao
            ORDER BY t.available_stock ASC
            """, this::mapRowToProduct);
    }

    public Product findById(Integer id) {
        try {
            return jdbc.queryForObject(BASE_SELECT + " WHERE p.MaThe = ?", this::mapRowToProduct, id);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    public void create(Product product) {
        save(product);
    }

    public int save(Product product) {
        String sql = """
            INSERT INTO PRODUCT (TenThe, MenhGia, GiaBan, HinhAnh, MaLoaiThe, NhaPhatHanh, MoTa, NguongCanhBao, TrangThai)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        BigDecimal face = new BigDecimal(product.getMenhGiaNumber());
        BigDecimal sale = product.getGiaBan() != null && product.getGiaBan().longValue() > 0
                ? product.getGiaBan()
                : face;
        return jdbc.update(sql,
                product.getTenThe(),
                face,
                sale,
                product.getHinhAnh(),
                product.getCategory() != null ? product.getCategory().getMaLoaiThe() : null,
                product.getNhaPhatHanh(),
                product.getMoTa(),
                product.getNguongCanhBao(),
                product.getActive());
    }

    public int update(Product product) {
        String sql = """
            UPDATE PRODUCT
            SET TenThe = ?, MenhGia = ?, GiaBan = ?, HinhAnh = ?, MaLoaiThe = ?,
                NhaPhatHanh = ?, MoTa = ?, NguongCanhBao = ?, TrangThai = ?
            WHERE MaThe = ?
            """;
        BigDecimal face = new BigDecimal(product.getMenhGiaNumber());
        BigDecimal sale = product.getGiaBan() != null && product.getGiaBan().longValue() > 0
                ? product.getGiaBan()
                : face;
        return jdbc.update(sql,
                product.getTenThe(),
                face,
                sale,
                product.getHinhAnh(),
                product.getCategory() != null ? product.getCategory().getMaLoaiThe() : null,
                product.getNhaPhatHanh(),
                product.getMoTa(),
                product.getNguongCanhBao(),
                product.getActive(),
                product.getId());
    }

    public int delete(Integer id) {
        return jdbc.update("DELETE FROM PRODUCT WHERE MaThe = ?", id);
    }

    public int countProducts() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM PRODUCT", Integer.class);
        return count == null ? 0 : count;
    }

    public List<Product> search(String keyword) {
        String sql = BASE_SELECT + """
             WHERE p.TrangThai = 1
               AND (LOWER(p.TenThe) LIKE LOWER(?)
                    OR LOWER(COALESCE(p.NhaPhatHanh, '')) LIKE LOWER(?)
                    OR LOWER(COALESCE(c.TenLoaiThe, '')) LIKE LOWER(?)
                    OR CAST(p.MenhGia AS VARCHAR) LIKE ?)
             ORDER BY p.MenhGia ASC
            """;
        String value = "%" + keyword + "%";
        return jdbc.query(sql, this::mapRowToProduct, value, value, value, value);
    }

    public List<Product> findByCategoryId(Integer categoryId) {
        return jdbc.query(BASE_SELECT + " WHERE p.TrangThai = 1 AND p.MaLoaiThe = ? ORDER BY p.MenhGia ASC",
                this::mapRowToProduct, categoryId);
    }
}
