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
                products.add("Kemeja Batik Pria", "Pakaian", 150000, 20, "Batik katun, ukuran M-XXL", null);
                products.add("Sepatu Sneakers Putih", "Sepatu", 275000, 8, "Ukuran 38-44, sol karet", null);
                products.add("Tas Ransel Laptop", "Tas", 199000, 0, "Muat laptop 15 inci, anti air", null);
                products.add("Kaos Polos Cotton", "Pakaian", 65000, 50, "Warna hitam, putih, navy", null);
                products.add("Jam Tangan Digital", "Aksesoris", 120000, 12, "Tahan cipratan air, garansi 1 bulan", null);
            }
        };
    }

    @Bean public WebMvcConfigurer uploadsMapping(FileStorage storage) {
        return new WebMvcConfigurer() {
            @Override public void addResourceHandlers(ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/uploads/**")
                        .addResourceLocations("file:" + storage.root().toString().replace('\\', '/') + "/");
            }
        };
    }
}
