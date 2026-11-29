package br.edu.uniesp.lastro.importacao.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.uniesp.lastro.TestcontainersConfiguration;
import br.edu.uniesp.lastro.importacao.PdfDeTeste;
import com.jayway.jsonpath.JsonPath;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@ExtendWith(OutputCaptureExtension.class)
class LogImportacaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveRegistrarFalhaDeLayoutComOMotivo(CapturedOutput saida) throws Exception {
        Integer fornecedorId = cadastrarFornecedor("TABELA_REFERENCIA");

        String id = JsonPath.read(
                enviar(fornecedorId, "Fornecedor_2.pdf", PdfDeTeste.recurso("Fornecedor_2.pdf"))
                        .andExpect(status().isUnprocessableContent())
                        .andReturn()
                        .getResponse()
                        .getContentAsString(),
                "$.importacaoId");

        assertThat(linhasDa(saida, id))
                .anySatisfy(linha -> assertThat(linha)
                        .contains("INFO ")
                        .contains("IMPORTACAO_INICIADA importacaoId=" + id + " fornecedorId=" + fornecedorId)
                        .contains("arquivo=\"Fornecedor_2.pdf\""))
                .anySatisfy(linha -> assertThat(linha)
                        .contains("ERROR")
                        .contains("IMPORTACAO_FALHOU importacaoId=" + id + " motivo=LAYOUT_NAO_RECONHECIDO")
                        .contains("mensagem=\"Cabeçalho do layout TABELA_REFERENCIA não encontrado\""));
    }

    @Test
    void deveRastrearDoEnvioAteAConclusaoComContagemDaComparacao(CapturedOutput saida) throws Exception {
        String produto = "PRODUTO LOG " + sufixo();
        cadastrarProduto(produto);
        Integer fornecedorId = cadastrarFornecedor("TABELA_REFERENCIA");
        String primeira =
                importar(fornecedorId, "7001 " + produto + " UN 40 38", "7002 SEM VINCULO " + sufixo() + " UN 5 x");
        concluir(primeira);
        String segunda = importar(fornecedorId, "7001 " + produto + " UN 42 38");

        concluir(segunda);

        assertThat(linhasDa(saida, primeira))
                .anySatisfy(linha -> assertThat(linha).contains("IMPORTACAO_INICIADA importacaoId=" + primeira))
                .anySatisfy(linha -> assertThat(linha)
                        .contains("EXTRACAO_CONCLUIDA importacaoId=" + primeira
                                + " totalItens=4 validos=2 pendentes=1 invalidos=1 duracaoMs="))
                .anySatisfy(linha -> assertThat(linha)
                        .contains("IMPORTACAO_CONCLUIDA importacaoId=" + primeira
                                + " status=CONCLUIDA_COM_PENDENCIAS precosGravados=2 aumentos=0 reducoes=0 novos=2"));
        assertThat(linhasDa(saida, segunda))
                .anySatisfy(linha -> assertThat(linha)
                        .contains("IMPORTACAO_CONCLUIDA importacaoId=" + segunda
                                + " status=CONCLUIDA precosGravados=2 aumentos=1 reducoes=0 novos=0"));
    }

    @Test
    void deveRegistrarReenvioDuplicadoNoRastroDaImportacaoOriginal(CapturedOutput saida) throws Exception {
        Integer fornecedorId = cadastrarFornecedor("TABELA_REFERENCIA");
        byte[] pdf = PdfDeTeste.tabelaReferenciaUnica();
        String original = idDe(enviar(fornecedorId, "tabela.pdf", pdf).andExpect(status().isCreated()));

        enviar(fornecedorId, "tabela.pdf", pdf).andExpect(status().isConflict());

        assertThat(linhasDa(saida, original))
                .anySatisfy(linha -> assertThat(linha)
                        .contains("WARN ")
                        .contains("IMPORTACAO_DUPLICADA importacaoOriginal=" + original + " fornecedorId="
                                + fornecedorId + " hash="));
    }

    @Test
    void deveRegistrarDescarte(CapturedOutput saida) throws Exception {
        Integer fornecedorId = cadastrarFornecedor("TABELA_REFERENCIA");
        String id = idDe(enviar(fornecedorId, "tabela.pdf", PdfDeTeste.tabelaReferenciaUnica()));

        mockMvc.perform(post("/api/importacoes/{id}/descartar", id)).andExpect(status().isOk());

        assertThat(linhasDa(saida, id))
                .anySatisfy(linha ->
                        assertThat(linha).contains("INFO ").contains("IMPORTACAO_DESCARTADA importacaoId=" + id));
    }

    @Test
    void deveMarcarComOIdDaImportacaoTodaLinhaQueCitaAImportacao(CapturedOutput saida) throws Exception {
        Integer fornecedorId = cadastrarFornecedor("TABELA_REFERENCIA");
        String id = idDe(enviar(fornecedorId, "tabela.pdf", PdfDeTeste.tabelaReferenciaUnica()));
        concluir(id);

        List<String> citamAImportacao = saida.getOut()
                .lines()
                .filter(linha -> linha.contains("importacaoId=" + id))
                .toList();

        assertThat(citamAImportacao)
                .hasSize(3)
                .allSatisfy(linha -> assertThat(linha)
                        .matches(
                                "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2} INFO  \\[importacao=" + id + "\\] .+ - .+"));
    }

    private static List<String> linhasDa(CapturedOutput saida, String id) {
        return saida.getOut()
                .lines()
                .filter(linha -> linha.contains("[importacao=" + id + "]"))
                .toList();
    }

    private String importar(Integer fornecedorId, String... linhas) throws Exception {
        String[] conteudo = new String[linhas.length + 1];
        conteudo[0] = PdfDeTeste.CABECALHO_REFERENCIA;
        System.arraycopy(linhas, 0, conteudo, 1, linhas.length);
        return idDe(enviar(fornecedorId, "tabela.pdf", PdfDeTeste.comLinhas(conteudo))
                .andExpect(status().isCreated()));
    }

    private void concluir(String id) throws Exception {
        mockMvc.perform(post("/api/importacoes/{id}/concluir", id)).andExpect(status().isOk());
    }

    private ResultActions enviar(Integer fornecedorId, String nomeArquivo, byte[] pdf) throws Exception {
        return mockMvc.perform(multipart("/api/importacoes")
                .file(new MockMultipartFile("arquivo", nomeArquivo, "application/pdf", pdf))
                .param("fornecedorId", fornecedorId.toString()));
    }

    private static String idDe(ResultActions resultado) throws Exception {
        return JsonPath.read(resultado.andReturn().getResponse().getContentAsString(), "$.id");
    }

    private static String sufixo() {
        return UUID.randomUUID().toString().substring(0, 8).toUpperCase(Locale.ROOT);
    }

    private void cadastrarProduto(String nome) throws Exception {
        mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"%s\",\"precoVenda\":10}".formatted(nome)))
                .andExpect(status().isCreated());
    }

    private Integer cadastrarFornecedor(String layout) throws Exception {
        String resposta = mockMvc.perform(post("/api/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Log %s\",\"layoutPdf\":\"%s\",\"ativo\":true}"
                                .formatted(UUID.randomUUID(), layout)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }
}
