package br.mainpass.acesso.morador.dto;

import java.time.Instant;

/** Entrada/tentativa de acesso do morador ou de um convidado vinculado a ele. */
public record HistoricoMoradorResponse(
        Long id,
        Instant dataHora,
        Long pessoaId,
        String pessoa,
        boolean propria,
        String ambiente,
        String resultado,
        String motivo) {
}
