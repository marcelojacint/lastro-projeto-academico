package br.edu.uniesp.lastro.precificacao.infraestrutura;

import br.edu.uniesp.lastro.importacao.dominio.ModalidadePreco;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record HistoricoDetalhado(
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
        String produtoNome) {}
