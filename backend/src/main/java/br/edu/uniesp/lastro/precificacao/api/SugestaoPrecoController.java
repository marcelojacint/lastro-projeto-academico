package br.edu.uniesp.lastro.precificacao.api;

import br.edu.uniesp.lastro.precificacao.aplicacao.SugestaoPrecoService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SugestaoPrecoController {

    private final SugestaoPrecoService service;

    public SugestaoPrecoController(SugestaoPrecoService service) {
        this.service = service;
    }

    @GetMapping("/api/produtos/{id}/sugestao-preco")
    public SugestaoPrecoResposta sugerir(@PathVariable Long id) {
        return SugestaoPrecoResposta.de(service.sugerir(id));
    }
}
