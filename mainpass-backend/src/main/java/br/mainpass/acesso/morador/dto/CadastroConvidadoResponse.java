package br.mainpass.acesso.morador.dto;

/**
 * Resposta do POST. {@code senhaProvisoria} so vem preenchida quando a conta foi criada agora (uma unica vez,
 * nunca mais consultavel); o morador a repassa ao convidado. Troque por link de primeiro acesso por e-mail
 * quando o projeto tiver envio de e-mail.
 */
public record CadastroConvidadoResponse(ConvidadoVinculadoResponse convidado, boolean contaCriada, String senhaProvisoria) {
}
