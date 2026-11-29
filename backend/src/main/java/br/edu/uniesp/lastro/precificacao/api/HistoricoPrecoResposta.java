package br.edu.uniesp.lastro.precificacao.api;

import br.edu.uniesp.lastro.importacao.dominio.ModalidadePreco;
import br.edu.uniesp.lastro.precificacao.infraestrutura.HistoricoDetalhado;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record HistoricoPrecoResposta(
        Long id,
        Instant registradoEm,
        BigDecimal preco,
        UUID importacaoId,
        String nomeArquivo,
        Long fornecedorId,
        String fornecedorNome,
        Long apresentacaoId,
        String referencia,
        String descricao,
        String unidade,
        ModalidadePreco modalidadePreco,
        Long produtoId,
        String produtoNome) {

    static HistoricoPrecoResposta de(HistoricoDetalhado historico) {
        return new HistoricoPrecoResposta(
                historico.id(),
                historico.registradoEm(),
                historico.preco(),
                historico.importacaoId(),
                historico.nomeArquivo(),
                historico.fornecedorId(),
                historico.fornecedorNome(),
                historico.apresentacaoId(),
                historico.referencia(),
                historico.descricao(),
                historico.unidade(),
                historico.modalidadePreco(),
                historico.produtoId(),
                historico.produtoNome());
    }
}
