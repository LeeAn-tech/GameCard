package ceb.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import ceb.model.Category;

@Repository
public class CategoryRepository {

    @Autowired
    private JdbcTemplate jdbc;

    public List<Category> findAll() {
        String sql = "SELECT MaLoaiThe, TenLoaiThe, NhaPhatHanh, MoTa FROM CATEGORY ORDER BY MaLoaiThe ASC";
        return jdbc.query(sql, (rs, idx) -> fetch(rs));
    }

    public Category findById(Integer id) {
        try {
            String sql = "SELECT MaLoaiThe, TenLoaiThe, NhaPhatHanh, MoTa FROM CATEGORY WHERE MaLoaiThe = ?";
            return jdbc.queryForObject(sql, (rs, idx) -> fetch(rs), id);
        } catch (EmptyResultDataAccessException ex) {
            return null;
        }
    }

    public int add(Category obj) {
        String sql = "INSERT INTO CATEGORY (TenLoaiThe, NhaPhatHanh, MoTa) VALUES (?, ?, ?)";
        return jdbc.update(sql, obj.getTenLoaiThe(), obj.getNhaPhatHanh(), obj.getMoTa());
    }

    public int edit(Category obj) {
        String sql = "UPDATE CATEGORY SET TenLoaiThe = ?, NhaPhatHanh = ?, MoTa = ? WHERE MaLoaiThe = ?";
        return jdbc.update(sql, obj.getTenLoaiThe(), obj.getNhaPhatHanh(), obj.getMoTa(), obj.getMaLoaiThe());
    }

    public int delete(Integer id) {
        return jdbc.update("DELETE FROM CATEGORY WHERE MaLoaiThe = ?", id);
    }

    private static Category fetch(ResultSet rs) throws SQLException {
        return new Category(
                rs.getInt("MaLoaiThe"),
                rs.getString("TenLoaiThe"),
                rs.getString("NhaPhatHanh"),
                rs.getString("MoTa")
        );
    }
}
