package br.edu.uniesp.lastro.precificacao.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.uniesp.lastro.TestcontainersConfiguration;
import br.edu.uniesp.lastro.importacao.PdfDeTeste;
import com.jayway.jsonpath.JsonPath;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class SugestaoPrecoTest {

    private static final String SUGESTAO = "/api/produtos/{id}/sugestao-preco";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveSugerirPrecoDeVendaPorApresentacaoAPartirDoUltimoPrecoValido() throws Exception {
        String nome = "Hibisco " + sufixo();
        Integer produtoId = cadastrarProduto(nome, "50.00");
        Integer fornecedorId = cadastrarFornecedor();
        concluir(importar(fornecedorId, linha("8001", nome, "33 30")));
        String ultima = importar(fornecedorId, linha("8001", nome, "35 30"));
        concluir(ultima);

        mockMvc.perform(get(SUGESTAO, produtoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.produtoId").value(produtoId))
                .andExpect(jsonPath("$.produtoNome").value(nome))
                .andExpect(jsonPath("$.precoVendaAtual").value(50.00))
                .andExpect(jsonPath("$.margemPercentual").value(30))
                .andExpect(jsonPath("$.apresentacoes", hasSize(2)))
                .andExpect(jsonPath("$.apresentacoes[*].modalidadePreco").value(contains("FARDO", "UNITARIO")))
                .andExpect(jsonPath("$.apresentacoes[*].ultimoPrecoCompra").value(contains(30.00, 35.00)))
                .andExpect(jsonPath("$.apresentacoes[*].precoSugerido").value(contains(39.00, 45.50)))
                .andExpect(jsonPath("$.apresentacoes[*].importacaoId").value(contains(ultima, ultima)))
                .andExpect(jsonPath("$.apresentacoes[1].referencia").value("8001"))
                .andExpect(jsonPath("$.apresentacoes[1].unidade").value("KG"))
                .andExpect(jsonPath("$.apresentacoes[1].fornecedorId").value(fornecedorId));
    }

    @Test
    void naoDeveAlterarOCadastroDoProdutoAoSugerir() throws Exception {
        String nome = "Camomila " + sufixo();
        Integer produtoId = cadastrarProduto(nome, "65.00");
        concluir(importar(cadastrarFornecedor(), linha("8101", nome, "40 38")));
        String antes = produto(produtoId);

        mockMvc.perform(get(SUGESTAO, produtoId)).andExpect(status().isOk());
        mockMvc.perform(get(SUGESTAO, produtoId)).andExpect(status().isOk());

        assertThat(produto(produtoId)).isEqualTo(antes);
        assertThat(JsonPath.<Double>read(antes, "$.precoVenda")).isEqualTo(65.00);
    }

    @Test
    void deveResponderSemApresentacoesQuandoProdutoNaoTemPrecoRegistrado() throws Exception {
        Integer produtoId = cadastrarProduto("Alecrim " + sufixo(), "35.00");

        mockMvc.perform(get(SUGESTAO, produtoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.margemPercentual").value(30))
                .andExpect(jsonPath("$.apresentacoes", hasSize(0)));
    }

    @Test
    void deveResponderNaoEncontradoParaProdutoInexistente() throws Exception {
        mockMvc.perform(get(SUGESTAO, Long.MAX_VALUE)).andExpect(status().isNotFound());
    }

    private String produto(Integer produtoId) throws Exception {
        return mockMvc.perform(get("/api/produtos/{id}", produtoId))
                .andExpect(status().isOk())
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private void concluir(String importacaoId) throws Exception {
        mockMvc.perform(post("/api/importacoes/{id}/concluir", importacaoId)).andExpect(status().isOk());
    }

    private String importar(Integer fornecedorId, String... linhas) throws Exception {
        String[] conteudo = Stream.concat(Stream.of(PdfDeTeste.CABECALHO_REFERENCIA), Stream.of(linhas))
                .toArray(String[]::new);
        String resposta = mockMvc.perform(multipart("/api/importacoes")
                        .file(new MockMultipartFile(
                                "arquivo", "tabela.pdf", "application/pdf", PdfDeTeste.comLinhas(conteudo)))
                        .param("fornecedorId", fornecedorId.toString()))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    private Integer cadastrarProduto(String nome, String precoVenda) throws Exception {
        String resposta = mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"%s\",\"precoVenda\":%s}".formatted(nome, precoVenda)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    private Integer cadastrarFornecedor() throws Exception {
        String resposta = mockMvc.perform(post("/api/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"Sugestao %s\",\"layoutPdf\":\"TABELA_REFERENCIA\",\"ativo\":true}"
                                .formatted(UUID.randomUUID())))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    private static String linha(String referencia, String descricao, String precos) {
        return referencia + " " + descricao.toUpperCase(Locale.ROOT) + " KG " + precos;
    }

    private static String sufixo() {
        return UUID.randomUUID().toString().substring(0, 8);
    }
}
