package br.edu.uniesp.lastro.precificacao.dominio;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class MargemSugestaoTest {

    @ParameterizedTest
    @CsvSource({"30, 35, 45.50", "30, 32, 41.60", "30, 0.99, 1.29", "12.5, 35, 39.38", "0, 35, 35.00"})
    void deveAplicarAMargemSobreOPrecoDeCompraArredondandoEmCentavos(
            String percentual, String precoCompra, String esperado) {
        MargemSugestao margem = new MargemSugestao(new BigDecimal(percentual));

        assertThat(margem.sugerirPrecoVenda(new BigDecimal(precoCompra))).hasValue(new BigDecimal(esperado));
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"0", "0.00", "-1"})
    void naoDeveSugerirSemPrecoDeCompraPositivo(String precoCompra) {
        MargemSugestao margem = new MargemSugestao(new BigDecimal("30"));

        assertThat(margem.sugerirPrecoVenda(precoCompra == null ? null : new BigDecimal(precoCompra)))
                .isEmpty();
    }

    @Test
    void deveRecusarMargemNegativaOuAusente() {
        assertThatThrownBy(() -> new MargemSugestao(new BigDecimal("-0.01")))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new MargemSugestao(null)).isInstanceOf(IllegalArgumentException.class);
    }
}
