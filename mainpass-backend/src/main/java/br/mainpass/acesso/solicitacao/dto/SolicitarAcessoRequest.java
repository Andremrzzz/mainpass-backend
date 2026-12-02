package br.mainpass.acesso.solicitacao.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

/** Pedido do CONVIDADO a um dos seus anfitrioes (moradores que o vincularam). */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SolicitarAcessoRequest(
        @NotNull Long moradorId,
        Long ambienteId, // opcional
        @NotNull Instant dataInicio,
        @NotNull Instant dataFim,
        @Size(max = 300) String motivo) {
}
