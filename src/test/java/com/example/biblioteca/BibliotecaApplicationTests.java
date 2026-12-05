package com.example.biblioteca;

import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.mockito.Mockito.*;

class BibliotecaApplicationTests {

    @Test
    void debeInicializarWalletYArrancarAplicacion() {
        String[] args = {};

        String propiedadAnterior = System.getProperty("DB_URL");

        try (
            MockedStatic<OracleWalletBootstrap> wallet =
                    mockStatic(OracleWalletBootstrap.class);
            MockedStatic<SpringApplication> spring =
                    mockStatic(SpringApplication.class)
        ) {
            BibliotecaApplication.main(args);

            wallet.verify(OracleWalletBootstrap::loadFromEnvironment);

            spring.verify(() ->
                    SpringApplication.run(BibliotecaApplication.class, args));
        } finally {
            if (propiedadAnterior == null) {
                System.clearProperty("DB_URL");
            } else {
                System.setProperty("DB_URL", propiedadAnterior);
            }
        }
    }
}