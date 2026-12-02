package br.mainpass.acesso.morador.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.Instant;

/** Emissao direta para um convidado OFICIAL. O morador nunca vem no corpo: e o dono do token. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record EmitirConviteRequest(
        @NotNull Long convidadoId,
        Long ambienteId, // opcional
        /** Opcional: padrao = agora. */
        Instant dataInicio,
        @NotNull Instant dataFim,
        @Min(1) @Max(10) Integer usosMax,
        @Size(max = 255) String observacao) {
}
