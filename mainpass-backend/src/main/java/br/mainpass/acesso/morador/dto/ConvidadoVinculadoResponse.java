package br.mainpass.acesso.morador.dto;

import br.mainpass.acesso.morador.MoradorConvidado;
import br.mainpass.acesso.morador.validacao.Documentos;
import br.mainpass.acesso.usuario.Usuario;
import java.time.Instant;

/** Convidado oficial do morador. Sem senha/hash; CPF parcialmente oculto. */
public record ConvidadoVinculadoResponse(
        Long vinculoId,
        Long convidadoId,
        String nome,
        String email,
        String cpf,
        /** CPF completo (so digitos): devolvido apenas ao morador dono do vinculo, para pre-preencher convites. */
        String cpfCompleto,
        String telefone,
        Instant vinculadoEm) {

    public static ConvidadoVinculadoResponse from(MoradorConvidado v) {
        Usuario c = v.getConvidado();
        return new ConvidadoVinculadoResponse(v.getId(), c.getId(), c.getNome(), c.getEmail(),
                Documentos.cpfOculto(c.getCpf()), Documentos.somenteDigitos(c.getCpf()), c.getTelefone(), v.getCriadoEm());
    }
}
