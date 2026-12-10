package org.delcom.ifs25012springbootcsbot.usecase;

import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.domain.entity.SortOption;
import org.delcom.ifs25012springbootcsbot.domain.exception.DomainException;
import org.delcom.ifs25012springbootcsbot.domain.exception.EntityNotFoundException;
import org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IProductRepository;
import java.util.List;
import java.util.Locale;

public class ProductUseCase {
    private final IProductRepository products;

    public ProductUseCase(IProductRepository products) { this.products = products; }

    public Product add(String name, String category, long price, int stock, String desc, String image)
            throws DomainException {
        validate(name, price, stock);
        return products.save(new Product(null, name.trim(), cat(category), price, stock, desc, image));
    }

    public Product update(int id, String name, String category, long price, int stock, String desc, String image)
            throws DomainException {
        Product old = get(id);
        validate(name, price, stock);
        return products.save(new Product(id, name.trim(), cat(category), price, stock, desc,
                image == null ? old.imagePath() : image));
    }

    public void delete(int id) throws DomainException {
        get(id);
        products.deleteById(id);
    }

    public Product get(int id) throws DomainException {
        return products.findById(id).orElseThrow(() -> new EntityNotFoundException("Produk", id));
    }

    public List<Product> search(String keyword, SortOption sort) {
        return search(keyword, null, sort);
    }

    public List<Product> search(String keyword, String category, SortOption sort) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase(Locale.ROOT);
        String c = category == null ? "" : category.trim();
        return products.findAll().stream()
                .filter(p -> (p.name().toLowerCase(Locale.ROOT).contains(k)
                        || p.category().toLowerCase(Locale.ROOT).contains(k))
                        && (c.isEmpty() || p.category().equalsIgnoreCase(c)))
                .sorted((sort == null ? SortOption.NAME_ASC : sort).comparator())
                .toList();
    }

    private String cat(String c) { return c == null || c.isBlank() ? "Umum" : c.trim(); }

    private void validate(String name, long price, int stock) throws ValidationException {
        if (name == null || name.isBlank()) throw new ValidationException("Nama produk tidak boleh kosong");
        if (price <= 0) throw new ValidationException("Harga harus lebih dari 0");
        if (stock < 0) throw new ValidationException("Stok tidak boleh negatif");
    }
}
