package br.edu.uniesp.lastro.precificacao.aplicacao;

import br.edu.uniesp.lastro.precificacao.infraestrutura.HistoricoDetalhado;
import br.edu.uniesp.lastro.produto.dominio.Produto;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public record SeriePrecos(Produto produto, List<ImportacaoDaSerie> importacoes, List<SerieApresentacao> series) {

    private static final Comparator<SerieApresentacao> ORDEM_DAS_SERIES = Comparator.comparing(
                    (SerieApresentacao serie) -> serie.apresentacao().fornecedorNome(), String.CASE_INSENSITIVE_ORDER)
            .thenComparing(serie -> serie.apresentacao().descricao(), String.CASE_INSENSITIVE_ORDER)
            .thenComparing(serie -> serie.apresentacao().modalidadePreco());

    public static SeriePrecos de(Produto produto, List<HistoricoDetalhado> registrosEmOrdemCronologica) {
        List<ImportacaoDaSerie> importacoes = new ArrayList<>();
        Map<UUID, Integer> posicaoDaImportacao = new HashMap<>();
        Map<Long, List<HistoricoDetalhado>> registrosPorApresentacao = new LinkedHashMap<>();
        for (HistoricoDetalhado registro : registrosEmOrdemCronologica) {
            posicaoDaImportacao.computeIfAbsent(registro.importacaoId(), importacaoId -> {
                importacoes.add(new ImportacaoDaSerie(
                        importacaoId, registro.nomeArquivo(), registro.fornecedorNome(), registro.registradoEm()));
                return importacoes.size() - 1;
            });
            registrosPorApresentacao
                    .computeIfAbsent(registro.apresentacaoId(), apresentacaoId -> new ArrayList<>())
                    .add(registro);
        }
        List<SerieApresentacao> series = registrosPorApresentacao.values().stream()
                .map(registros -> {
                    BigDecimal[] precos = new BigDecimal[importacoes.size()];
                    registros.forEach(
                            registro -> precos[posicaoDaImportacao.get(registro.importacaoId())] = registro.preco());
                    return new SerieApresentacao(registros.getFirst(), Arrays.asList(precos));
                })
                .sorted(ORDEM_DAS_SERIES)
                .toList();
        return new SeriePrecos(produto, List.copyOf(importacoes), series);
    }

    public record ImportacaoDaSerie(
            UUID importacaoId, String nomeArquivo, String fornecedorNome, Instant registradoEm) {}

    public record SerieApresentacao(HistoricoDetalhado apresentacao, List<BigDecimal> precos) {}
}
