package br.mainpass.acesso.portaria.dto;

import br.mainpass.acesso.convite.Convite;
import java.time.Instant;

/** Linha da aba "Convites Ativos" da portaria. CPF so em digitos; o token nunca e devolvido. */
public record ConviteAtivoResponse(
        Long id,
        String convidadoNome,
        String convidadoCpf,
        String moradorNome,
        String moradorBloco,
        String moradorUnidade,
        String ambienteNome,
        Instant dataInicio,
        Instant dataFim,
        int usos,
        int usosMax) {

    public static ConviteAtivoResponse from(Convite c) {
        var g = c.getConvidado();
        var m = c.getMorador();
        return new ConviteAtivoResponse(
                c.getId(),
                g.getNome(),
                g.getCpf() == null ? null : g.getCpf().replaceAll("\\D", ""),
                m.getNome(), m.getBloco(), m.getUnidade(),
                c.getAmbiente() == null ? null : c.getAmbiente().getNome(),
                c.getDataInicio(), c.getDataFim(), c.getUsos(), c.getUsosMax());
    }
}
