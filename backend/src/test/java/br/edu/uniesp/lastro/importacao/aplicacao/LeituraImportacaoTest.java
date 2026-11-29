package br.edu.uniesp.lastro.importacao.aplicacao;

import static org.assertj.core.api.Assertions.assertThat;

import br.edu.uniesp.lastro.fornecedor.dominio.LayoutPdf;
import br.edu.uniesp.lastro.importacao.dominio.Importacao;
import br.edu.uniesp.lastro.importacao.dominio.MotivoFalha;
import br.edu.uniesp.lastro.importacao.dominio.StatusImportacao;
import br.edu.uniesp.lastro.importacao.infraestrutura.ExtratorTextoPdf;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;

@ExtendWith(OutputCaptureExtension.class)
class LeituraImportacaoTest {

    @Test
    void deveRegistrarFalhaPorErroInternoQuandoALeituraQuebraSemMotivoConhecido(CapturedOutput saida) {
        ExtratorTextoPdf extratorQuebrado = new ExtratorTextoPdf() {
            @Override
            public List<String> extrairLinhas(byte[] conteudo) {
                throw new IllegalStateException("Fonte do PDF corrompida");
            }
        };
        LeituraImportacao leitura = new LeituraImportacao(extratorQuebrado, null, null, null);
        Importacao importacao = Importacao.receber(1L, "tabela.pdf", "abc123", 10, Instant.now());

        leitura.ler(importacao, LayoutPdf.TABELA_REFERENCIA, new byte[0]);

        assertThat(importacao.getStatus()).isEqualTo(StatusImportacao.FALHOU);
        assertThat(importacao.getMotivoFalha()).isEqualTo(MotivoFalha.ERRO_INTERNO);
        assertThat(saida.getOut())
                .contains("IMPORTACAO_FALHOU")
                .contains("motivo=ERRO_INTERNO mensagem=\"Fonte do PDF corrompida\"")
                .contains("IllegalStateException");
    }
}
