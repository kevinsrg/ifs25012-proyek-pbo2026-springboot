package org.delcom.ifs25012springbootcsbot.config;

import org.delcom.ifs25012springbootcsbot.adapter.ai.GeminiAiGateway;
import org.delcom.ifs25012springbootcsbot.adapter.ai.RuleBasedAiGateway;
import org.delcom.ifs25012springbootcsbot.adapter.presenter.ChatPresenter;
import org.delcom.ifs25012springbootcsbot.adapter.repository.*;
import org.delcom.ifs25012springbootcsbot.adapter.storage.FileStorage;
import org.delcom.ifs25012springbootcsbot.domain.gateway.IAiGateway;
import org.delcom.ifs25012springbootcsbot.domain.repository.*;
import org.delcom.ifs25012springbootcsbot.usecase.*;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import java.util.List;

/** Composition root: seluruh wiring bean ada di sini. */
@Configuration
public class AppConfig {

    @Bean public IUserRepository userRepository(DataSource ds) {
        SchemaInitializer.initialize(ds);
        return new JdbcUserRepository(ds);
    }
    @Bean public IProductRepository productRepository(DataSource ds) { return new JdbcProductRepository(ds); }
    @Bean public IChatRepository chatRepository(DataSource ds) { return new JdbcChatRepository(ds); }

    @Bean public FileStorage fileStorage(@Value("${app.upload-dir}") String dir) { return new FileStorage(dir); }
    @Bean public ChatPresenter chatPresenter() { return new ChatPresenter(); }

    @Bean public IAiGateway aiGateway(@Value("${ai.api-key:}") String key, @Value("${ai.model}") String model,
                                      IProductRepository products) {
        return key == null || key.isBlank() ? new RuleBasedAiGateway(products) : new GeminiAiGateway(key, model);
    }

    @Bean public AuthUseCase authUseCase(IUserRepository r) { return new AuthUseCase(r); }
    @Bean public UserUseCase userUseCase(IUserRepository r) { return new UserUseCase(r); }
    @Bean public ProductUseCase productUseCase(IProductRepository r) { return new ProductUseCase(r); }
    @Bean public ChatUseCase chatUseCase(IChatRepository c, IProductRepository p, IAiGateway ai,
                                         @Value("${app.store-name}") String store) {
        return new ChatUseCase(c, p, ai, store);
    }

    @Bean public ApplicationRunner seedData(AuthUseCase auth, ProductUseCase products,
                                            @Value("${app.root-username}") String u,
                                            @Value("${app.root-password}") String p) {
        return args -> {
            auth.ensureRootAdmin(u, p);
            if (products.search("", null).isEmpty()) {
                for (SeedProduct product : initialProducts()) {
                    products.add(product.name(), product.category(), product.price(), product.stock(),
                            product.description(), product.imagePath());
                }
            }
        };
    }

    private static List<SeedProduct> initialProducts() {
        return List.of(
                new SeedProduct("Jam Tangan Digital", "Aksesoris", 120000, 12,
                        "Tahan cipratan air, garansi 1 bulan", "/images/products/casio-digital-silver-watch.png"),
                new SeedProduct("Dompet Kartu Kulit", "Aksesoris", 45000, 25,
                        "Dompet kartu kulit sintetis, 6 slot", "/images/products/accessories.svg"),
                new SeedProduct("Kacamata Hitam Polarized", "Aksesoris", 85000, 7,
                        "Lensa polarized dengan perlindungan UV", "/images/products/accessories.svg"),
                new SeedProduct("Tas Selempang Wanita", "Aksesoris", 99000, 0,
                        "Tas selempang ringan untuk aktivitas harian", "/images/products/bag.svg"),

                new SeedProduct("Lampu Meja LED", "Perlengkapan Rumah Tangga", 75000, 18,
                        "Lampu meja LED hemat energi dengan tiga tingkat cahaya", "/images/products/household.svg"),
                new SeedProduct("Rak Serbaguna Minimalis", "Perlengkapan Rumah Tangga", 185000, 4,
                        "Rak susun untuk penyimpanan rumah", "/images/products/household.svg"),
                new SeedProduct("Set Alat Makan 24 Pcs", "Perlengkapan Rumah Tangga", 110000, 10,
                        "Set alat makan stainless untuk enam orang", "/images/products/household.svg"),
                new SeedProduct("Botol Minum Stainless 750ml", "Perlengkapan Rumah Tangga", 68000, 0,
                        "Botol minum insulated kapasitas 750 ml", "/images/products/household.svg"),

                new SeedProduct("Kunci Pas Set 8-19mm", "Alat-Alat Motor", 95000, 14,
                        "Satu set kunci pas untuk perawatan motor", "/images/products/motor-tools.svg"),
                new SeedProduct("Pompa Angin Portable", "Alat-Alat Motor", 135000, 6,
                        "Pompa angin mini dengan konektor universal", "/images/products/motor-tools.svg"),
                new SeedProduct("Sarung Tangan Motor Anti Slip", "Alat-Alat Motor", 55000, 0,
                        "Sarung tangan berkendara dengan grip anti slip", "/images/products/motor-tools.svg"),
                new SeedProduct("Helm Half Face SNI", "Alat-Alat Motor", 275000, 9,
                        "Helm half face berstandar SNI", "/images/products/motor-tools.svg"),

                new SeedProduct("Kaos Polos Cotton", "Pakaian", 65000, 50,
                        "Kaos katun polos, pilihan warna hitam, putih, dan navy", "/images/products/plain-t-shirt.svg"),
                new SeedProduct("Kemeja Batik Pria", "Pakaian", 150000, 20,
                        "Batik katun, ukuran M-XXL", "/images/products/batik-shirt.svg"),
                new SeedProduct("Kaos Grafis Unisex", "Pakaian", 79000, 3,
                        "Kaos katun unisex dengan desain kasual", "/images/products/von-dutch-black-shirt.png"),
                new SeedProduct("Kemeja Kasual Lengan Pendek", "Pakaian", 125000, 11,
                        "Kemeja kasual bahan ringan untuk penggunaan harian", "/images/products/uniqlo-beige-shirt.png"),

                new SeedProduct("Earphone Bluetooth TWS", "Elektronik", 225000, 13,
                        "Earphone nirkabel dengan charging case", "/images/products/electronics.svg"),
                new SeedProduct("Power Bank 10000mAh", "Elektronik", 189000, 5,
                        "Power bank dengan dua port pengisian", "/images/products/electronics.svg"),
                new SeedProduct("Keyboard Mechanical RGB", "Elektronik", 425000, 0,
                        "Keyboard mechanical dengan lampu RGB", "/images/products/electronics.svg"),
                new SeedProduct("Mouse Wireless 2.4GHz", "Elektronik", 99000, 22,
                        "Mouse wireless dengan receiver USB", "/images/products/electronics.svg")
        );
    }

    private record SeedProduct(String name, String category, long price, int stock,
                               String description, String imagePath) {}

    @Bean public WebMvcConfigurer uploadsMapping(FileStorage storage) {
        return new WebMvcConfigurer() {
            @Override public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/uploads/**")
                        .addResourceLocations("file:" + storage.root().toString().replace('\\', '/') + "/");
            }
        };
    }
}
