package br.mainpass.acesso.morador;

import br.mainpass.acesso.solicitacao.SolicitacaoAcessoService;
import br.mainpass.acesso.solicitacao.StatusSolicitacao;
import br.mainpass.acesso.solicitacao.dto.AprovarSolicitacaoRequest;
import br.mainpass.acesso.solicitacao.dto.RecusarSolicitacaoRequest;
import br.mainpass.acesso.solicitacao.dto.SolicitacaoResponse;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** Solicitacoes dos convidados DESTE morador (token). Solicitacao de outro morador = 404. */
@RestController
@RequestMapping("/api/morador/solicitacoes")
public class MoradorSolicitacaoController {

    private final SolicitacaoAcessoService service;

    public MoradorSolicitacaoController(SolicitacaoAcessoService service) {
        this.service = service;
    }

    /** `?status=PENDENTE|APROVADA|RECUSADA` (omitido = todas). */
    @GetMapping
    public List<SolicitacaoResponse> listar(Authentication auth, @RequestParam(required = false) StatusSolicitacao status) {
        return service.doMorador(auth.getName(), status);
    }

    /** Badge do menu. */
    @GetMapping("/contagem")
    public Map<String, Long> contagem(Authentication auth) {
        return Map.of("pendentes", service.pendentes(auth.getName()));
    }

    @PostMapping("/{id}/aprovar")
    public SolicitacaoResponse aprovar(Authentication auth, @PathVariable Long id,
                                       @Valid @RequestBody(required = false) AprovarSolicitacaoRequest req) {
        return service.aprovar(auth.getName(), id, req);
    }

    @PostMapping("/{id}/recusar")
    public SolicitacaoResponse recusar(Authentication auth, @PathVariable Long id,
                                       @Valid @RequestBody(required = false) RecusarSolicitacaoRequest req) {
        return service.recusar(auth.getName(), id, req == null ? null : req.motivo());
    }
}
