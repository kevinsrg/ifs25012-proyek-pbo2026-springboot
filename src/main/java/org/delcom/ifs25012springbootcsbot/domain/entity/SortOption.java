package org.delcom.ifs25012springbootcsbot.domain.entity;

import java.util.Comparator;

public enum SortOption {
    NAME_ASC("Nama A-Z", Comparator.comparing((Product p) -> p.name().toLowerCase())),
    PRICE_ASC("Harga termurah", Comparator.comparingLong(Product::price)),
    PRICE_DESC("Harga termahal", Comparator.comparingLong(Product::price).reversed()),
    STOCK_DESC("Stok terbanyak", Comparator.comparingInt(Product::stock).reversed()),
    STOCK_ASC("Stok tersedikit", Comparator.comparingInt(Product::stock));

    private final String label;
    private final Comparator<Product> comparator;

    SortOption(String label, Comparator<Product> comparator) {
        this.label = label;
        this.comparator = comparator;
    }
    public Comparator<Product> comparator() { return comparator; }
    @Override public String toString() { return label; }
}
