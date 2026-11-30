package br.edu.uniesp.lastro.precificacao.aplicacao;

import static org.assertj.core.api.Assertions.assertThat;

import br.edu.uniesp.lastro.importacao.dominio.ModalidadePreco;
import br.edu.uniesp.lastro.precificacao.aplicacao.SeriePrecos.ImportacaoDaSerie;
import br.edu.uniesp.lastro.precificacao.aplicacao.SeriePrecos.SerieApresentacao;
import br.edu.uniesp.lastro.precificacao.infraestrutura.HistoricoDetalhado;
import br.edu.uniesp.lastro.produto.dominio.DadosProduto;
import br.edu.uniesp.lastro.produto.dominio.Produto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class SeriePrecosTest {

    private static final Instant INICIO = Instant.parse("2026-11-20T10:00:00Z");
    private static final UUID PRIMEIRA = UUID.randomUUID();
    private static final UUID SEGUNDA = UUID.randomUUID();
    private static final UUID OUTRO_FORNECEDOR = UUID.randomUUID();

    private final Produto granola = Produto.cadastrar(
            new DadosProduto(null, "Granola", null, null, null, new BigDecimal("10"), null, null, null), INICIO);

    @Test
    void deveAlinharOsPrecosDeCadaApresentacaoAsImportacoesEmOrdemDeData() {
        SeriePrecos serie = SeriePrecos.de(
                granola,
                List.of(
                        registro(PRIMEIRA, 0, 1L, "Natural Sul", ModalidadePreco.UNITARIO, "40"),
                        registro(PRIMEIRA, 0, 2L, "Natural Sul", ModalidadePreco.FARDO, "38"),
                        registro(SEGUNDA, 1, 1L, "Natural Sul", ModalidadePreco.UNITARIO, "42"),
                        registro(SEGUNDA, 1, 2L, "Natural Sul", ModalidadePreco.FARDO, "39"),
                        registro(OUTRO_FORNECEDOR, 2, 3L, "Grão Bom", ModalidadePreco.UNITARIO, "41")));

        assertThat(serie.importacoes())
                .extracting(ImportacaoDaSerie::importacaoId)
                .containsExactly(PRIMEIRA, SEGUNDA, OUTRO_FORNECEDOR);
        assertThat(serie.series())
                .extracting(item -> item.apresentacao().apresentacaoId())
                .containsExactly(3L, 1L, 2L);
        assertThat(serie.series())
                .extracting(SerieApresentacao::precos)
                .containsExactly(precos(null, null, "41"), precos("40", "42", null), precos("38", "39", null));
    }

    @Test
    void deveDevolverSerieVaziaQuandoNaoHaPreco() {
        SeriePrecos serie = SeriePrecos.de(granola, List.of());

        assertThat(serie.importacoes()).isEmpty();
        assertThat(serie.series()).isEmpty();
        assertThat(serie.produto()).isSameAs(granola);
    }

    private static HistoricoDetalhado registro(
            UUID importacaoId,
            int ordem,
            Long apresentacaoId,
            String fornecedor,
            ModalidadePreco modalidade,
            String preco) {
        return new HistoricoDetalhado(
                apresentacaoId * 100 + ordem,
                INICIO.plusSeconds(ordem * 60L),
                new BigDecimal(preco),
                importacaoId,
                "tabela-" + ordem + ".pdf",
                (long) fornecedor.length(),
                fornecedor,
                apresentacaoId,
                "5001",
                "GRANOLA",
                "KG",
                modalidade,
                1L,
                "Granola");
    }

    private static List<BigDecimal> precos(String... valores) {
        return Arrays.stream(valores)
                .map(valor -> valor == null ? null : new BigDecimal(valor))
                .toList();
    }
}
