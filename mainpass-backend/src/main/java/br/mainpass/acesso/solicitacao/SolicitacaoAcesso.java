package br.mainpass.acesso.solicitacao;

import br.mainpass.acesso.ambiente.Ambiente;
import br.mainpass.acesso.convite.Convite;
import br.mainpass.acesso.usuario.Usuario;
import jakarta.persistence.*;
import java.time.Instant;

/** Pedido de um convidado ao seu morador anfitriao. Aprovado -> gera/estende um convite (que segue para a portaria). */
@Entity
@Table(name = "solicitacao_acesso")
public class SolicitacaoAcesso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private TipoSolicitacao tipo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private StatusSolicitacao status = StatusSolicitacao.PENDENTE;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "morador_id", nullable = false)
    private Usuario morador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "convidado_id", nullable = false)
    private Usuario convidado;

    /** RENOVACAO: o convite a renovar. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "convite_id")
    private Convite convite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ambiente_id")
    private Ambiente ambiente;

    @Column(name = "data_inicio")
    private Instant dataInicio;

    @Column(name = "data_fim")
    private Instant dataFim;

    @Column(length = 300)
    private String motivo;

    @Column(name = "motivo_recusa", length = 255)
    private String motivoRecusa;

    /** ACESSO aprovado: convite criado a partir desta solicitacao. */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "convite_gerado_id")
    private Convite conviteGerado;

    @Column(name = "decidido_em")
    private Instant decididoEm;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private Instant criadoEm;

    protected SolicitacaoAcesso() {
    }

    public static SolicitacaoAcesso acesso(Usuario morador, Usuario convidado, Ambiente ambiente,
                                           Instant inicio, Instant fim, String motivo) {
        SolicitacaoAcesso s = new SolicitacaoAcesso();
        s.tipo = TipoSolicitacao.ACESSO;
        s.morador = morador;
        s.convidado = convidado;
        s.ambiente = ambiente;
        s.dataInicio = inicio;
        s.dataFim = fim;
        s.motivo = motivo;
        return s;
    }

    public static SolicitacaoAcesso renovacao(Usuario morador, Usuario convidado, Convite convite, Instant novoFim, String motivo) {
        SolicitacaoAcesso s = new SolicitacaoAcesso();
        s.tipo = TipoSolicitacao.RENOVACAO;
        s.morador = morador;
        s.convidado = convidado;
        s.convite = convite;
        s.ambiente = convite.getAmbiente();
        s.dataInicio = convite.getDataInicio();
        s.dataFim = novoFim;
        s.motivo = motivo;
        return s;
    }

    @PrePersist
    void aoCriar() {
        if (criadoEm == null) {
            criadoEm = Instant.now();
        }
    }

    public void aprovar(Convite gerado, Instant agora) {
        status = StatusSolicitacao.APROVADA;
        conviteGerado = gerado;
        decididoEm = agora;
        motivoRecusa = null;
    }

    public void recusar(String motivo, Instant agora) {
        status = StatusSolicitacao.RECUSADA;
        motivoRecusa = motivo;
        decididoEm = agora;
    }

    public Long getId() { return id; }
    public TipoSolicitacao getTipo() { return tipo; }
    public StatusSolicitacao getStatus() { return status; }
    public Usuario getMorador() { return morador; }
    public Usuario getConvidado() { return convidado; }
    public Convite getConvite() { return convite; }
    public Ambiente getAmbiente() { return ambiente; }
    public Instant getDataInicio() { return dataInicio; }
    public Instant getDataFim() { return dataFim; }
    public String getMotivo() { return motivo; }
    public String getMotivoRecusa() { return motivoRecusa; }
    public Convite getConviteGerado() { return conviteGerado; }
    public Instant getDecididoEm() { return decididoEm; }
    public Instant getCriadoEm() { return criadoEm; }
}
