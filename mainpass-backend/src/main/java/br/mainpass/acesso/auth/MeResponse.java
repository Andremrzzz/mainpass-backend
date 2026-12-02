package br.mainpass.acesso.auth;

import br.mainpass.acesso.usuario.Usuario;

/**
 * Sessao/perfil lidos SEMPRE do banco (nunca do token): assim que a portaria promove CONVIDADO -> MORADOR,
 * a proxima chamada ja devolve o novo perfil e a unidade. Dados do proprio usuario (CPF completo, so digitos).
 */
public record MeResponse(
        Long id,
        String nome,
        String email,
        String cpf,
        String telefone,
        String perfil,
        String role,
        String bloco,
        String unidade,
        boolean morador) {

    public static MeResponse from(Usuario u) {
        String perfil = u.getPerfil().name();
        return new MeResponse(u.getId(), u.getNome(), u.getEmail(),
                u.getCpf() == null ? null : u.getCpf().replaceAll("\\D", ""),
                u.getTelefone() == null ? null : u.getTelefone().replaceAll("\\D", ""),
                perfil, "ROLE_" + perfil, u.getBloco(), u.getUnidade(), "USUARIO".equals(perfil));
    }
}
