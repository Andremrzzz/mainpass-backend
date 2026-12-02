package br.mainpass.acesso.solicitacao.dto;

import br.mainpass.acesso.solicitacao.SolicitacaoAcesso;
import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record SolicitacaoResponse(
        Long id,
        String tipo,
        String status,
        Long convidadoId,
        String convidadoNome,
        String convidadoEmail,
        String convidadoTelefone,
        Long moradorId,
        String moradorNome,
        Long conviteId,
        Long ambienteId,
        String ambienteNome,
        Instant dataInicio,
        Instant dataFim,
        String motivo,
        String motivoRecusa,
        Long conviteGeradoId,
        Instant criadoEm,
        Instant decididoEm) {

    public static SolicitacaoResponse from(SolicitacaoAcesso s) {
        var amb = s.getAmbiente();
        return new SolicitacaoResponse(
                s.getId(), s.getTipo().name(), s.getStatus().name(),
                s.getConvidado().getId(), s.getConvidado().getNome(), s.getConvidado().getEmail(), s.getConvidado().getTelefone(),
                s.getMorador().getId(), s.getMorador().getNome(),
                s.getConvite() == null ? null : s.getConvite().getId(),
                amb == null ? null : amb.getId(),
                amb == null ? null : amb.getNome(), // ASSUMIDO: Ambiente#getNome()
                s.getDataInicio(), s.getDataFim(), s.getMotivo(), s.getMotivoRecusa(),
                s.getConviteGerado() == null ? null : s.getConviteGerado().getId(),
                s.getCriadoEm(), s.getDecididoEm());
    }
}
