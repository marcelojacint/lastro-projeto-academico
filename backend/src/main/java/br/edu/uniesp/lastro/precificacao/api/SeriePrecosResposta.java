package br.edu.uniesp.lastro.precificacao.api;

import br.edu.uniesp.lastro.importacao.dominio.ModalidadePreco;
import br.edu.uniesp.lastro.precificacao.aplicacao.SeriePrecos;
import br.edu.uniesp.lastro.precificacao.aplicacao.SeriePrecos.ImportacaoDaSerie;
import br.edu.uniesp.lastro.precificacao.aplicacao.SeriePrecos.SerieApresentacao;
import br.edu.uniesp.lastro.precificacao.infraestrutura.HistoricoDetalhado;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SeriePrecosResposta(
        Long produtoId, String produtoNome, List<ImportacaoResposta> importacoes, List<SerieResposta> series) {

    static SeriePrecosResposta de(SeriePrecos serie) {
        return new SeriePrecosResposta(
                serie.produto().getId(),
                serie.produto().getNome(),
                serie.importacoes().stream().map(ImportacaoResposta::de).toList(),
                serie.series().stream().map(SerieResposta::de).toList());
    }

    public record ImportacaoResposta(
            UUID importacaoId, String nomeArquivo, String fornecedorNome, Instant registradoEm) {

        static ImportacaoResposta de(ImportacaoDaSerie importacao) {
            return new ImportacaoResposta(
                    importacao.importacaoId(),
                    importacao.nomeArquivo(),
                    importacao.fornecedorNome(),
                    importacao.registradoEm());
        }
    }

    public record SerieResposta(
            Long apresentacaoId,
            Long fornecedorId,
            String fornecedorNome,
            String referencia,
            String descricao,
            String unidade,
            ModalidadePreco modalidadePreco,
            List<BigDecimal> precos) {

        static SerieResposta de(SerieApresentacao serie) {
            HistoricoDetalhado apresentacao = serie.apresentacao();
            return new SerieResposta(
                    apresentacao.apresentacaoId(),
                    apresentacao.fornecedorId(),
                    apresentacao.fornecedorNome(),
                    apresentacao.referencia(),
                    apresentacao.descricao(),
                    apresentacao.unidade(),
                    apresentacao.modalidadePreco(),
                    serie.precos());
        }
    }
}
