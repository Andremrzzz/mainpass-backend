package br.mainpass.acesso.auth;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.mainpass.acesso.auth.dto.LoginRequest;
import br.mainpass.acesso.auth.dto.LoginResponse;
import br.mainpass.acesso.usuario.Usuario;
import br.mainpass.acesso.usuario.UsuarioRepository;
import java.util.Optional;

@Service
public class AuthService {
    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final JwtService jwt;

    public AuthService(UsuarioRepository usuarios, PasswordEncoder encoder, JwtService jwt) {
        this.usuarios = usuarios; this.encoder = encoder; this.jwt = jwt;
    }

    /** Login por e-mail OU CPF (com ou sem mascara). Falha generica: nao revela se o login existe. */
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Usuario usuario = buscar(request)
                .filter(Usuario::isAtivo)
                .filter(u -> encoder.matches(request.senha(), u.getSenhaHash()))
                .orElseThrow(() -> new BadCredentialsException("E-mail/CPF ou senha incorretos"));
        return LoginResponse.bearer(jwt.gerarToken(usuario), jwt.expiraEmSegundos());
    }

    private Optional<Usuario> buscar(LoginRequest request) {
        String id = request.loginNormalizado();
        if (request.porEmail()) {
            return usuarios.findByEmail(id);
        }
        if (id.length() != 11) {
            return Optional.empty();
        }
        // CPF gravado so com digitos (V8); aceita tambem registros legados com mascara
        return usuarios.findByCpf(id).or(() -> usuarios.findByCpf(
                id.substring(0, 3) + "." + id.substring(3, 6) + "." + id.substring(6, 9) + "-" + id.substring(9)));
    }

    @Transactional(readOnly = true)
    public Usuario usuarioAtual(String email) {
        return usuarios.findByEmail(email).filter(Usuario::isAtivo)
                .orElseThrow(() -> new BadCredentialsException("Usuario inativo ou inexistente"));
    }
}
