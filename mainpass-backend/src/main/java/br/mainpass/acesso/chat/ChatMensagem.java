package br.mainpass.acesso.chat;

import jakarta.persistence.*;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Mensagem real entre um morador e um convidado (par), gravada no MySQL. */
@Entity
@Table(name = "chat_mensagem")
@Getter
@Setter
@NoArgsConstructor
public class ChatMensagem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "morador_id", nullable = false)
    private Long moradorId;

    @Column(name = "convidado_id", nullable = false)
    private Long convidadoId;

    @Column(name = "remetente_id", nullable = false)
    private Long remetenteId;

    @Column(nullable = false, length = 500)
    private String texto;

    @Column(nullable = false)
    private boolean lida;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm = Instant.now();
}
