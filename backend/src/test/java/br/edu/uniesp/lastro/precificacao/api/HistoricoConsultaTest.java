package br.edu.uniesp.lastro.precificacao.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import br.edu.uniesp.lastro.TestcontainersConfiguration;
import br.edu.uniesp.lastro.importacao.PdfDeTeste;
import com.jayway.jsonpath.JsonPath;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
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
class HistoricoConsultaTest {

    private static final String HISTORICO = "/api/historico";

    @Autowired
    private MockMvc mockMvc;

    private final String sufixo = UUID.randomUUID().toString().substring(0, 8);

    private String granola;
    private Integer granolaId;
    private String aveia;
    private Integer aveiaId;
    private Integer naturalSul;
    private Integer graoBom;
    private String primeiraNaturalSul;
    private String segundaNaturalSul;
    private String unicaGraoBom;

    @BeforeEach
    void prepararDuasImportacoesDeUmFornecedorEUmaDeOutro() throws Exception {
        granola = nomeUnico("Granola");
        granolaId = cadastrarProduto(granola);
        aveia = nomeUnico("Aveia");
        aveiaId = cadastrarProduto(aveia);
        naturalSul = cadastrarFornecedor("Natural Sul");
        graoBom = cadastrarFornecedor("Grao Bom");
        primeiraNaturalSul = importarEConcluir(
                naturalSul, "natural-1.pdf", linha("5001", granola, "40 38"), linha("5002", aveia, "10 9"));
        segundaNaturalSul = importarEConcluir(
                naturalSul, "natural-2.pdf", linha("5001", granola, "42 39"), linha("5002", aveia, "11 9"));
        unicaGraoBom = importarEConcluir(graoBom, "grao.pdf", linha("7001", granola, "41 37"));
    }

