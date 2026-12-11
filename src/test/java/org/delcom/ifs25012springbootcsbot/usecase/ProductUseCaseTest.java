package org.delcom.ifs25012springbootcsbot.usecase;

import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.domain.entity.SortOption;
import org.delcom.ifs25012springbootcsbot.domain.exception.EntityNotFoundException;
import org.delcom.ifs25012springbootcsbot.domain.exception.ValidationException;
import org.delcom.ifs25012springbootcsbot.domain.repository.IProductRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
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

    @Test
    void addUpdateDeleteAndGetValidateInputsAndPreserveOmittedImage() throws Exception {
        IProductRepository repository = mock(IProductRepository.class);
        Product saved = new Product(4, "Name", "Umum", 5, 0, null, "old.png");
        when(repository.save(org.mockito.ArgumentMatchers.any())).thenAnswer(call -> {
            Product product = call.getArgument(0);
            return product.id() == null ? saved : product;
        });
        when(repository.findById(4)).thenReturn(java.util.Optional.of(saved));
        ProductUseCase products = new ProductUseCase(repository);

        assertEquals(saved, products.add(" Name ", null, 5, 0, null, "old.png"));
        assertThrows(ValidationException.class, () -> products.add(null, "cat", 5, 0, null, null));
        assertThrows(ValidationException.class, () -> products.add(" ", "cat", 5, 0, null, null));
        assertThrows(ValidationException.class, () -> products.add("name", "cat", 0, 0, null, null));
        assertThrows(ValidationException.class, () -> products.add("name", "cat", 5, -1, null, null));
        assertEquals("old.png", products.update(4, "Name", "", 5, 0, null, null).imagePath());
        assertEquals("new.png", products.update(4, "Name", " cat ", 5, 0, null, "new.png").imagePath());
        assertThrows(EntityNotFoundException.class, () -> products.get(9));
        assertThrows(EntityNotFoundException.class, () -> products.update(9, "Name", "cat", 5, 0, null, null));
        assertThrows(EntityNotFoundException.class, () -> products.delete(9));
        products.delete(4);
        org.mockito.Mockito.verify(repository).deleteById(4);
    }

    @Test
    void searchHandlesNullsEmptyCategoriesAndDefaultSorting() {
        IProductRepository repository = mock(IProductRepository.class);
        Product alpha = new Product(1, "Alpha", "C", 10, 4, "", null);
        Product beta = new Product(2, "Beta", "D", 5, 0, "", null);
        when(repository.findAll()).thenReturn(List.of(beta, alpha));
        ProductUseCase products = new ProductUseCase(repository);
        assertEquals(List.of(alpha, beta), products.search(null, (SortOption) null));
        assertEquals(List.of(alpha), products.search("", " c ", SortOption.STOCK_DESC));
        assertEquals(List.of(beta), products.search("d", null, SortOption.NAME_ASC));
    }
}
