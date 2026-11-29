package br.edu.uniesp.lastro.precificacao.api;

import br.edu.uniesp.lastro.importacao.dominio.ModalidadePreco;
import br.edu.uniesp.lastro.precificacao.aplicacao.SugestaoPrecoService.SugestaoApresentacao;
import br.edu.uniesp.lastro.precificacao.aplicacao.SugestaoPrecoService.SugestaoPreco;
import br.edu.uniesp.lastro.precificacao.infraestrutura.UltimoPrecoApresentacao;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record SugestaoPrecoResposta(
        Long produtoId,
        String produtoNome,
        BigDecimal precoVendaAtual,
        BigDecimal margemPercentual,
        List<ApresentacaoResposta> apresentacoes) {

    static SugestaoPrecoResposta de(SugestaoPreco sugestao) {
        return new SugestaoPrecoResposta(
                sugestao.produto().getId(),
                sugestao.produto().getNome(),
                sugestao.produto().getPrecoVenda(),
                sugestao.margemPercentual(),
                sugestao.apresentacoes().stream().map(ApresentacaoResposta::de).toList());
    }

    public record ApresentacaoResposta(
            Long apresentacaoId,
            Long fornecedorId,
            String fornecedorNome,
            String referencia,
            String descricao,
            String unidade,
            ModalidadePreco modalidadePreco,
            BigDecimal ultimoPrecoCompra,
            Instant registradoEm,
            UUID importacaoId,
            BigDecimal precoSugerido) {

        static ApresentacaoResposta de(SugestaoApresentacao sugestao) {
            UltimoPrecoApresentacao ultimo = sugestao.ultimoPreco();
            return new ApresentacaoResposta(
                    ultimo.apresentacaoId(),
                    ultimo.fornecedorId(),
                    ultimo.fornecedorNome(),
                    ultimo.referencia(),
                    ultimo.descricao(),
                    ultimo.unidade(),
                    ultimo.modalidadePreco(),
                    ultimo.preco(),
                    ultimo.registradoEm(),
                    ultimo.importacaoId(),
                    sugestao.precoSugerido());
        }
    }
}
