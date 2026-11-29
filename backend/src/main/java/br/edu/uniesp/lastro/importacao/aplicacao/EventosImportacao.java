package br.edu.uniesp.lastro.importacao.aplicacao;

import br.edu.uniesp.lastro.compartilhado.log.RastroImportacao;
import br.edu.uniesp.lastro.importacao.dominio.Importacao;
import br.edu.uniesp.lastro.importacao.dominio.MotivoFalha;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

final class EventosImportacao {

    private static final Logger LOG = LoggerFactory.getLogger(EventosImportacao.class);

    private EventosImportacao() {}

    static void iniciada(Importacao importacao) {
        LOG.info(
                "IMPORTACAO_INICIADA importacaoId={} fornecedorId={} arquivo=\"{}\" tamanhoBytes={} hash={}",
                importacao.getId(),
                importacao.getFornecedorId(),
                semQuebraDeLinha(importacao.getNomeArquivo()),
                importacao.getTamanhoBytes(),
                importacao.getHashSha256());
    }

    static void duplicada(Importacao original) {
        try (MDC.MDCCloseable rastro = RastroImportacao.abrir(original.getId())) {
            LOG.warn(
                    "IMPORTACAO_DUPLICADA importacaoOriginal={} fornecedorId={} hash={}",
                    original.getId(),
                    original.getFornecedorId(),
                    original.getHashSha256());
        }
    }

    static void extracaoConcluida(Importacao importacao, long validos, long pendentes, long invalidos, long duracaoMs) {
        LOG.info(
                "EXTRACAO_CONCLUIDA importacaoId={} totalItens={} validos={} pendentes={} invalidos={} duracaoMs={}",
                importacao.getId(),
                importacao.getTotalItens(),
                validos,
                pendentes,
                invalidos,
                duracaoMs);
    }

    static void concluida(Importacao importacao, int precosGravados, long aumentos, long reducoes, long novos) {
        LOG.info(
                "IMPORTACAO_CONCLUIDA importacaoId={} status={} precosGravados={} aumentos={} reducoes={} novos={}",
                importacao.getId(),
                importacao.getStatus(),
                precosGravados,
                aumentos,
                reducoes,
                novos);
    }

    static void falhou(Importacao importacao, MotivoFalha motivo, String mensagem) {
        LOG.error(
                "IMPORTACAO_FALHOU importacaoId={} motivo={} mensagem=\"{}\"",
                importacao.getId(),
                motivo,
                semQuebraDeLinha(mensagem));
    }

    static void falhouPorErroInterno(Importacao importacao, RuntimeException erro) {
        LOG.error(
                "IMPORTACAO_FALHOU importacaoId={} motivo={} mensagem=\"{}\"",
                importacao.getId(),
                MotivoFalha.ERRO_INTERNO,
                semQuebraDeLinha(String.valueOf(erro.getMessage())),
                erro);
    }

    static void descartada(Importacao importacao) {
        LOG.info("IMPORTACAO_DESCARTADA importacaoId={}", importacao.getId());
    }

    private static String semQuebraDeLinha(String texto) {
        return texto.replaceAll("\\p{Cntrl}", " ");
    }
}
