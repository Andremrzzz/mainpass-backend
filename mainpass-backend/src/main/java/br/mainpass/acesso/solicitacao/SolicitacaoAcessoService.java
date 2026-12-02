package br.mainpass.acesso.solicitacao;

import br.mainpass.acesso.ambiente.Ambiente;
import br.mainpass.acesso.ambiente.AmbienteRepository;
import br.mainpass.acesso.common.exception.ResourceNotFoundException;
import br.mainpass.acesso.convite.Convite;
import br.mainpass.acesso.convite.ConviteException;
import br.mainpass.acesso.convite.ConviteRepository;
import br.mainpass.acesso.convite.ConviteService;
import br.mainpass.acesso.convite.dto.ConviteResponse;
import br.mainpass.acesso.convite.dto.RenovarConviteRequest;
import br.mainpass.acesso.morador.MoradorConvidado;
import br.mainpass.acesso.morador.MoradorConvidadoRepository;
import br.mainpass.acesso.morador.MoradorConvidadoService;
import br.mainpass.acesso.solicitacao.dto.AnfitriaoResponse;
import br.mainpass.acesso.solicitacao.dto.AprovarSolicitacaoRequest;
import br.mainpass.acesso.solicitacao.dto.SolicitacaoResponse;
import br.mainpass.acesso.solicitacao.dto.SolicitarAcessoRequest;
import br.mainpass.acesso.usuario.Perfil;
import br.mainpass.acesso.usuario.Usuario;
import br.mainpass.acesso.usuario.UsuarioRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Fila "Solicitacoes de Acesso": convidado pede, MORADOR (dono do token) decide, portaria libera o QR. */
@Service
public class SolicitacaoAcessoService {

    static final int MAX_PENDENTES_POR_CONVIDADO = 10;
    static final int LIMITE_LISTA = 100;
    static final Duration JANELA_MAXIMA = Duration.ofDays(30);

    private final SolicitacaoAcessoRepository repo;
    private final UsuarioRepository usuarios;
    private final AmbienteRepository ambientes;
    private final MoradorConvidadoRepository vinculos;
    private final MoradorConvidadoService moradores;
    private final ConviteService convites;
    private final ConviteRepository conviteRepo;

    public SolicitacaoAcessoService(SolicitacaoAcessoRepository repo, UsuarioRepository usuarios, AmbienteRepository ambientes,
                                    MoradorConvidadoRepository vinculos, MoradorConvidadoService moradores,
                                    ConviteService convites, ConviteRepository conviteRepo) {
        this.repo = repo;
        this.usuarios = usuarios;
        this.ambientes = ambientes;
        this.vinculos = vinculos;
        this.moradores = moradores;
        this.convites = convites;
        this.conviteRepo = conviteRepo;
    }

    /* ------------------------------- Convidado ------------------------------- */

    @Transactional(readOnly = true)
    public List<AnfitriaoResponse> anfitrioes(String loginConvidado) {
        Usuario convidado = convidado(loginConvidado);
        return vinculos.anfitrioes(convidado.getId()).stream()
                .map(MoradorConvidado::getMorador)
                .map(m -> new AnfitriaoResponse(m.getId(), m.getNome(), m.getBloco(), m.getUnidade()))
                .toList();
    }

    @Transactional
    public SolicitacaoResponse solicitar(String loginConvidado, SolicitarAcessoRequest req) {
        Usuario convidado = convidado(loginConvidado);
        Usuario morador = usuarios.findById(req.moradorId())
                .filter(u -> u.getPerfil() == Perfil.USUARIO)
                .orElseThrow(() -> new ResourceNotFoundException("Anfitriao nao encontrado"));
        // So pede acesso a quem o vinculou oficialmente
        vinculos.findByMoradorIdAndConvidadoId(morador.getId(), convidado.getId())
                .filter(MoradorConvidado::isAtivo)
                .orElseThrow(() -> ConviteException.regra(HttpStatus.CONFLICT, "NAO_VINCULADO",
                        "Voce nao e convidado oficial deste morador"));
        Ambiente ambiente = req.ambienteId() == null ? null : ambientes.findById(req.ambienteId())
                .orElseThrow(() -> new ResourceNotFoundException("Ambiente nao encontrado"));

        Instant agora = Instant.now();
        if (!req.dataFim().isAfter(agora) || !req.dataFim().isAfter(req.dataInicio())) {
            throw ConviteException.regra(HttpStatus.BAD_REQUEST, "JANELA_INVALIDA", "O fim deve ser futuro e posterior ao inicio");
        }
        if (Duration.between(req.dataInicio(), req.dataFim()).compareTo(JANELA_MAXIMA) > 0) {
            throw ConviteException.regra(HttpStatus.BAD_REQUEST, "JANELA_LONGA", "A validade maxima e de 30 dias");
        }
        if (repo.countByConvidadoIdAndStatus(convidado.getId(), StatusSolicitacao.PENDENTE) >= MAX_PENDENTES_POR_CONVIDADO) {
            throw ConviteException.regra(HttpStatus.CONFLICT, "LIMITE_DE_SOLICITACOES", "Voce ja tem muitas solicitacoes pendentes");
        }
        SolicitacaoAcesso s = repo.save(SolicitacaoAcesso.acesso(morador, convidado, ambiente,
                req.dataInicio(), req.dataFim(), limpar(req.motivo(), 300)));
        return SolicitacaoResponse.from(s);
    }

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> doConvidado(String loginConvidado) {
        Usuario convidado = convidado(loginConvidado);
        return repo.listarDoConvidado(convidado.getId(), PageRequest.ofSize(LIMITE_LISTA))
                .stream().map(SolicitacaoResponse::from).toList();
    }

