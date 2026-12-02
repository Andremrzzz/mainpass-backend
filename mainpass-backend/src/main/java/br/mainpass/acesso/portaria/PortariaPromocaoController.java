package br.mainpass.acesso.portaria;

import br.mainpass.acesso.portaria.dto.ConvidadoPortariaResponse;
import br.mainpass.acesso.portaria.dto.PromocaoResponse;
import br.mainpass.acesso.portaria.dto.PromoverConvidadoRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Exclusivo do porteiro (OPERADOR) e do ADMIN. O morador promovido ve o painel completo no proximo /api/me. */
@RestController
@RequestMapping("/api/portaria/convidados")
@PreAuthorize("hasAnyRole('OPERADOR','ADMIN')")
public class PortariaPromocaoController {

    private final PortariaPromocaoService service;

    public PortariaPromocaoController(PortariaPromocaoService service) {
        this.service = service;
    }

    /** `?q=` filtra por nome, e-mail ou CPF (digitos). */
    @GetMapping
    public Page<ConvidadoPortariaResponse> listar(@RequestParam(required = false) String q,
                                                  @RequestParam(defaultValue = "0") int page,
                                                  @RequestParam(defaultValue = "20") int size) {
        return service.listar(q, page, size);
    }

    @PostMapping("/{id}/promover")
    public PromocaoResponse promover(@PathVariable Long id, @Valid @RequestBody PromoverConvidadoRequest req) {
        return service.promover(id, req);
    }
}
