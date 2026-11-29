package br.edu.uniesp.lastro.precificacao.aplicacao;

import br.edu.uniesp.lastro.compartilhado.erro.ConflitoException;
import br.edu.uniesp.lastro.compartilhado.erro.RecursoNaoEncontradoException;
import br.edu.uniesp.lastro.compartilhado.notificacao.MensagemErro;
import br.edu.uniesp.lastro.fornecedor.aplicacao.FornecedorService;
import br.edu.uniesp.lastro.importacao.aplicacao.ImportacaoComFornecedor;
import br.edu.uniesp.lastro.importacao.dominio.Importacao;
import br.edu.uniesp.lastro.importacao.dominio.ItemImportado;
import br.edu.uniesp.lastro.importacao.dominio.SituacaoItem;
import br.edu.uniesp.lastro.importacao.dominio.StatusImportacao;
import br.edu.uniesp.lastro.importacao.dominio.VinculoProduto;
import br.edu.uniesp.lastro.importacao.infraestrutura.ImportacaoRepository;
import br.edu.uniesp.lastro.importacao.infraestrutura.VinculoProdutoRepository;
import br.edu.uniesp.lastro.precificacao.dominio.Classificacao;
import br.edu.uniesp.lastro.precificacao.dominio.MargemSugestao;
import br.edu.uniesp.lastro.precificacao.infraestrutura.AusenciaComApresentacao;
import br.edu.uniesp.lastro.precificacao.infraestrutura.AusenciaItemRepository;
import br.edu.uniesp.lastro.precificacao.infraestrutura.ComparacaoComItem;
import br.edu.uniesp.lastro.precificacao.infraestrutura.ComparacaoPrecoRepository;
import br.edu.uniesp.lastro.produto.aplicacao.ProdutoService;
import br.edu.uniesp.lastro.produto.dominio.Produto;
import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultaComparacaoService {

    private static final Set<StatusImportacao> CONCLUIDAS =
            EnumSet.of(StatusImportacao.CONCLUIDA, StatusImportacao.CONCLUIDA_COM_PENDENCIAS);
    private static final String SEM_PRODUTO = "Item sem produto associado";

    private final ImportacaoRepository importacoes;
    private final ComparacaoPrecoRepository comparacoes;
    private final AusenciaItemRepository ausencias;
    private final VinculoProdutoRepository vinculos;
    private final FornecedorService fornecedorService;
    private final ProdutoService produtoService;
    private final MargemSugestao margem;

    public ConsultaComparacaoService(
            ImportacaoRepository importacoes,
            ComparacaoPrecoRepository comparacoes,
            AusenciaItemRepository ausencias,
            VinculoProdutoRepository vinculos,
            FornecedorService fornecedorService,
            ProdutoService produtoService,
            MargemSugestao margem) {
        this.importacoes = importacoes;
        this.comparacoes = comparacoes;
        this.ausencias = ausencias;
        this.vinculos = vinculos;
        this.fornecedorService = fornecedorService;
        this.produtoService = produtoService;
        this.margem = margem;
    }

    @Transactional(readOnly = true)
    public ComparacaoImportacao consultar(UUID importacaoId, Classificacao filtro) {
        Importacao importacao = importacoes
                .findById(importacaoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Importação " + importacaoId + " não encontrada"));
        if (!CONCLUIDAS.contains(importacao.getStatus())) {
            throw new ConflitoException("status", "A comparação só existe depois que a importação é concluída");
        }
        List<ComparacaoComItem> todas = comparacoes.listarComItens(importacaoId);
        List<AusenciaComApresentacao> ausentes = ausencias.listarComApresentacoes(importacaoId);
        Map<Long, Produto> produtoPorApresentacao = produtosPorApresentacao(Stream.concat(
                        todas.stream().map(comparada -> comparada.item().getApresentacaoId()),
                        ausentes.stream().map(ausente -> ausente.apresentacao().getId()))
                .filter(Objects::nonNull)
                .distinct()
                .toList());
        List<ItemComparado> itens = todas.stream()
                .filter(comparada -> filtro == null || comparada.comparacao().getClassificacao() == filtro)
                .map(comparada -> {
                    Produto produto =
                            produtoPorApresentacao.get(comparada.item().getApresentacaoId());
                    return new ItemComparado(
                            comparada, produto, motivosPendencia(comparada), precoSugerido(comparada, produto));
                })
                .toList();
        String fornecedorNome =
                fornecedorService.buscar(importacao.getFornecedorId()).getNome();
        List<ItemAusente> itensAusentes = ausentes.stream()
                .map(ausente -> new ItemAusente(
                        ausente,
                        produtoPorApresentacao.get(ausente.apresentacao().getId())))
                .toList();
        return new ComparacaoImportacao(
                new ImportacaoComFornecedor(importacao, fornecedorNome),
                contar(todas),
                margem.percentual(),
                itens,
                itensAusentes);
    }

    private BigDecimal precoSugerido(ComparacaoComItem comparada, Produto produto) {
        if (produto == null || comparada.comparacao().getClassificacao() == Classificacao.PENDENTE) {
            return null;
        }
        return margem.sugerirPrecoVenda(comparada.comparacao().getPrecoAtual()).orElse(null);
    }

    private Map<Long, Produto> produtosPorApresentacao(List<Long> apresentacoes) {
        Map<Long, Long> produtoIdPorApresentacao = vinculos.findByApresentacaoIdInAndAtivoTrue(apresentacoes).stream()
                .collect(Collectors.toMap(VinculoProduto::getApresentacaoId, VinculoProduto::getProdutoId));
        Map<Long, Produto> produtos = produtoService.porId(produtoIdPorApresentacao.values());
        return produtoIdPorApresentacao.entrySet().stream()
                .filter(entrada -> produtos.containsKey(entrada.getValue()))
                .collect(Collectors.toMap(Map.Entry::getKey, entrada -> produtos.get(entrada.getValue())));
    }

    private static List<String> motivosPendencia(ComparacaoComItem comparada) {
        if (comparada.comparacao().getClassificacao() != Classificacao.PENDENTE) {
            return List.of();
        }
        ItemImportado item = comparada.item();
        List<String> motivos =
                item.getErros().stream().map(MensagemErro::mensagem).toList();
        if (motivos.isEmpty() && item.getSituacao() == SituacaoItem.PENDENTE_ASSOCIACAO) {
            return List.of(SEM_PRODUTO);
        }
        return motivos;
    }

    private static Map<Classificacao, Long> contar(List<ComparacaoComItem> comparadas) {
        Map<Classificacao, Long> totais = new EnumMap<>(Classificacao.class);
        for (Classificacao classificacao : Classificacao.values()) {
            totais.put(classificacao, 0L);
        }
        comparadas.forEach(comparada -> totais.merge(comparada.comparacao().getClassificacao(), 1L, Long::sum));
        return totais;
    }

    public record ItemComparado(
            ComparacaoComItem comparada, Produto produto, List<String> motivosPendencia, BigDecimal precoSugerido) {}

    public record ItemAusente(AusenciaComApresentacao ausente, Produto produto) {}

    public record ComparacaoImportacao(
            ImportacaoComFornecedor importacao,
            Map<Classificacao, Long> totais,
            BigDecimal margemPercentual,
            List<ItemComparado> itens,
            List<ItemAusente> ausentes) {}
}
