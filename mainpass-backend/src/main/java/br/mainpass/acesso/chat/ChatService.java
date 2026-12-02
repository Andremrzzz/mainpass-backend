package br.mainpass.acesso.chat;

import br.mainpass.acesso.convite.Convite;
import br.mainpass.acesso.convite.ConviteException;
import br.mainpass.acesso.convite.ConviteRepository;
import br.mainpass.acesso.convite.StatusConvite;
import br.mainpass.acesso.morador.MoradorConvidado;
import br.mainpass.acesso.morador.MoradorConvidadoRepository;
import br.mainpass.acesso.usuario.Usuario;
import br.mainpass.acesso.usuario.UsuarioRepository;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Chat real morador <-> convidado. O morador do par e sempre resolvido no servidor (vinculo oficial ou convite ativo). */
@Service
public class ChatService {

    private final ChatMensagemRepository repo;
    private final UsuarioRepository usuarios;
    private final MoradorConvidadoRepository vinculos;
    private final ConviteRepository convites;

    public ChatService(ChatMensagemRepository repo, UsuarioRepository usuarios,
                       MoradorConvidadoRepository vinculos, ConviteRepository convites) {
        this.repo = repo;
        this.usuarios = usuarios;
        this.vinculos = vinculos;
        this.convites = convites;
    }

    /** Morador anfitriao do convidado: vinculo oficial mais recente; senao morador de convite ativo. */
    @Transactional(readOnly = true)
    public Optional<Usuario> anfitriao(Long convidadoId) {
        List<MoradorConvidado> v = vinculos.anfitrioes(convidadoId);
        if (!v.isEmpty()) return Optional.of(v.get(0).getMorador());
        Instant agora = Instant.now();
        return convites.findDoConvidado(convidadoId, PageRequest.ofSize(20)).stream()
                .filter(c -> c.statusEfetivo(agora) == StatusConvite.ATIVO)
                .map(Convite::getMorador).findFirst();
    }

    // ---- lado do convidado ----
    @Transactional(readOnly = true)
    public List<ChatMensagemResponse> listarConvidado(String login) {
        Usuario g = usuario(login);
        return anfitriao(g.getId()).map(m -> listar(m.getId(), g.getId(), g.getId(), "guest")).orElse(List.of());
    }

    @Transactional
    public ChatMensagemResponse enviarConvidado(String login, String texto) {
        Usuario g = usuario(login);
        Usuario m = anfitriao(g.getId()).orElseThrow(
                () -> ConviteException.regra(HttpStatus.CONFLICT, "SEM_MORADOR", "Sem morador cadastrado"));
        return gravar(m.getId(), g.getId(), g.getId(), texto, "guest");
    }

    @Transactional
    public void lidasConvidado(String login) {
        Usuario g = usuario(login);
        anfitriao(g.getId()).ifPresent(m -> repo.marcarLidas(m.getId(), g.getId(), g.getId()));
    }

    // ---- lado do morador (convidado vinculado a ele) ----
    @Transactional(readOnly = true)
    public List<ChatMensagemResponse> listarMorador(String login, Long convidadoId) {
        Usuario m = usuario(login);
        exigirPar(m, convidadoId);
        return listar(m.getId(), convidadoId, m.getId(), "guest");
    }

    @Transactional
    public ChatMensagemResponse enviarMorador(String login, Long convidadoId, String texto) {
        Usuario m = usuario(login);
        exigirPar(m, convidadoId);
        return gravar(m.getId(), convidadoId, m.getId(), texto, "guest");
    }

    @Transactional
    public void lidasMorador(String login, Long convidadoId) {
        Usuario m = usuario(login);
        exigirPar(m, convidadoId);
        repo.marcarLidas(m.getId(), convidadoId, m.getId());
    }

    private void exigirPar(Usuario morador, Long convidadoId) {
        boolean ok = anfitriao(convidadoId).map(a -> a.getId().equals(morador.getId())).orElse(false);
        if (!ok) throw ConviteException.regra(HttpStatus.NOT_FOUND, "CONVERSA_NAO_ENCONTRADA", "Conversa nao encontrada");
    }

    /** "meu" = quem esta lendo: mensagens dele saem como from="guest" (propria), as do outro como "host". */
    private List<ChatMensagemResponse> listar(Long moradorId, Long convidadoId, Long leitorId, String proprio) {
        List<ChatMensagem> l = new ArrayList<>(repo.findTop200ByMoradorIdAndConvidadoIdOrderByIdDesc(moradorId, convidadoId));
        Collections.reverse(l);
        return l.stream().map(m -> paraResposta(m, leitorId)).toList();
    }

    private ChatMensagemResponse gravar(Long moradorId, Long convidadoId, Long remetenteId, String texto, String proprio) {
        String t = texto == null ? "" : texto.trim();
        if (t.isEmpty()) throw ConviteException.regra(HttpStatus.BAD_REQUEST, "MENSAGEM_VAZIA", "Digite uma mensagem");
        ChatMensagem m = new ChatMensagem();
        m.setMoradorId(moradorId);
        m.setConvidadoId(convidadoId);
        m.setRemetenteId(remetenteId);
        m.setTexto(t.length() > 500 ? t.substring(0, 500) : t);
        return paraResposta(repo.save(m), remetenteId);
    }

    private static ChatMensagemResponse paraResposta(ChatMensagem m, Long leitorId) {
        boolean minha = m.getRemetenteId().equals(leitorId);
        return new ChatMensagemResponse(m.getId(), minha ? "guest" : "host", m.getTexto(), m.getCriadoEm(), m.isLida());
    }

    private Usuario usuario(String login) {
        return usuarios.findByEmail(login).orElseThrow(
                () -> ConviteException.regra(HttpStatus.NOT_FOUND, "USUARIO_NAO_ENCONTRADO", "Usuario nao encontrado"));
    }
}
