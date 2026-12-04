package br.mainpass.acesso.registro;

import java.time.Instant;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.Map;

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

import br.mainpass.acesso.convite.ConviteAcessoService;
import br.mainpass.acesso.registro.dto.RegistroAcessoResponse;
import br.mainpass.acesso.registro.dto.ValidarAcessoRequest;
import br.mainpass.acesso.registro.dto.ValidarAcessoResponse;
import br.mainpass.acesso.usuario.UsuarioRepository;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/acessos")
public class RegistroAcessoController {

    private final RegistroAcessoService service;
    private final RegistroAcessoRepository repo;
    private final ConviteAcessoService convites;
    private final UsuarioRepository usuarios;

    public RegistroAcessoController(RegistroAcessoService s, RegistroAcessoRepository r,
                                    ConviteAcessoService convites, UsuarioRepository usuarios) {
        service = s;
        repo = r;
        this.convites = convites;
        this.usuarios = usuarios;
    }

    @PostMapping("/validar")
    @PreAuthorize("hasAnyRole('ADMIN','OPERADOR')")
    @ResponseStatus(HttpStatus.OK)
    public Object validar(Authentication auth, @Valid @RequestBody ValidarAcessoRequest req) {
        String token = req.token() == null ? "" : req.token().trim();
        // QR de CONVITE (prefixo "MPC.") usa a validacao de convites; os demais seguem o fluxo antigo (tabela qr_code)
        if (convites.ehTokenDeConvite(token)) {
            var operador = usuarios.findByEmail(auth.getName())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Operador nao encontrado"));
            return respostaConvite(convites.validarERegistrar(token, operador));
        }
        ValidarAcessoResponse legado = service.validar(token, auth.getName());
        return legado;
    }

    private static Map<String, Object> respostaConvite(ConviteAcessoService.Resultado r) {
        var reg = r.registro();
        String nome = r.convidado() == null ? null : r.convidado().getNome();
        Map<String, Object> log = new LinkedHashMap<>();
        log.put("id", reg.getId());
        log.put("usuarioId", reg.getUsuario() == null ? null : reg.getUsuario().getId());
        log.put("usuarioNome", nome);
        log.put("operadorId", reg.getOperador().getId());
        log.put("resultado", reg.getResultado().name());
        log.put("motivo", reg.getMotivo() == null ? null : reg.getMotivo().name());
        log.put("dataHora", reg.getDataHora());
        Map<String, Object> out = new LinkedHashMap<>();
        out.put("permitido", r.permitido());
        out.put("resultado", reg.getResultado().name());
        out.put("motivo", r.motivo() == null ? null : r.motivo().name()); // TOKEN_INVALIDO, PENDENTE_APROVACAO, EXPIRADO...
        out.put("convidadoNome", nome);
        out.put("registro", log);
        return out;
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
