package br.mainpass.acesso.morador.dto;

import br.mainpass.acesso.morador.validacao.CpfValido;
import br.mainpass.acesso.morador.validacao.TelefoneValido;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** O morador NUNCA e informado aqui: vem do token. Campos desconhecidos (ex.: moradorId) sao ignorados. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record CadastrarConvidadoRequest(
        @NotBlank(message = "Informe o e-mail") @Email(message = "E-mail invalido") @Size(max = 160) String email,
        @NotBlank(message = "Informe o CPF") @CpfValido String cpf,
        @NotBlank(message = "Informe o telefone") @TelefoneValido String telefone) {
}
