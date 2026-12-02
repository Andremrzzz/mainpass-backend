package br.mainpass.acesso.auth;

import br.mainpass.acesso.convite.ConviteException;
import br.mainpass.acesso.morador.MoradorConvidadoRepository;
import br.mainpass.acesso.morador.validacao.Documentos;
import br.mainpass.acesso.usuario.Perfil;
import br.mainpass.acesso.usuario.Usuario;
import br.mainpass.acesso.usuario.UsuarioRepository;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Auto-cadastro. REGRA: o perfil e SEMPRE {@link Perfil#CONVIDADO}, definido aqui no servidor.
 * Nao existe parametro nem caminho para escolher outro perfil; Morador (USUARIO), OPERADOR e ADMIN
 * so sao criados por usuarios autenticados com permissao (portaria/admin).
 */
@Service
public class CadastroService {

    private final UsuarioRepository usuarios;
    private final PasswordEncoder encoder;
    private final MoradorConvidadoRepository consultas; // busca por CPF (digitos ou formato legado com mascara)

    public CadastroService(UsuarioRepository usuarios, PasswordEncoder encoder, MoradorConvidadoRepository consultas) {
        this.usuarios = usuarios;
        this.encoder = encoder;
        this.consultas = consultas;
    }

    @Transactional
    public Usuario cadastrar(CadastroRequest req) {
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        if (usuarios.findByEmail(email).isPresent()) {
            throw emailEmUso();
        }
        // Normaliza ANTES de consultar/gravar: so digitos no banco, a mascara nunca gera duplicidade
        String cpf = Documentos.somenteDigitos(req.cpf());
        String telefone = Documentos.somenteDigitos(req.telefone());
        if (!Documentos.cpfValido(cpf)) {
            throw ConviteException.regra(HttpStatus.BAD_REQUEST, "CPF_INVALIDO", "CPF invalido");
        }
        if (!Documentos.telefoneValido(telefone)) {
            throw ConviteException.regra(HttpStatus.BAD_REQUEST, "TELEFONE_INVALIDO", "Telefone invalido: informe de 8 a 11 digitos");
        }
        if (!consultas.buscarPorCpf(List.of(cpf, Documentos.cpfMascarado(cpf))).isEmpty()) {
            throw cpfEmUso();
        }

        Usuario novo = new Usuario(); // Lombok @NoArgsConstructor/@Setter
        novo.setNome(req.nome().trim().replaceAll("\\s+", " "));
        novo.setEmail(email);
        novo.setCpf(cpf);
        novo.setTelefone(telefone);
        novo.setSenhaHash(encoder.encode(req.senha()));
        novo.setPerfil(Perfil.CONVIDADO); // fixo: nunca vem do cliente
        novo.setAtivo(true);
        try {
            return usuarios.saveAndFlush(novo);
        } catch (DataIntegrityViolationException e) { // corrida: outro cadastro com o mesmo e-mail ou CPF (UNIQUE no banco)
            throw ConviteException.regra(HttpStatus.CONFLICT, "DADOS_EM_USO", "E-mail ou CPF ja cadastrado");
        }
    }

    private static ConviteException cpfEmUso() {
        return ConviteException.regra(HttpStatus.CONFLICT, "CPF_EM_USO", "Este CPF ja esta cadastrado");
    }

    private static ConviteException emailEmUso() {
        return ConviteException.regra(HttpStatus.CONFLICT, "EMAIL_EM_USO", "Este e-mail ja esta cadastrado");
    }
}
