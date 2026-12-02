package br.mainpass.acesso.morador;

import br.mainpass.acesso.convite.ConviteException;
import br.mainpass.acesso.convite.ConviteService;
import br.mainpass.acesso.convite.dto.ConviteResponse;
import br.mainpass.acesso.morador.dto.EmitirConviteRequest;
import br.mainpass.acesso.morador.dto.CadastrarConvidadoRequest;
import br.mainpass.acesso.morador.dto.CadastroConvidadoResponse;
import br.mainpass.acesso.morador.dto.ConvidadoVinculadoResponse;
import br.mainpass.acesso.morador.validacao.Documentos;
import br.mainpass.acesso.usuario.Perfil;
import br.mainpass.acesso.usuario.Usuario;
import br.mainpass.acesso.usuario.UsuarioRepository;
import java.security.SecureRandom;
import java.util.List;
import java.util.Locale;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MoradorConvidadoService {

    private static final String ALFABETO = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final UsuarioRepository usuarios;
    private final MoradorConvidadoRepository vinculos;
    private final PasswordEncoder encoder;
    private final ConviteService convites;

    public MoradorConvidadoService(UsuarioRepository usuarios, MoradorConvidadoRepository vinculos, PasswordEncoder encoder,
                                   ConviteService convites) {
        this.usuarios = usuarios;
        this.vinculos = vinculos;
        this.encoder = encoder;
        this.convites = convites;
    }

    @Transactional(readOnly = true)
    public List<ConvidadoVinculadoResponse> listar(String loginMorador) {
        Usuario morador = exigirMorador(loginMorador);
        return vinculos.listarAtivos(morador.getId()).stream().map(ConvidadoVinculadoResponse::from).toList();
    }

    /** Emissao direta: convite/passe do morador (token) para UM DOS SEUS convidados oficiais, ja vinculado e ativo. */
    @Transactional
    public ConviteResponse emitirConvite(String loginMorador, EmitirConviteRequest req) {
        Usuario morador = exigirMorador(loginMorador);
        var vinculo = vinculos.findByMoradorIdAndConvidadoId(morador.getId(), req.convidadoId())
                .filter(MoradorConvidado::isAtivo)
                .orElseThrow(() -> erro(HttpStatus.CONFLICT, "CONVIDADO_NAO_VINCULADO",
                        "Este convidado nao esta na sua lista de convidados oficiais"));
        return convites.emitir(morador, vinculo.getConvidado(), req.ambienteId(), req.dataInicio(), req.dataFim(),
                req.usosMax(), req.observacao());
    }

    @Transactional
    public CadastroConvidadoResponse cadastrar(String loginMorador, CadastrarConvidadoRequest req) {
        Usuario morador = exigirMorador(loginMorador);

        // Normaliza ANTES de consultar/gravar (a mascara nao pode gerar duplicidade)
        String email = req.email().trim().toLowerCase(Locale.ROOT);
        String cpf = Documentos.somenteDigitos(req.cpf());
        String telefone = Documentos.somenteDigitos(req.telefone());
        if (!Documentos.cpfValido(cpf)) {
            throw erro(HttpStatus.BAD_REQUEST, "CPF_INVALIDO", "CPF invalido");
        }
        if (!Documentos.telefoneValido(telefone)) {
            throw erro(HttpStatus.BAD_REQUEST, "TELEFONE_INVALIDO", "Telefone invalido: informe de 8 a 11 digitos");
        }

        Usuario porEmail = usuarios.findByEmail(email).orElse(null);
        Usuario porCpf = vinculos.buscarPorCpf(List.of(cpf, Documentos.cpfMascarado(cpf))).stream().findFirst().orElse(null);

        // E-mail e CPF precisam apontar para a MESMA pessoa
        if (porEmail != null && porCpf != null && !porEmail.getId().equals(porCpf.getId())) {
            throw erro(HttpStatus.CONFLICT, "DADOS_DIVERGENTES", "E-mail e CPF pertencem a cadastros diferentes");
        }
        Usuario existente = porEmail != null ? porEmail : porCpf;

        if (existente == null) {
            return criarEVincular(morador, email, cpf, telefone);
        }
        if (existente.getPerfil() != Perfil.CONVIDADO) {
            throw erro(HttpStatus.CONFLICT, "USUARIO_NAO_CONVIDADO",
                    "Este e-mail/CPF pertence a um usuario que nao e convidado (morador, porteiro ou administrador)");
        }
        // Convidado ja cadastrado: o CPF gravado (se houver) deve ser o informado
        if (existente.getCpf() != null && !Documentos.somenteDigitos(existente.getCpf()).equals(cpf)) {
            throw erro(HttpStatus.CONFLICT, "DADOS_DIVERGENTES", "O CPF informado nao confere com o cadastro deste e-mail");
        }
        if (existente.getCpf() == null) {
            existente.setCpf(cpf); // conta criada por auto-cadastro (sem CPF): completa o cadastro
        }
        if (existente.getTelefone() == null || existente.getTelefone().isBlank()) {
            existente.setTelefone(telefone);
        }
        usuarios.save(existente);
        return vincular(morador, existente, false, null);
    }

    private CadastroConvidadoResponse criarEVincular(Usuario morador, String email, String cpf, String telefone) {
        String senha = senhaAleatoria(12);
        Usuario novo = new Usuario(); // Lombok @NoArgsConstructor/@Setter
        novo.setNome(nomeProvisorio(email)); // o formulario nao pede nome; o convidado ajusta no primeiro acesso
        novo.setEmail(email);
        novo.setCpf(cpf);
        novo.setTelefone(telefone);
        novo.setSenhaHash(encoder.encode(senha));
        novo.setPerfil(Perfil.CONVIDADO); // fixo
        novo.setAtivo(true);
        try {
            novo = usuarios.saveAndFlush(novo);
        } catch (DataIntegrityViolationException e) { // corrida: outro cadastro com o mesmo e-mail/CPF
            throw erro(HttpStatus.CONFLICT, "DADOS_EM_USO", "E-mail ou CPF acabou de ser cadastrado. Tente novamente");
        }
        return vincular(morador, novo, true, senha);
    }

    private CadastroConvidadoResponse vincular(Usuario morador, Usuario convidado, boolean contaCriada, String senha) {
        var atual = vinculos.findByMoradorIdAndConvidadoId(morador.getId(), convidado.getId());
        MoradorConvidado v;
        if (atual.isPresent()) {
            if (atual.get().isAtivo()) {
                throw erro(HttpStatus.CONFLICT, "CONVIDADO_JA_VINCULADO", "Este convidado ja esta vinculado a voce");
            }
            v = atual.get(); // vinculo desativado: reativa
            v.setAtivo(true);
        } else {
            v = new MoradorConvidado(morador, convidado);
        }
        try {
            v = vinculos.saveAndFlush(v);
        } catch (DataIntegrityViolationException e) { // dois POST simultaneos: a UNIQUE (morador_id, convidado_id) vence
            throw erro(HttpStatus.CONFLICT, "CONVIDADO_JA_VINCULADO", "Este convidado ja esta vinculado a voce");
        }
        return new CadastroConvidadoResponse(ConvidadoVinculadoResponse.from(v), contaCriada, senha);
    }

    /** Morador = dono do token. Revalida o perfil no banco (nao basta confiar so na rota). */
    public Usuario exigirMorador(String login) {
        Usuario u = usuarios.findByEmail(login)
                .orElseThrow(() -> erro(HttpStatus.UNAUTHORIZED, "NAO_AUTENTICADO", "Usuario da sessao nao encontrado"));
        if (u.getPerfil() != Perfil.USUARIO) {
            throw erro(HttpStatus.FORBIDDEN, "ACESSO_NEGADO", "Apenas moradores podem gerenciar convidados");
        }
        return u;
    }

    /** "joao.silva+x@dominio" -> "Joao Silva X" */
    static String nomeProvisorio(String email) {
        String local = email.substring(0, email.indexOf('@')).replaceAll("[._+\\-0-9]+", " ").trim();
        StringBuilder sb = new StringBuilder();
        for (String p : local.split("\\s+")) {
            if (!p.isEmpty()) {
                sb.append(Character.toUpperCase(p.charAt(0))).append(p.substring(1)).append(' ');
            }
        }
        String nome = sb.toString().trim();
        if (nome.length() < 3) {
            return "Convidado";
        }
        return nome.length() > 120 ? nome.substring(0, 120) : nome;
    }

    private static String senhaAleatoria(int n) {
        StringBuilder sb = new StringBuilder(n);
        for (int i = 0; i < n; i++) {
            sb.append(ALFABETO.charAt(RANDOM.nextInt(ALFABETO.length())));
        }
        return sb.toString();
    }

    private static ConviteException erro(HttpStatus s, String codigo, String msg) {
        return ConviteException.regra(s, codigo, msg);
    }
}
