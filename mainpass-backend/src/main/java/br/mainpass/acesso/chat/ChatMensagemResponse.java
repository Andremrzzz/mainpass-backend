package br.mainpass.acesso.chat;

import java.time.Instant;

/** {@code from}: "guest" = o proprio convidado, "host" = o morador (visao do convidado). */
public record ChatMensagemResponse(Long id, String from, String text, Instant ts, boolean lida) {
}
