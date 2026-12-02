package br.mainpass.acesso.morador;

import br.mainpass.acesso.morador.dto.HistoricoMoradorResponse;
import org.springframework.data.domain.Page;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/morador/historico")
public class MoradorHistoricoController {

    private final HistoricoMoradorService service;

    public MoradorHistoricoController(HistoricoMoradorService service) {
        this.service = service;
    }

    @GetMapping
    public Page<HistoricoMoradorResponse> listar(Authentication auth,
                                                 @RequestParam(defaultValue = "0") int page,
                                                 @RequestParam(defaultValue = "20") int size) {
        return service.listar(auth.getName(), page, size);
    }
}