    /** Chamado quando o convidado pede renovacao de um convite: entra na fila do morador (sem duplicar pendentes). */
    @Transactional
    public void registrarRenovacao(Usuario convidado, Convite convite, Instant novaDataFim, String motivo) {
        if (repo.existsByConviteIdAndTipoAndStatus(convite.getId(), TipoSolicitacao.RENOVACAO, StatusSolicitacao.PENDENTE)) {
            return;
        }
        repo.save(SolicitacaoAcesso.renovacao(convite.getMorador(), convidado, convite, novaDataFim, limpar(motivo, 300)));
    }

    /* -------------------------------- Morador -------------------------------- */

    @Transactional(readOnly = true)
    public List<SolicitacaoResponse> doMorador(String loginMorador, StatusSolicitacao status) {
        Usuario morador = moradores.exigirMorador(loginMorador);
        var pagina = PageRequest.ofSize(LIMITE_LISTA);
        List<SolicitacaoAcesso> lista = status == null
                ? repo.listarDoMorador(morador.getId(), pagina)
                : repo.listarDoMoradorPorStatus(morador.getId(), status, pagina);
        return lista.stream().map(SolicitacaoResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public long pendentes(String loginMorador) {
        Usuario morador = moradores.exigirMorador(loginMorador);
        return repo.countByMoradorIdAndStatus(morador.getId(), StatusSolicitacao.PENDENTE);
    }

    @Transactional
    public SolicitacaoResponse aprovar(String loginMorador, Long id, AprovarSolicitacaoRequest req) {
        Usuario morador = moradores.exigirMorador(loginMorador);
        SolicitacaoAcesso s = pendenteDoMorador(morador, id);
        AprovarSolicitacaoRequest r = req == null ? new AprovarSolicitacaoRequest(null, null, null, null, null) : req;
        Instant agora = Instant.now();

        if (s.getTipo() == TipoSolicitacao.ACESSO) {
            Long ambienteId = r.ambienteId() != null ? r.ambienteId() : (s.getAmbiente() == null ? null : s.getAmbiente().getId());
            Instant fim = r.dataFim() != null ? r.dataFim() : s.getDataFim();
            Instant inicio = r.dataInicio() != null ? r.dataInicio() : s.getDataInicio();
            if (inicio == null || inicio.isBefore(agora)) {
                inicio = agora; // pedido antigo: a janela comeca na aprovacao
            }
            // Nasce PENDENTE_APROVACAO: o QR Code so sai quando a portaria aprovar
            ConviteResponse gerado = convites.emitir(morador, s.getConvidado(), ambienteId, inicio, fim, r.usosMax(), s.getMotivo());
            s.aprovar(conviteRepo.getReferenceById(gerado.id()), agora);
        } else {
            Instant fim = r.dataFim() != null ? r.dataFim() : s.getDataFim();
            if (fim == null) {
                throw ConviteException.regra(HttpStatus.BAD_REQUEST, "DATA_FIM_OBRIGATORIA", "Informe ate quando o convite deve ser renovado");
            }
            convites.renovar(loginMorador, s.getConvite().getId(), new RenovarConviteRequest(fim, r.usosAdicionais()));
            s.aprovar(null, agora);
        }
        return SolicitacaoResponse.from(repo.save(s));
    }

    @Transactional
    public SolicitacaoResponse recusar(String loginMorador, Long id, String motivo) {
        Usuario morador = moradores.exigirMorador(loginMorador);
        SolicitacaoAcesso s = pendenteDoMorador(morador, id);
        s.recusar(limpar(motivo, 255), Instant.now());
        return SolicitacaoResponse.from(repo.save(s));
    }

    /* -------------------------------- internos -------------------------------- */

    /** Trava a linha, esconde solicitacoes de outros moradores (404) e exige estado PENDENTE. */
    private SolicitacaoAcesso pendenteDoMorador(Usuario morador, Long id) {
        SolicitacaoAcesso s = repo.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Solicitacao nao encontrada"));
        if (!s.getMorador().getId().equals(morador.getId())) {
            throw new ResourceNotFoundException("Solicitacao nao encontrada");
        }
        if (s.getStatus() != StatusSolicitacao.PENDENTE) {
            throw ConviteException.regra(HttpStatus.CONFLICT, "SOLICITACAO_JA_DECIDIDA", "Esta solicitacao ja foi respondida");
        }
        return s;
    }

    private Usuario convidado(String login) {
        Usuario u = usuarios.findByEmail(login)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));
        if (u.getPerfil() != Perfil.CONVIDADO) {
            throw ConviteException.regra(HttpStatus.FORBIDDEN, "ACESSO_NEGADO", "Apenas convidados podem fazer esta solicitacao");
        }
        return u;
    }

    private static String limpar(String texto, int max) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String t = texto.trim();
        return t.length() > max ? t.substring(0, max) : t;
    }
}
