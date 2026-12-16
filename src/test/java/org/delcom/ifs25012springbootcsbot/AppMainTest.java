package org.delcom.ifs25012springbootcsbot;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.mockStatic;

class AppMainTest {
    @Test
    void loadsEnvironmentThenStartsSpringWithoutLaunchingAContext() throws Exception {
        String[] args = {"--coverage-test"};
        try (MockedStatic<DotEnv> dotenv = mockStatic(DotEnv.class);
             MockedStatic<SpringApplication> spring = mockStatic(SpringApplication.class)) {
            App.main(args);
            dotenv.verify(DotEnv::load);
            spring.verify(() -> SpringApplication.run(App.class, args));
        }
    }
}
