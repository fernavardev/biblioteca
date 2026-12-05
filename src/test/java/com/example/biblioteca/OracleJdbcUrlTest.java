package com.example.biblioteca;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class OracleJdbcUrlTest {

    @Test
    void debeConservarUrlJdbcCompleta() {
        String url = "jdbc:oracle:thin:@localhost:1521/XEPDB1";

        assertEquals(url, OracleJdbcUrl.normalize(url, null));
    }

    @Test
    void debeNormalizarAliasConWalletPersonalizada() {
        assertEquals(
                "jdbc:oracle:thin:@biblioteca_high?TNS_ADMIN=/custom/wallet",
                OracleJdbcUrl.normalize(" biblioteca_high ", " /custom/wallet "));
    }

    @Test
    void debeUtilizarWalletPredeterminada() {
        String esperado =
                "jdbc:oracle:thin:@biblioteca_high?TNS_ADMIN=/app/wallet";

        assertEquals(esperado,
                OracleJdbcUrl.normalize("biblioteca_high", null));

        assertEquals(esperado,
                OracleJdbcUrl.normalize("biblioteca_high", " "));
    }

    @Test
    void debeRechazarUrlNula() {
        assertThrows(IllegalArgumentException.class,
                () -> OracleJdbcUrl.normalize(null, null));
    }

    @Test
    void debeRechazarUrlVacia() {
        assertThrows(IllegalArgumentException.class,
                () -> OracleJdbcUrl.normalize(" ", null));
    }

    @Test
    void debeRechazarAliasInvalido() {
        assertThrows(IllegalArgumentException.class,
                () -> OracleJdbcUrl.normalize("alias invalido!", null));
    }
}