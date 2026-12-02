package br.mainpass.acesso.solicitacao;

import br.mainpass.acesso.solicitacao.dto.AnfitriaoResponse;
import br.mainpass.acesso.solicitacao.dto.SolicitacaoResponse;
import br.mainpass.acesso.solicitacao.dto.SolicitarAcessoRequest;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Lado do CONVIDADO: a quem pedir, pedir acesso e acompanhar as respostas. O convidado vem do token. */
@RestController
@RequestMapping("/api/convidado")
@PreAuthorize("hasRole('CONVIDADO')")
public class SolicitacaoConvidadoController {

    private final SolicitacaoAcessoService service;

    public SolicitacaoConvidadoController(SolicitacaoAcessoService service) {
        this.service = service;
    }

    @GetMapping("/anfitrioes")
    public List<AnfitriaoResponse> anfitrioes(Authentication auth) {
        return service.anfitrioes(auth.getName());
    }

    @GetMapping("/solicitacoes")
    public List<SolicitacaoResponse> minhas(Authentication auth) {
        return service.doConvidado(auth.getName());
    }

    @PostMapping("/solicitacoes")
    @ResponseStatus(HttpStatus.CREATED)
    public SolicitacaoResponse solicitar(Authentication auth, @Valid @RequestBody SolicitarAcessoRequest req) {
        return service.solicitar(auth.getName(), req);
    }
}
