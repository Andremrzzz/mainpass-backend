package br.mainpass.acesso.morador;

import br.mainpass.acesso.ambiente.Ambiente;
import br.mainpass.acesso.morador.dto.HistoricoMoradorResponse;
import br.mainpass.acesso.registro.RegistroAcesso;
import br.mainpass.acesso.usuario.Usuario;
import java.util.HashSet;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Historico do morador (token): as proprias entradas + as dos convidados vinculados a ele. Nunca de terceiros. */
@Service
public class HistoricoMoradorService {

    private static final int MAX_POR_PAGINA = 50;

    private final HistoricoMoradorRepository registros;
    private final MoradorConvidadoService moradores;

    public HistoricoMoradorService(HistoricoMoradorRepository registros, MoradorConvidadoService moradores) {
        this.registros = registros;
        this.moradores = moradores;
    }

    @Transactional(readOnly = true)
    public Page<HistoricoMoradorResponse> listar(String loginMorador, int pagina, int tamanho) {
        Usuario morador = moradores.exigirMorador(loginMorador);
        Set<Long> pessoas = new HashSet<>(registros.convidadosVinculados(morador.getId()));
        pessoas.addAll(registros.convidadosComConvite(morador.getId()));
        pessoas.add(morador.getId());

        var pageable = PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamanho, 1), MAX_POR_PAGINA),
                Sort.by(Sort.Direction.DESC, "dataHora"));
        return registros.findByUsuarioIdIn(pessoas, pageable).map(r -> paraResposta(r, morador.getId()));
    }

    private HistoricoMoradorResponse paraResposta(RegistroAcesso r, Long moradorId) {
        String resultado = r.getResultado().name(); // mesma regra do historico do convidado
        boolean autorizado = resultado.startsWith("AUTORIZ") || resultado.startsWith("PERMIT");
        Ambiente ambiente = r.getAmbiente();
        Usuario pessoa = r.getUsuario(); // ASSUMIDO: RegistroAcesso#getUsuario()
        return new HistoricoMoradorResponse(
                r.getId(), r.getDataHora(),
                pessoa == null ? null : pessoa.getId(),
                pessoa == null ? null : pessoa.getNome(),
                pessoa != null && pessoa.getId().equals(moradorId),
                ambiente == null ? null : ambiente.getNome(),
                autorizado ? "AUTORIZADO" : "NEGADO",
                r.getMotivo() == null ? null : r.getMotivo().name());
    }
}
