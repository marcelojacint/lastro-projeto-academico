package br.edu.uniesp.lastro.importacao.aplicacao;

import br.edu.uniesp.lastro.fornecedor.dominio.LayoutPdf;
import br.edu.uniesp.lastro.importacao.dominio.CatalogoProdutos;
import br.edu.uniesp.lastro.importacao.dominio.FalhaLeituraException;
import br.edu.uniesp.lastro.importacao.dominio.Importacao;
import br.edu.uniesp.lastro.importacao.dominio.ItemExtraido;
import br.edu.uniesp.lastro.importacao.dominio.ItemImportado;
import br.edu.uniesp.lastro.importacao.dominio.LeitoresPdf;
import br.edu.uniesp.lastro.importacao.dominio.MotivoFalha;
import br.edu.uniesp.lastro.importacao.dominio.SituacaoItem;
import br.edu.uniesp.lastro.importacao.infraestrutura.ExtratorTextoPdf;
import br.edu.uniesp.lastro.importacao.infraestrutura.ItemImportadoRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class LeituraImportacao {

    private final ExtratorTextoPdf extrator;
    private final ResolucaoApresentacao resolucao;
    private final ItemImportadoRepository itens;
    private final AssociacaoProdutos associacao;

    public LeituraImportacao(
            ExtratorTextoPdf extrator,
            ResolucaoApresentacao resolucao,
            ItemImportadoRepository itens,
            AssociacaoProdutos associacao) {
        this.extrator = extrator;
        this.resolucao = resolucao;
        this.itens = itens;
        this.associacao = associacao;
    }

    public void ler(Importacao importacao, LayoutPdf layout, byte[] conteudo) {
        long inicio = System.nanoTime();
        List<ItemExtraido> extraidos;
        try {
            extraidos = LeitoresPdf.para(layout).ler(extrator.extrairLinhas(conteudo));
        } catch (FalhaLeituraException falha) {
            importacao.falhar(falha.getMotivo());
            EventosImportacao.falhou(importacao, falha.getMotivo(), falha.getMessage());
            return;
        } catch (RuntimeException erro) {
            importacao.falhar(MotivoFalha.ERRO_INTERNO);
            EventosImportacao.falhouPorErroInterno(importacao, erro);
            return;
        }
        List<ItemImportado> registrados = registrar(importacao, layout, extraidos);
        Map<SituacaoItem, Long> porSituacao = registrados.stream()
                .collect(Collectors.groupingBy(
                        ItemImportado::getSituacao, () -> new EnumMap<>(SituacaoItem.class), Collectors.counting()));
        long validos = porSituacao.getOrDefault(SituacaoItem.VALIDO, 0L);
        importacao.iniciarConferencia(registrados.size(), (int) validos);
        EventosImportacao.extracaoConcluida(
                importacao,
                validos,
                porSituacao.getOrDefault(SituacaoItem.PENDENTE_ASSOCIACAO, 0L),
                porSituacao.getOrDefault(SituacaoItem.INVALIDO, 0L),
                Duration.ofNanos(System.nanoTime() - inicio).toMillis());
    }

    private List<ItemImportado> registrar(Importacao importacao, LayoutPdf layout, List<ItemExtraido> extraidos) {
        Instant agora = Instant.now();
        CatalogoProdutos catalogo = associacao.carregarCatalogo();
        List<ItemImportado> registrados = extraidos.stream()
                .map(item -> {
                    Long apresentacaoId = resolucao.resolver(importacao.getFornecedorId(), item, agora);
                    boolean associada = associacao.associar(apresentacaoId, item.descricao(), catalogo, agora);
                    return ItemImportado.registrarValidando(
                            importacao.getId(), item, layout, apresentacaoId, associada);
                })
                .toList();
        itens.saveAll(registrados);
        return registrados;
    }
}
