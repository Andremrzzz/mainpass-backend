package br.mainpass.acesso.portaria.dto;

import br.mainpass.acesso.usuario.Usuario;

public record PromocaoResponse(Long id, String nome, String email, String perfil, String bloco, String unidade) {

    public static PromocaoResponse from(Usuario u) {
        return new PromocaoResponse(u.getId(), u.getNome(), u.getEmail(), u.getPerfil().name(), u.getBloco(), u.getUnidade());
    }
}
