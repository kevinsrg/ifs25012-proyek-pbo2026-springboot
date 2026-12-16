package org.delcom.ifs25012springbootcsbot.adapter.repository;

import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.domain.repository.IProductRepository;
import java.util.List;
import java.util.Optional;
import javax.sql.DataSource;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;

public class JdbcProductRepository implements IProductRepository {
    private static final RowMapper<Product> MAP = (rs, i) -> new Product(rs.getInt("id"), rs.getString("name"),
            rs.getString("category"), rs.getLong("price"), rs.getInt("stock"), rs.getString("description"),
            rs.getString("image_path"));
    private final JdbcTemplate jdbc;

    public JdbcProductRepository(DataSource ds) { this.jdbc = new JdbcTemplate(ds); }

    @Override public Product save(Product p) {
        if (p.id() == null) {
            int id = JdbcSupport.insert(jdbc, "INSERT INTO products(name,category,price,stock,description,image_path) VALUES (?,?,?,?,?,?)",
                    p.name(), p.category(), p.price(), p.stock(), p.description(), p.imagePath());
            return new Product(id, p.name(), p.category(), p.price(), p.stock(), p.description(), p.imagePath());
        }
        jdbc.update("UPDATE products SET name=?, category=?, price=?, stock=?, description=?, image_path=? WHERE id=?",
                p.name(), p.category(), p.price(), p.stock(), p.description(), p.imagePath(), p.id());
        return p;
    }
    @Override public Optional<Product> findById(Integer id) {
        return jdbc.query("SELECT * FROM products WHERE id=?", MAP, id).stream().findFirst();
    }
    @Override public boolean existsByName(String name) {
        Boolean exists = jdbc.queryForObject(
                "SELECT EXISTS (SELECT 1 FROM products WHERE LOWER(name)=LOWER(?))",
                Boolean.class, name);
        return Boolean.TRUE.equals(exists);
    }
    @Override public List<Product> findAll() { return jdbc.query("SELECT * FROM products ORDER BY id", MAP); }
    @Override public void deleteById(Integer id) { jdbc.update("DELETE FROM products WHERE id=?", id); }
}
