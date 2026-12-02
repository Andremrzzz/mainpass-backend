package br.mainpass.acesso.portaria;

import br.mainpass.acesso.convite.ConviteRepository;
import br.mainpass.acesso.convite.StatusConvite;
import br.mainpass.acesso.portaria.dto.ConviteAtivoResponse;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Aba "Convites Ativos" da portaria. Somente OPERADOR (porteiro) e ADMIN. */
@RestController
@RequestMapping("/api/portaria/convites")
@PreAuthorize("hasAnyRole('OPERADOR','ADMIN')")
public class PortariaConviteAtivoController {

    private final ConviteRepository convites;

    public PortariaConviteAtivoController(ConviteRepository convites) {
        this.convites = convites;
    }

    @GetMapping("/ativos")
    @Transactional(readOnly = true)
    public List<ConviteAtivoResponse> ativos() {
        return convites.findAtivosVigentes(StatusConvite.ATIVO, Instant.now(), PageRequest.of(0, 500))
                .stream().map(ConviteAtivoResponse::from).toList();
    }
}
