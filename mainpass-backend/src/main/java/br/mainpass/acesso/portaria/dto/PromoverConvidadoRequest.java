package br.mainpass.acesso.portaria.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@JsonIgnoreProperties(ignoreUnknown = true)
public record PromoverConvidadoRequest(
        @NotBlank(message = "Informe o bloco") @Size(max = 20) String bloco,
        @NotBlank(message = "Informe a unidade/apartamento") @Size(max = 20) String unidade) {
}
