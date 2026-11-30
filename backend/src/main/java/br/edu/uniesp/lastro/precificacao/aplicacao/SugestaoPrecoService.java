package br.edu.uniesp.lastro.precificacao.aplicacao;

import br.edu.uniesp.lastro.precificacao.dominio.MargemSugestao;
import br.edu.uniesp.lastro.precificacao.infraestrutura.HistoricoPrecoRepository;
import br.edu.uniesp.lastro.precificacao.infraestrutura.UltimoPrecoApresentacao;
import br.edu.uniesp.lastro.produto.aplicacao.ProdutoService;
import br.edu.uniesp.lastro.produto.dominio.Produto;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SugestaoPrecoService {

    private final ProdutoService produtoService;
    private final HistoricoPrecoRepository historicos;
    private final MargemSugestao margem;

    public SugestaoPrecoService(
            ProdutoService produtoService, HistoricoPrecoRepository historicos, MargemSugestao margem) {
        this.produtoService = produtoService;
        this.historicos = historicos;
        this.margem = margem;
    }

    @Transactional(readOnly = true)
    public SugestaoPreco sugerir(Long produtoId) {
        Produto produto = produtoService.buscar(produtoId);
        List<SugestaoApresentacao> apresentacoes = historicos.listarUltimosPrecosDoProduto(produtoId).stream()
                .map(ultimo -> new SugestaoApresentacao(
                        ultimo, margem.sugerirPrecoVenda(ultimo.preco()).orElse(null)))
                .toList();
        return new SugestaoPreco(produto, margem.percentual(), apresentacoes);
    }

    public record SugestaoApresentacao(UltimoPrecoApresentacao ultimoPreco, BigDecimal precoSugerido) {}

    public record SugestaoPreco(
            Produto produto, BigDecimal margemPercentual, List<SugestaoApresentacao> apresentacoes) {}
}
