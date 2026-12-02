package br.mainpass.acesso.auth.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Login por E-MAIL ou CPF. Sem @Email (CPF nao e e-mail): causava HTTP 400 ao logar com CPF.
 * Aceita {"login":..}, {"email":..} ou {"cpf":..}; {@link #email()} e mantido para codigo antigo.
 */
public record LoginRequest(
        @NotBlank(message = "Informe o e-mail ou CPF.")
        @Size(max = 160, message = "Login muito longo.")
        @JsonAlias({"email", "cpf", "identificador"})
        String login,
        @NotBlank(message = "Informe a senha.")
        @Size(max = 128, message = "Senha muito longa.")
        String senha) {

    /** Compatibilidade com chamadas request.email(). */
    @JsonIgnore
    public String email() {
        return login;
    }

    /** E-mail em minusculas se houver '@'; senao apenas os digitos do CPF (mascara removida). */
    @JsonIgnore
    public String loginNormalizado() {
        String v = login == null ? "" : login.trim();
        return v.contains("@") ? v.toLowerCase(java.util.Locale.ROOT) : v.replaceAll("\\D", "");
    }

    @JsonIgnore
    public boolean porEmail() {
        return login != null && login.contains("@");
    }
}
