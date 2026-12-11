package org.delcom.ifs25012springbootcsbot;

import org.delcom.ifs25012springbootcsbot.domain.entity.Product;
import org.delcom.ifs25012springbootcsbot.adapter.ai.GeminiAiGateway;
import org.delcom.ifs25012springbootcsbot.adapter.ai.RuleBasedAiGateway;
import org.delcom.ifs25012springbootcsbot.config.AppConfig;
import org.delcom.ifs25012springbootcsbot.usecase.ProductUseCase;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.DefaultApplicationArguments;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@SpringBootTest
@ActiveProfiles("test")
class AppTest {
    @Autowired private ProductUseCase products;
    @Autowired @Qualifier("seedData") private ApplicationRunner seedData;
    @Autowired private AppConfig config;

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

    @Test
    void aiConfigurationSelectsDemoOrGeminiWithoutSendingRequests() {
        AppConfig directConfig = new AppConfig();
        assertInstanceOf(RuleBasedAiGateway.class, directConfig.aiGateway(" ", "model",
                org.mockito.Mockito.mock(org.delcom.ifs25012springbootcsbot.domain.repository.IProductRepository.class)));
        assertInstanceOf(RuleBasedAiGateway.class, directConfig.aiGateway(null, "model",
                org.mockito.Mockito.mock(org.delcom.ifs25012springbootcsbot.domain.repository.IProductRepository.class)));
        assertInstanceOf(GeminiAiGateway.class, directConfig.aiGateway("configured-key", "model",
                org.mockito.Mockito.mock(org.delcom.ifs25012springbootcsbot.domain.repository.IProductRepository.class)));
    }

    @Test
    void uploadsConfigurationRegistersThePublicLocation() {
        ResourceHandlerRegistry registry = mock(ResourceHandlerRegistry.class);
        ResourceHandlerRegistration registration = mock(ResourceHandlerRegistration.class);
        when(registry.addResourceHandler("/uploads/**")).thenReturn(registration);
        new AppConfig().uploadsMapping(new org.delcom.ifs25012springbootcsbot.adapter.storage.FileStorage("target/test-uploads"))
                .addResourceHandlers(registry);
        verify(registration).addResourceLocations(org.mockito.ArgumentMatchers.startsWith("file:"));
    }
}
