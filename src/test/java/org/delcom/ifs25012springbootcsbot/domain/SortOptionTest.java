package org.delcom.ifs25012springbootcsbot.domain;

import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.domain.entity.SortOption;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SortOptionTest {
    @Test
    void exposesLabelsAndComparatorsForEachSort() {
        Product cheap = new Product(1, "z", "c", 1, 2, null, null);
        Product costly = new Product(2, "A", "c", 9, 8, null, null);
        assertEquals("Nama A-Z", SortOption.NAME_ASC.toString());
        assertEquals("Harga termurah", SortOption.PRICE_ASC.toString());
        assertEquals("Harga termahal", SortOption.PRICE_DESC.toString());
        assertEquals("Stok terbanyak", SortOption.STOCK_DESC.toString());
        assertEquals("Stok tersedikit", SortOption.STOCK_ASC.toString());
        assertEquals(List.of(costly, cheap), List.of(cheap, costly).stream().sorted(SortOption.NAME_ASC.comparator()).toList());
        assertEquals(List.of(cheap, costly), List.of(costly, cheap).stream().sorted(SortOption.PRICE_ASC.comparator()).toList());
        assertEquals(List.of(costly, cheap), List.of(cheap, costly).stream().sorted(SortOption.PRICE_DESC.comparator()).toList());
        assertEquals(List.of(costly, cheap), List.of(cheap, costly).stream().sorted(SortOption.STOCK_DESC.comparator()).toList());
        assertEquals(List.of(cheap, costly), List.of(costly, cheap).stream().sorted(SortOption.STOCK_ASC.comparator()).toList());
    }
}
