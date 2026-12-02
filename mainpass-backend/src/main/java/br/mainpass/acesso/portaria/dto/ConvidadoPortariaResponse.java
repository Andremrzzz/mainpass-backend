package br.mainpass.acesso.portaria.dto;

import br.mainpass.acesso.morador.validacao.Documentos;
import br.mainpass.acesso.usuario.Usuario;

/** Convidado candidato a promocao. CPF parcialmente oculto; sem senha. */
public record ConvidadoPortariaResponse(Long id, String nome, String email, String cpf, String telefone) {

    public static ConvidadoPortariaResponse from(Usuario u) {
        return new ConvidadoPortariaResponse(u.getId(), u.getNome(), u.getEmail(),
                u.getCpf() == null ? null : Documentos.cpfOculto(u.getCpf()), u.getTelefone());
    }
}
