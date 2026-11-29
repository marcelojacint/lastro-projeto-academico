package br.edu.uniesp.lastro.importacao.infraestrutura;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class PdfsDaDemonstracaoTest {

    private static final Path PASTA_DA_DEMONSTRACAO = Path.of("..", "docs", "pdfs");

    private final ExtratorTextoPdf extrator = new ExtratorTextoPdf();

    @Test
    void deveLerASegundaTabelaComAumentoReducaoPrecoZeroEItemNovo() throws IOException {
        assertThat(extrator.extrairLinhas(pdfDaDemonstracao("Fornecedor_1_v2.pdf")))
                .containsExactly(
                        "Ref. Interna Produto Unidade Preço KG Preço Fardo",
                        "1076 ACUCAR DE COCO KG 35 32",
                        "1077 DOCANTE STEVIA COLOR ANDINA 40G UN 74 0",
                        "1078 CHA DE HIBISCO 100G UN 20 18");
    }

    @Test
    void deveLerATerceiraTabelaSemALinha1077() throws IOException {
        assertThat(extrator.extrairLinhas(pdfDaDemonstracao("Fornecedor_1_v3.pdf")))
                .containsExactly(
                        "Ref. Interna Produto Unidade Preço KG Preço Fardo",
                        "1076 ACUCAR DE COCO KG 35 32",
                        "1078 CHA DE HIBISCO 100G UN 20 18");
    }

    private static byte[] pdfDaDemonstracao(String nome) throws IOException {
        return Files.readAllBytes(PASTA_DA_DEMONSTRACAO.resolve(nome));
    }
}
