package br.mainpass.acesso.solicitacao.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RecusarSolicitacaoRequest(@Size(max = 255) String motivo) {
}
