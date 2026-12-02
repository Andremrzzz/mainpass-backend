package br.mainpass.acesso.morador;

import br.mainpass.acesso.usuario.Usuario;
import jakarta.persistence.*;
import java.time.Instant;

/** Vinculo oficial entre um morador (Perfil.USUARIO) e um convidado (Perfil.CONVIDADO). */
@Entity
@Table(name = "morador_convidado")
public class MoradorConvidado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "morador_id", nullable = false)
    private Usuario morador;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "convidado_id", nullable = false)
    private Usuario convidado;

    @Column(nullable = false)
    private boolean ativo = true;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm = Instant.now();

    protected MoradorConvidado() {
    }

    public MoradorConvidado(Usuario morador, Usuario convidado) {
        this.morador = morador;
        this.convidado = convidado;
    }

    public Long getId() { return id; }
    public Usuario getMorador() { return morador; }
    public Usuario getConvidado() { return convidado; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }
    public Instant getCriadoEm() { return criadoEm; }
    public void setCriadoEm(Instant criadoEm) { this.criadoEm = criadoEm; }
}
