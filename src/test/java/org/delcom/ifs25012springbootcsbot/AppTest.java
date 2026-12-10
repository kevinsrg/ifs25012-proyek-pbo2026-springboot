package org.delcom.ifs25012springbootcsbot;

import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.usecase.ProductUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest
@ActiveProfiles("test")
class AppTest {
    @Autowired private ProductUseCase products;
    @Autowired @Qualifier("seedData") private ApplicationRunner seedData;

    @Test
    void contextLoads() { }

    @Test
    void seedsProductsAcrossAllRequiredCategories() {
        List<Product> catalog = products.search("", null);
        Set<String> categories = catalog.stream().map(Product::category).collect(Collectors.toSet());

        assertTrue(catalog.size() >= 15, "Seed should provide at least 15 products");
        assertTrue(categories.containsAll(Set.of(
                "Aksesoris", "Perlengkapan Rumah Tangga", "Alat-Alat Motor", "Pakaian", "Elektronik")));
        assertTrue(catalog.stream().anyMatch(product -> product.stock() == 0),
                "Seed should include at least one out-of-stock product");
        assertTrue(catalog.stream().allMatch(product -> product.imagePath() != null
                        && !product.imagePath().isBlank()),
                "Seed products should have an image path");
    }

    @Test
    void seededProductImagesAreBundledLocally() {
        for (Product product : products.search("", null)) {
            String resourcePath = "/META-INF/resources" + product.imagePath();
            assertTrue(getClass().getResource(resourcePath) != null,
                    "Missing local product image: " + product.imagePath());
        }
    }

    @Test
    void runningProductSeederAgainDoesNotDuplicateProducts() throws Exception {
        int before = products.search("", null).size();

        seedData.run(new DefaultApplicationArguments());

        assertEquals(before, products.search("", null).size());
    }
}
