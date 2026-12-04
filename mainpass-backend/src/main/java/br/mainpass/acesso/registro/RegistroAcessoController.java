package br.mainpass.acesso.registro;

import java.time.Instant;
import java.util.Arrays;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import br.mainpass.acesso.registro.dto.RegistroAcessoResponse;
import br.mainpass.acesso.registro.dto.ValidarAcessoRequest;
import br.mainpass.acesso.registro.dto.ValidarAcessoResponse;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/acessos")
public class RegistroAcessoController {

    private final RegistroAcessoService service;
    private final RegistroAcessoRepository repo;

    public RegistroAcessoController(RegistroAcessoService s, RegistroAcessoRepository r) {
        service = s;
        repo = r;
    }

    @PostMapping("/validar")
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
    @ResponseStatus(HttpStatus.OK)
    public ValidarAcessoResponse validar(Authentication auth, @Valid @RequestBody ValidarAcessoRequest req) {
        return service.validar(req.token(), auth.getName());
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
    public Page<RegistroAcessoResponse> historico(
            @RequestParam(required = false) String resultado,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant de,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant ate,
            @PageableDefault(size = 20, sort = "dataHora", direction = Sort.Direction.DESC) Pageable pageable) {
        if (de != null && ate != null && de.isAfter(ate)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Periodo invalido");
        }
        return repo.buscar(resolverResultado(resultado), de, ate, pageable).map(RegistroAcessoResponse::from);
    }

    /**
     * Aceita o nome exato do enum e tambem apelidos da familia "autorizado" (PERMITIDO, AUTORIZADO, LIBERADO).
     * Valor desconhecido vira 400 com a lista de valores validos (nunca 500).
     */
    private static ResultadoAcesso resolverResultado(String bruto) {
        if (bruto == null || bruto.isBlank()) {
            return null;
        }
        String v = bruto.trim().toUpperCase();
        for (ResultadoAcesso r : ResultadoAcesso.values()) {
            if (r.name().equals(v)) {
                return r;
            }
        }
        if (v.startsWith("PERMIT") || v.startsWith("AUTORIZ") || v.startsWith("LIBER")) {
            for (ResultadoAcesso r : ResultadoAcesso.values()) {
                String n = r.name();
                if (n.startsWith("PERMIT") || n.startsWith("AUTORIZ") || n.startsWith("LIBER")) {
                    return r;
                }
            }
        }
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                "resultado invalido: " + bruto + ". Valores aceitos: " + Arrays.toString(ResultadoAcesso.values()));
    }
}
