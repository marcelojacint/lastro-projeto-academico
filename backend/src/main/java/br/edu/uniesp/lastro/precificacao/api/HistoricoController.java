package br.edu.uniesp.lastro.precificacao.api;

import br.edu.uniesp.lastro.compartilhado.paginacao.PaginaResposta;
import br.edu.uniesp.lastro.precificacao.aplicacao.ConsultaHistoricoService;
import br.edu.uniesp.lastro.precificacao.dominio.FiltroHistorico;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HistoricoController {

    private final ConsultaHistoricoService service;

    public HistoricoController(ConsultaHistoricoService service) {
        this.service = service;
    }

    @GetMapping("/api/historico")
    public PaginaResposta<HistoricoPrecoResposta> consultar(
            @RequestParam(required = false) Long produtoId,
            @RequestParam(required = false) Long fornecedorId,
            @RequestParam(required = false) UUID importacaoId,
            @RequestParam(defaultValue = "0") int page) {
        FiltroHistorico filtro = new FiltroHistorico(produtoId, fornecedorId, importacaoId);
        return PaginaResposta.de(service.consultar(filtro, page), HistoricoPrecoResposta::de);
    }

    @GetMapping("/api/historico/serie")
    public SeriePrecosResposta serie(@RequestParam Long produtoId) {
        return SeriePrecosResposta.de(service.serie(produtoId));
    }
}
