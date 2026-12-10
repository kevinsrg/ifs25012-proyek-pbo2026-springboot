package org.delcom.ifs25012springbootcsbot.usecase;

import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.domain.entity.SortOption;
import org.delcom.ifs25012springbootcsbot.domain.repository.IProductRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ProductUseCaseTest {
    @Test
    void searchCombinesNameAndCategoryFiltersThenSorts() {
        Product cheaperShirt = new Product(1, "Kaos Polos", "Pakaian", 65000, 10, "", null);
        Product moreExpensiveShirt = new Product(2, "Kaos Batik", "Pakaian", 90000, 5, "", null);
        Product electronic = new Product(3, "Kaos Elektronik", "Elektronik", 120000, 3, "", null);
        IProductRepository repository = mock(IProductRepository.class);
        when(repository.findAll()).thenReturn(List.of(cheaperShirt, moreExpensiveShirt, electronic));
        ProductUseCase products = new ProductUseCase(repository);

        List<Product> result = products.search("kaos", "pakaian", SortOption.PRICE_DESC);

        assertEquals(List.of(moreExpensiveShirt, cheaperShirt), result);
    }
}
