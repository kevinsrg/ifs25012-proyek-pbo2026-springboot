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
import org.springframework.boot.jdbc.DataSourceBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.env.Environment;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import com.zaxxer.hikari.HikariDataSource;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.stream.Collectors;

/** Composition root: seluruh wiring bean ada di sini. */
@Configuration
public class AppConfig {

    @Bean
    @Profile("!test")
    public DataSource dataSource(
            @Value("${DB_URL:}") String configuredDatabaseUrl,
            @Value("${DB_HOST:localhost}") String configuredHost,
            @Value("${DB_PORT:5432}") String configuredPort,
            @Value("${DB_NAME:${DB_DATABASE:pbo2026_csbot}}") String configuredDatabase,
            @Value("${DB_DATABASE:pbo2026_csbot}") String databaseAlias,
            @Value("${DB_USERNAME:}") String configuredUsername,
            @Value("${DB_USER:}") String usernameAlias,
            @Value("${DB_PASSWORD:}") String configuredPassword,
            Environment environment) {
        String configuredUrl = firstNonBlank(configuredDatabaseUrl);
        if (configuredUrl != null) {
            boolean h2Url = configuredUrl.regionMatches(true, 0, "jdbc:h2:", 0, "jdbc:h2:".length());
            String username = firstNonBlank(configuredUsername, usernameAlias, h2Url ? "sa" : "postgres");
            String password = passwordOrDefault(configuredPassword, environment, h2Url ? "" : "postgres");
            return createDataSource(configuredUrl, username, password);
        }

        String database = requiredConfigurationValue(
                configuredDatabase, databaseAlias, "DB_NAME", "DB_DATABASE");
        String username = firstNonBlank(configuredUsername, usernameAlias, "postgres");
        String password = passwordOrDefault(configuredPassword, environment, "postgres");
        String host = firstNonBlank(configuredHost, "localhost");
        String port = firstNonBlank(configuredPort, "5432");

        LinkedHashSet<String> hosts = new LinkedHashSet<>();
        hosts.add(host);
        hosts.add("127.0.0.1");
        hosts.add("localhost");

        String jdbcUrl = "jdbc:postgresql://"
                + hosts.stream().map(candidate -> candidate + ":" + port).collect(Collectors.joining(","))
                + "/" + database + "?sslmode=disable";

        return createDataSource(jdbcUrl, username, password);
    }

    private static DataSource createDataSource(String jdbcUrl, String username, String password) {
        return DataSourceBuilder.create()
                .type(HikariDataSource.class)
                .url(jdbcUrl)
                .username(username)
                .password(password)
                .build();
    }

    private static String passwordOrDefault(
            String configuredPassword, Environment environment, String fallbackPassword) {
        if (!environment.containsProperty("DB_PASSWORD")) {
            return fallbackPassword;
        }
        String password = firstNonBlank(configuredPassword);
        return password == null ? "" : password;
    }

    private static String requiredConfigurationValue(
            String configuredValue, String fallbackValue, String primaryName, String fallbackName) {
        String value = firstNonBlank(configuredValue, fallbackValue);
        if (value == null) {
            throw new IllegalStateException("Set " + primaryName + " or " + fallbackName
                    + " to configure the PostgreSQL connection");
        }
        return value;
    }

    private static String firstNonBlank(String... values) {
        for (String value : values) {
            if (value != null && !value.trim().isEmpty()) {
                return value.trim();
            }
        }
        return null;
    }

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

    @Bean public ApplicationRunner seedData(AuthUseCase auth, ProductUseCase products, IProductRepository productRepository,
                                            @Value("${app.root-username}") String u,
                                            @Value("${app.root-password}") String p) {
        return args -> {
            auth.ensureRootAdmin(u, p);
            for (SeedProduct product : initialProducts()) {
                if (!productRepository.existsByName(product.name())) {
                    products.add(product.name(), product.category(), product.price(), product.stock(),
                            product.description(), product.imagePath());
                }
            }
        };
    }

