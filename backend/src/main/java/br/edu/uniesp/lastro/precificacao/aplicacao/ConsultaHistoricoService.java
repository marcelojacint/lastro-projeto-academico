package br.edu.uniesp.lastro.precificacao.aplicacao;

import br.edu.uniesp.lastro.compartilhado.erro.DadosInvalidosException;
import br.edu.uniesp.lastro.compartilhado.erro.ErroCampo;
import br.edu.uniesp.lastro.precificacao.dominio.FiltroHistorico;
import br.edu.uniesp.lastro.precificacao.infraestrutura.HistoricoDetalhado;
import br.edu.uniesp.lastro.precificacao.infraestrutura.HistoricoPrecoRepository;
import br.edu.uniesp.lastro.produto.aplicacao.ProdutoService;
import br.edu.uniesp.lastro.produto.dominio.Produto;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultaHistoricoService {

    private static final int TAMANHO_PAGINA = 20;

    private final HistoricoPrecoRepository historicos;
    private final ProdutoService produtoService;

    public ConsultaHistoricoService(HistoricoPrecoRepository historicos, ProdutoService produtoService) {
        this.historicos = historicos;
        this.produtoService = produtoService;
    }

    @Transactional(readOnly = true)
    public SeriePrecos serie(Long produtoId) {
        Produto produto = produtoService.buscar(produtoId);
        return SeriePrecos.de(produto, historicos.listarDoProdutoEmOrdemCronologica(produtoId));
    }

    @Transactional(readOnly = true)
    public Page<HistoricoDetalhado> consultar(FiltroHistorico filtro, int pagina) {
        if (pagina < 0) {
            throw new DadosInvalidosException(List.of(new ErroCampo("page", "Página não pode ser negativa")));
        }
        return historicos.consultar(
                filtro.produtoId(),
                filtro.fornecedorId(),
                filtro.importacaoId(),
                PageRequest.of(pagina, TAMANHO_PAGINA));
    }
}
