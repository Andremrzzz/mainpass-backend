package br.mainpass.acesso.portaria;

import br.mainpass.acesso.common.exception.ResourceNotFoundException;
import br.mainpass.acesso.convite.ConviteException;
import br.mainpass.acesso.portaria.dto.ConvidadoPortariaResponse;
import br.mainpass.acesso.portaria.dto.PromocaoResponse;
import br.mainpass.acesso.portaria.dto.PromoverConvidadoRequest;
import br.mainpass.acesso.usuario.Perfil;
import br.mainpass.acesso.usuario.Usuario;
import java.util.Locale;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Portaria: lista convidados e promove CONVIDADO -> MORADOR (USUARIO) vinculando-o a bloco/unidade. */
@Service
public class PortariaPromocaoService {

    private final PortariaConvidadoRepository repo;

    public PortariaPromocaoService(PortariaConvidadoRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public Page<ConvidadoPortariaResponse> listar(String busca, int pagina, int tamanho) {
        String termo = busca == null ? "" : busca.trim().toLowerCase(Locale.ROOT);
        String digitos = termo.replaceAll("\\D", "");
        String padraoTexto = "%" + termo.replace("%", "").replace("_", "") + "%";
        String padraoCpf = digitos.length() >= 3 ? "%" + digitos + "%" : "#"; // '#' nunca casa
        var pageable = PageRequest.of(Math.max(pagina, 0), Math.min(Math.max(tamanho, 1), 50), Sort.by("nome"));
        return repo.buscar(Perfil.CONVIDADO, padraoTexto, padraoCpf, pageable).map(ConvidadoPortariaResponse::from);
    }

    @Transactional
    public PromocaoResponse promover(Long id, PromoverConvidadoRequest req) {
        Usuario u = repo.findById(id).orElseThrow(() -> new ResourceNotFoundException("Usuario nao encontrado"));
        if (u.getPerfil() != Perfil.CONVIDADO) {
            throw ConviteException.regra(HttpStatus.CONFLICT, "NAO_CONVIDADO", "Somente convidados podem ser promovidos a morador");
        }
        u.setPerfil(Perfil.USUARIO);
        u.setBloco(req.bloco().trim());
        u.setUnidade(req.unidade().trim());
        return PromocaoResponse.from(repo.save(u));
    }
}
