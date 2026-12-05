package com.example.biblioteca;

import org.junit.jupiter.api.Test;
import org.junitpioneer.jupiter.ClearEnvironmentVariable;
import org.junitpioneer.jupiter.SetEnvironmentVariable;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import software.amazon.awssdk.regions.Region;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ClearEnvironmentVariable(key = "ORACLE_WALLET_S3_BUCKET")
@ClearEnvironmentVariable(key = "ORACLE_WALLET_S3_KEY")
@ClearEnvironmentVariable(key = "AWS_REGION")
@ClearEnvironmentVariable(key = "AWS_DEFAULT_REGION")
@ClearEnvironmentVariable(key = "TNS_ADMIN")
@ClearEnvironmentVariable(key = "DB_URL")
class OracleEnvironmentTest {

    @Test
    void debeOmitirWalletSinConfiguracion() {
        assertDoesNotThrow(
                OracleWalletBootstrap::loadFromEnvironment);
    }

    @Test
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_BUCKET", value = " ")
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_KEY", value = " ")
    void debeOmitirWalletConConfiguracionVacia() {
        assertDoesNotThrow(
                OracleWalletBootstrap::loadFromEnvironment);
    }

    @Test
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_BUCKET", value = "bucket-test")
    void debeRechazarConfiguracionSinKey() {
        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                OracleWalletBootstrap::loadFromEnvironment);

        assertTrue(error.getMessage().contains(
                "must both be configured"));
    }

    @Test
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_KEY", value = "wallet.zip")
    void debeRechazarConfiguracionSinBucket() {
        assertThrows(IllegalStateException.class,
                OracleWalletBootstrap::loadFromEnvironment);
    }

    @Test
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_BUCKET", value = "bucket-test")
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_KEY", value = "wallet.zip")
    void debeRechazarConfiguracionSinRegion() {
        IllegalStateException error = assertThrows(
                IllegalStateException.class,
                OracleWalletBootstrap::loadFromEnvironment);

        assertTrue(error.getMessage().contains("AWS_REGION"));
    }

    @Test
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_BUCKET", value = "bucket-test")
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_KEY", value = "wallet.zip")
    @SetEnvironmentVariable(key = "AWS_REGION", value = " ")
    @SetEnvironmentVariable(key = "AWS_DEFAULT_REGION", value = " ")
    void debeRechazarRegionesVacias() {
        assertThrows(IllegalStateException.class,
                OracleWalletBootstrap::loadFromEnvironment);
    }

    @Test
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_BUCKET", value = "bucket-test")
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_KEY", value = "wallet.zip")
    @SetEnvironmentVariable(key = "AWS_REGION", value = "us-east-1")
    @SetEnvironmentVariable(key = "TNS_ADMIN", value = "wallet-test")
    void debeUtilizarRegionYDirectorioConfigurados() {
        verificarCarga("wallet-test");
    }

    @Test
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_BUCKET", value = "bucket-test")
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_KEY", value = "wallet.zip")
    @SetEnvironmentVariable(
            key = "AWS_DEFAULT_REGION", value = "us-east-1")
    void debeUtilizarRegionAlternativaYDirectorioPredeterminado() {
        verificarCarga("/app/wallet");
    }

    @Test
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_BUCKET", value = "bucket-test")
    @SetEnvironmentVariable(
            key = "ORACLE_WALLET_S3_KEY", value = "wallet.zip")
    @SetEnvironmentVariable(key = "AWS_REGION", value = " ")
    @SetEnvironmentVariable(
            key = "AWS_DEFAULT_REGION", value = "us-east-1")
    @SetEnvironmentVariable(key = "TNS_ADMIN", value = " ")
    void debeUtilizarValoresAlternativosSiEstanEnBlanco() {
        verificarCarga("/app/wallet");
    }

    private void verificarCarga(String directorio) {
        try (MockedStatic<OracleWalletBootstrap> wallet =
                     mockStatic(OracleWalletBootstrap.class)) {

            wallet.when(OracleWalletBootstrap::loadFromEnvironment)
                    .thenCallRealMethod();

            OracleWalletBootstrap.loadFromEnvironment();

            wallet.verify(() ->
                    OracleWalletBootstrap.loadFromS3(
                            "bucket-test",
                            "wallet.zip",
                            Region.US_EAST_1,
                            Path.of(directorio)));
        }
    }

    @Test
    @SetEnvironmentVariable(key = "DB_URL", value = "biblioteca_high")
    @SetEnvironmentVariable(key = "TNS_ADMIN", value = "wallet-test")
    void debeNormalizarUrlDuranteArranque() {
        verificarArranque(
                "jdbc:oracle:thin:@biblioteca_high?TNS_ADMIN=wallet-test");
    }

    @Test
    @SetEnvironmentVariable(key = "DB_URL", value = " ")
    void debeOmitirNormalizacionConUrlVacia() {
        verificarArranque(null);
    }

    private void verificarArranque(String urlEsperada) {
        String anterior = System.getProperty("DB_URL");
        String[] args = {};

        try (
            MockedStatic<OracleWalletBootstrap> wallet =
                    mockStatic(OracleWalletBootstrap.class);
            MockedStatic<SpringApplication> spring =
                    mockStatic(SpringApplication.class)
        ) {
            System.clearProperty("DB_URL");

            BibliotecaApplication.main(args);

            assertEquals(urlEsperada, System.getProperty("DB_URL"));

            wallet.verify(OracleWalletBootstrap::loadFromEnvironment);

            spring.verify(() ->
                    SpringApplication.run(
                            BibliotecaApplication.class, args));
        } finally {
            if (anterior == null) {
                System.clearProperty("DB_URL");
            } else {
                System.setProperty("DB_URL", anterior);
            }
        }
    }
}