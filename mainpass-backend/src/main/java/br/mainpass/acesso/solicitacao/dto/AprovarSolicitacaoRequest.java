package br.mainpass.acesso.solicitacao.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import java.time.Instant;

/** Tudo opcional: o morador pode aprovar como veio ou editar ambiente/janela antes de encaminhar a portaria. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record AprovarSolicitacaoRequest(
        Long ambienteId,
        Instant dataInicio,
        Instant dataFim,
        @Min(1) @Max(10) Integer usosMax,
        @Min(0) @Max(10) Integer usosAdicionais) {
}
