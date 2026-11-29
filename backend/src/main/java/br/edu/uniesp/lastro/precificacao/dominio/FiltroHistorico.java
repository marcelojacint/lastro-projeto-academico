package br.edu.uniesp.lastro.precificacao.dominio;

import java.util.UUID;

public record FiltroHistorico(Long produtoId, Long fornecedorId, UUID importacaoId) {}
