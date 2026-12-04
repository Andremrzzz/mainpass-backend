package br.mainpass.acesso.registro.dto;

import jakarta.validation.constraints.NotBlank;

public record ValidarAcessoRequest(
        @NotBlank String token) {
}