    private static List<SeedProduct> initialProducts() {
        return List.of(
                new SeedProduct("Jam Tangan Digital", "Aksesoris", 120000, 12,
                        "Tahan cipratan air, garansi 1 bulan", "/images/products/digital-watch.jpg"),
                new SeedProduct("Dompet Kartu Kulit", "Aksesoris", 45000, 25,
                        "Dompet kartu kulit sintetis, 6 slot", "/images/products/wallet.jpg"),
                new SeedProduct("Kacamata Hitam Polarized", "Aksesoris", 85000, 7,
                        "Lensa polarized dengan perlindungan UV", "/images/products/sunglasses.jpg"),
                new SeedProduct("Tas Selempang Wanita", "Aksesoris", 99000, 0,
                        "Tas selempang ringan untuk aktivitas harian", "/images/products/crossbody-bag.jpg"),

                new SeedProduct("Lampu Meja LED", "Perlengkapan Rumah Tangga", 75000, 18,
                        "Lampu meja LED hemat energi dengan tiga tingkat cahaya", "/images/products/desk-lamp.jpg"),
                new SeedProduct("Rak Serbaguna Minimalis", "Perlengkapan Rumah Tangga", 185000, 4,
                        "Rak susun untuk penyimpanan rumah", "/images/products/storage-shelf.jpg"),
                new SeedProduct("Set Alat Makan 24 Pcs", "Perlengkapan Rumah Tangga", 110000, 10,
                        "Set alat makan stainless untuk enam orang", "/images/products/cutlery-set.jpg"),
                new SeedProduct("Botol Minum Stainless 750ml", "Perlengkapan Rumah Tangga", 68000, 0,
                        "Botol minum insulated kapasitas 750 ml", "/images/products/stainless-bottle.jpg"),

                new SeedProduct("Kunci Pas Set 8-19mm", "Alat-Alat Motor", 95000, 14,
                        "Satu set kunci pas untuk perawatan motor", "/images/products/wrench-set.jpg"),
                new SeedProduct("Pompa Angin Portable", "Alat-Alat Motor", 135000, 6,
                        "Pompa angin mini dengan konektor universal", "/images/products/portable-air-pump.jpg"),
                new SeedProduct("Sarung Tangan Motor Anti Slip", "Alat-Alat Motor", 55000, 0,
                        "Sarung tangan berkendara dengan grip anti slip", "/images/products/motorcycle-gloves.jpg"),
                new SeedProduct("Helm Half Face SNI", "Alat-Alat Motor", 275000, 9,
                        "Helm half face berstandar SNI", "/images/products/motorcycle-helmet.jpg"),

                new SeedProduct("Kaos Polos Cotton", "Pakaian", 65000, 50,
                        "Kaos katun polos, pilihan warna hitam, putih, dan navy", "/images/products/plain-cotton-tshirt.jpg"),
                new SeedProduct("Kemeja Batik Pria", "Pakaian", 150000, 20,
                        "Batik katun, ukuran M-XXL", "/images/products/batik-shirt.jpg"),
                new SeedProduct("Kaos Grafis Unisex", "Pakaian", 79000, 3,
                        "Kaos katun unisex dengan desain kasual", "/images/products/graphic-tshirt.png"),
                new SeedProduct("Kemeja Kasual Lengan Pendek", "Pakaian", 125000, 11,
                        "Kemeja kasual bahan ringan untuk penggunaan harian", "/images/products/casual-shirt.jpg"),

                new SeedProduct("Earphone Bluetooth TWS", "Elektronik", 225000, 13,
                        "Earphone nirkabel dengan charging case", "/images/products/bluetooth-earbuds.jpg"),
                new SeedProduct("Power Bank 10000mAh", "Elektronik", 189000, 5,
                        "Power bank dengan dua port pengisian", "/images/products/power-bank.jpg"),
                new SeedProduct("Keyboard Mechanical RGB", "Elektronik", 425000, 0,
                        "Keyboard mechanical dengan lampu RGB", "/images/products/mechanical-keyboard.jpg"),
                new SeedProduct("Mouse Wireless 2.4GHz", "Elektronik", 99000, 22,
                        "Mouse wireless dengan receiver USB", "/images/products/wireless-mouse.jpg")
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
