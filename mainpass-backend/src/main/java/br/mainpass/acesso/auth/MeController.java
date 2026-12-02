package br.mainpass.acesso.auth;

import br.mainpass.acesso.convite.ConviteException;
import br.mainpass.acesso.usuario.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Sessao do usuario logado (qualquer perfil) e renovacao do token com o perfil ATUAL do banco. */
@RestController
@RequestMapping("/api")
public class MeController {

    public record TokenResponse(String token, String tipo, long expiraEmSegundos, String perfil) {
    }

    private final UsuarioRepository usuarios;
    private final JwtService jwt;

    public MeController(UsuarioRepository usuarios, JwtService jwt) {
        this.usuarios = usuarios;
        this.jwt = jwt;
    }

    @GetMapping("/me")
    public MeResponse me(Authentication auth) {
        return MeResponse.from(logado(auth));
    }

    /**
     * Novo token com o perfil vigente. O front chama quando /api/me mostra que o perfil mudou
     * (ex.: promovido a MORADOR), porque o token antigo ainda carrega o perfil de quando o login foi feito.
     */
    @PostMapping("/auth/refresh")
    public TokenResponse refresh(Authentication auth) {
        var u = logado(auth);
        return new TokenResponse(jwt.gerarToken(u), "Bearer", jwt.expiraEmSegundos(), u.getPerfil().name());
    }

    private br.mainpass.acesso.usuario.Usuario logado(Authentication auth) {
        return usuarios.findByEmail(auth.getName())
                .orElseThrow(() -> ConviteException.regra(HttpStatus.UNAUTHORIZED, "NAO_AUTENTICADO", "Usuario da sessao nao encontrado"));
    }
}
