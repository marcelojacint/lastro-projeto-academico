package br.edu.uniesp.lastro.precificacao.infraestrutura;

import br.edu.uniesp.lastro.importacao.dominio.ModalidadePreco;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record UltimoPrecoApresentacao(
        Long apresentacaoId,
        Long fornecedorId,
        String fornecedorNome,
        String referencia,
        String descricao,
        String unidade,
        ModalidadePreco modalidadePreco,
        BigDecimal preco,
        Instant registradoEm,
        UUID importacaoId) {}
