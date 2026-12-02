package br.mainpass.acesso.morador;

import br.mainpass.acesso.convite.dto.ConviteResponse;
import br.mainpass.acesso.morador.dto.EmitirConviteRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/morador/convites")
public class MoradorConviteController {

    private final MoradorConvidadoService service;

    public MoradorConviteController(MoradorConvidadoService service) {
        this.service = service;
    }

    /** Convite/passe com janela e ambiente para um convidado oficial. Nasce PENDENTE_APROVACAO (portaria libera o QR). */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ConviteResponse emitir(Authentication auth, @Valid @RequestBody EmitirConviteRequest req) {
        return service.emitirConvite(auth.getName(), req);
    }
}
