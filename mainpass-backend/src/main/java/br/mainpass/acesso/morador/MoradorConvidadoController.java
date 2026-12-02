package br.mainpass.acesso.morador;

import br.mainpass.acesso.morador.dto.CadastrarConvidadoRequest;
import br.mainpass.acesso.morador.dto.CadastroConvidadoResponse;
import br.mainpass.acesso.morador.dto.ConvidadoVinculadoResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Convidados oficiais do morador logado. O morador vem SEMPRE do token ({@code auth.getName()}). */
@RestController
@RequestMapping("/api/morador/convidados")
public class MoradorConvidadoController {

    private final MoradorConvidadoService service;

    public MoradorConvidadoController(MoradorConvidadoService service) {
        this.service = service;
    }

    @GetMapping
    public List<ConvidadoVinculadoResponse> listar(Authentication auth) {
        return service.listar(auth.getName());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CadastroConvidadoResponse cadastrar(Authentication auth, @Valid @RequestBody CadastrarConvidadoRequest req) {
        return service.cadastrar(auth.getName(), req);
    }
}
