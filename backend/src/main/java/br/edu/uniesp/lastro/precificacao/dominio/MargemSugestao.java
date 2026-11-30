package br.edu.uniesp.lastro.precificacao.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Optional;

public record MargemSugestao(BigDecimal percentual) {

    private static final BigDecimal CEM = BigDecimal.valueOf(100);

    public MargemSugestao {
        if (percentual == null || percentual.signum() < 0) {
            throw new IllegalArgumentException("A margem da sugestão de preço precisa ser zero ou positiva");
        }
    }

    public Optional<BigDecimal> sugerirPrecoVenda(BigDecimal precoCompra) {
        if (precoCompra == null || precoCompra.signum() <= 0) {
            return Optional.empty();
        }
        return Optional.of(precoCompra.multiply(CEM.add(percentual)).divide(CEM, 2, RoundingMode.HALF_UP));
    }
}