    @Test
    void deveFiltrarPorProdutoPeloVinculoEmTodosOsFornecedoresDaMaisRecenteParaAMaisAntiga() throws Exception {
        mockMvc.perform(get(HISTORICO).param("produtoId", granolaId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItens").value(6))
                .andExpect(jsonPath(
                        "$.itens[*].importacaoId",
                        contains(
                                unicaGraoBom,
                                unicaGraoBom,
                                segundaNaturalSul,
                                segundaNaturalSul,
                                primeiraNaturalSul,
                                primeiraNaturalSul)))
                .andExpect(jsonPath("$.itens[*].produtoId", everyItem(is(granolaId))))
                .andExpect(jsonPath("$.itens[*].produtoNome", everyItem(is(granola))))
                .andExpect(jsonPath(
                        "$.itens[*].fornecedorId",
                        contains(graoBom, graoBom, naturalSul, naturalSul, naturalSul, naturalSul)));
    }

    @Test
    void deveCombinarProdutoEFornecedor() throws Exception {
        mockMvc.perform(get(HISTORICO)
                        .param("produtoId", granolaId.toString())
                        .param("fornecedorId", naturalSul.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItens").value(4))
                .andExpect(jsonPath(
                        "$.itens[*].importacaoId",
                        contains(segundaNaturalSul, segundaNaturalSul, primeiraNaturalSul, primeiraNaturalSul)))
                .andExpect(jsonPath("$.itens[0:2].preco", containsInAnyOrder(42.0, 39.0)))
                .andExpect(jsonPath("$.itens[2:4].preco", containsInAnyOrder(40.0, 38.0)));
    }

    @Test
    void deveCombinarFornecedorEImportacao() throws Exception {
        mockMvc.perform(get(HISTORICO)
                        .param("fornecedorId", naturalSul.toString())
                        .param("importacaoId", primeiraNaturalSul))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItens").value(4))
                .andExpect(jsonPath("$.itens[*].importacaoId", everyItem(is(primeiraNaturalSul))))
                .andExpect(
                        jsonPath("$.itens[*].produtoId", containsInAnyOrder(granolaId, granolaId, aveiaId, aveiaId)));
    }

    @Test
    void deveCombinarOsTresFiltrosEDevolverOsDadosDaImportacaoDeOrigem() throws Exception {
        mockMvc.perform(get(HISTORICO)
                        .param("produtoId", aveiaId.toString())
                        .param("fornecedorId", naturalSul.toString())
                        .param("importacaoId", segundaNaturalSul))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItens").value(2))
                .andExpect(jsonPath("$.itens[*].importacaoId", everyItem(is(segundaNaturalSul))))
                .andExpect(jsonPath("$.itens[*].nomeArquivo", everyItem(is("natural-2.pdf"))))
                .andExpect(jsonPath("$.itens[*].fornecedorNome", everyItem(is(nomeFornecedor("Natural Sul")))))
                .andExpect(jsonPath("$.itens[*].referencia", everyItem(is("5002"))))
                .andExpect(jsonPath("$.itens[*].descricao", everyItem(is(aveia.toUpperCase(Locale.ROOT)))))
                .andExpect(jsonPath("$.itens[*].unidade", everyItem(is("KG"))))
                .andExpect(jsonPath("$.itens[*].modalidadePreco", containsInAnyOrder("UNITARIO", "FARDO")))
                .andExpect(jsonPath("$.itens[*].preco", containsInAnyOrder(11.0, 9.0)))
                .andExpect(jsonPath("$.itens[*].registradoEm", everyItem(is(registradoEmDe(segundaNaturalSul)))));
    }

    @Test
    void deveDevolverListaVaziaQuandoOsFiltrosNaoSeCruzam() throws Exception {
        mockMvc.perform(get(HISTORICO)
                        .param("fornecedorId", graoBom.toString())
                        .param("importacaoId", primeiraNaturalSul))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItens").value(0))
                .andExpect(jsonPath("$.itens", hasSize(0)));
    }

    @Test
    void devePaginarDeVinteEmVinte() throws Exception {
        Integer fornecedor = cadastrarFornecedor("Paginado");
        List<String> linhas = new ArrayList<>();
        for (int indice = 0; indice < 11; indice++) {
            String nome = nomeUnico("Item");
            cadastrarProduto(nome);
            linhas.add(linha(String.valueOf(6000 + indice), nome, "5 4"));
        }
        importarEConcluir(fornecedor, "paginado.pdf", linhas.toArray(String[]::new));

        mockMvc.perform(get(HISTORICO).param("fornecedorId", fornecedor.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(20)))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(20))
                .andExpect(jsonPath("$.totalItens").value(22))
                .andExpect(jsonPath("$.totalPaginas").value(2));
        mockMvc.perform(get(HISTORICO)
                        .param("fornecedorId", fornecedor.toString())
                        .param("page", "1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(2)))
                .andExpect(jsonPath("$.pagina").value(1));
    }

    @Test
    void deveRecusarPaginaNegativaEImportacaoComIdInvalido() throws Exception {
        mockMvc.perform(get(HISTORICO).param("page", "-1"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("page"));
        mockMvc.perform(get(HISTORICO).param("importacaoId", "nao-e-uuid"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("importacaoId"));
    }

    @Test
    void deveDevolverListaVaziaQuandoOsIdsDosFiltrosNaoExistem() throws Exception {
        mockMvc.perform(get(HISTORICO)
                        .param("produtoId", String.valueOf(Long.MAX_VALUE))
                        .param("fornecedorId", String.valueOf(Long.MAX_VALUE))
                        .param("importacaoId", UUID.randomUUID().toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItens").value(0))
                .andExpect(jsonPath("$.itens", hasSize(0)));
    }

    @Test
    void deveMostrarOsPrecosAntigosNoProdutoDoVinculoAtivoQuandoOVinculoETrocado() throws Exception {
        String granolaNova = nomeUnico("Granola nova");
        Integer granolaNovaId = cadastrarProduto(granolaNova);
        String terceira = importar(naturalSul, "natural-3.pdf", linha("5001", granola, "43 40"));
        List<Integer> itens = JsonPath.read(detalhe(terceira), "$.itens[*].id");
        for (Integer itemId : itens) {
            mockMvc.perform(post("/api/importacoes/{id}/itens/{itemId}/vinculo", terceira, itemId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"produtoId\":%d}".formatted(granolaNovaId)))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(get(HISTORICO)
                        .param("produtoId", granolaNovaId.toString())
                        .param("fornecedorId", naturalSul.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItens").value(4))
                .andExpect(jsonPath(
                        "$.itens[*].importacaoId",
                        contains(segundaNaturalSul, segundaNaturalSul, primeiraNaturalSul, primeiraNaturalSul)))
                .andExpect(jsonPath("$.itens[*].produtoNome", everyItem(is(granolaNova))));
        mockMvc.perform(get(HISTORICO)
                        .param("produtoId", granolaId.toString())
                        .param("fornecedorId", naturalSul.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalItens").value(0));
        mockMvc.perform(get(HISTORICO).param("produtoId", granolaId.toString()))
                .andExpect(jsonPath("$.itens[*].importacaoId", contains(unicaGraoBom, unicaGraoBom)));
    }

    @Test
    void deveMontarASerieDoProdutoComUmaLinhaPorApresentacaoAlinhadaAsImportacoes() throws Exception {
        String resposta = mockMvc.perform(get("/api/historico/serie").param("produtoId", granolaId.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.produtoId").value(granolaId))
                .andExpect(jsonPath("$.produtoNome").value(granola))
                .andExpect(jsonPath("$.importacoes[*].importacaoId")
                        .value(contains(primeiraNaturalSul, segundaNaturalSul, unicaGraoBom)))
                .andExpect(jsonPath("$.importacoes[*].nomeArquivo")
                        .value(contains("natural-1.pdf", "natural-2.pdf", "grao.pdf")))
                .andExpect(jsonPath("$.series[*].fornecedorNome")
                        .value(contains(
                                nomeFornecedor("Grao Bom"),
                                nomeFornecedor("Grao Bom"),
                                nomeFornecedor("Natural Sul"),
                                nomeFornecedor("Natural Sul"))))
                .andExpect(jsonPath("$.series[*].modalidadePreco")
                        .value(contains("UNITARIO", "FARDO", "UNITARIO", "FARDO")))
                .andExpect(jsonPath("$.series[0].referencia").value("7001"))
                .andReturn()
                .getResponse()
                .getContentAsString();

        List<List<Double>> precos = JsonPath.read(resposta, "$.series[*].precos");
        assertThat(precos)
                .containsExactly(
                        Arrays.asList(null, null, 41.0),
                        Arrays.asList(null, null, 37.0),
                        Arrays.asList(40.0, 42.0, null),
                        Arrays.asList(38.0, 39.0, null));
    }

    @Test
    void deveDevolverSerieVaziaParaProdutoSemPrecoRegistrado() throws Exception {
        Integer semPreco = cadastrarProduto(nomeUnico("Linhaça"));

        mockMvc.perform(get("/api/historico/serie").param("produtoId", semPreco.toString()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.importacoes", hasSize(0)))
                .andExpect(jsonPath("$.series", hasSize(0)));
    }

    @Test
    void deveRecusarSerieSemProdutoOuComProdutoInexistente() throws Exception {
        mockMvc.perform(get("/api/historico/serie")).andExpect(status().isBadRequest());
        mockMvc.perform(get("/api/historico/serie").param("produtoId", String.valueOf(Long.MAX_VALUE)))
                .andExpect(status().isNotFound());
    }

    private String detalhe(String importacaoId) throws Exception {
        return mockMvc.perform(get("/api/importacoes/{id}", importacaoId))
                .andReturn()
                .getResponse()
                .getContentAsString();
    }

    private String registradoEmDe(String importacaoId) throws Exception {
        return JsonPath.read(detalhe(importacaoId), "$.importacao.concluidaEm");
    }

    private String importarEConcluir(Integer fornecedorId, String nomeArquivo, String... linhas) throws Exception {
        String importacaoId = importar(fornecedorId, nomeArquivo, linhas);
        mockMvc.perform(post("/api/importacoes/{id}/concluir", importacaoId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDA"));
        return importacaoId;
    }

    private String importar(Integer fornecedorId, String nomeArquivo, String... linhas) throws Exception {
        String[] conteudo = Stream.concat(Stream.of(PdfDeTeste.CABECALHO_REFERENCIA), Stream.of(linhas))
                .toArray(String[]::new);
        String resposta = mockMvc.perform(multipart("/api/importacoes")
                        .file(new MockMultipartFile(
                                "arquivo", nomeArquivo, "application/pdf", PdfDeTeste.comLinhas(conteudo)))
                        .param("fornecedorId", fornecedorId.toString()))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    private Integer cadastrarProduto(String nome) throws Exception {
        String resposta = mockMvc.perform(post("/api/produtos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"%s\",\"precoVenda\":10}".formatted(nome)))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    private Integer cadastrarFornecedor(String base) throws Exception {
        String resposta = mockMvc.perform(post("/api/fornecedores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nome\":\"%s\",\"layoutPdf\":\"TABELA_REFERENCIA\",\"ativo\":true}"
                                .formatted(nomeFornecedor(base))))
                .andExpect(status().isCreated())
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonPath.read(resposta, "$.id");
    }

    private String nomeFornecedor(String base) {
        return base + " " + sufixo;
    }

    private static String linha(String referencia, String descricao, String precos) {
        return referencia + " " + descricao.toUpperCase(Locale.ROOT) + " KG " + precos;
    }

    private static String nomeUnico(String base) {
        return base + " " + UUID.randomUUID().toString().substring(0, 8);
    }
}
