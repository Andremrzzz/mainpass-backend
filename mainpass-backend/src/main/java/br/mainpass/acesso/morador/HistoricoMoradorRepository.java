package br.mainpass.acesso.morador;

import br.mainpass.acesso.registro.RegistroAcesso;
import java.util.Collection;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Repositorio proprio (nao mexe no RegistroAcessoRepository existente). */
public interface HistoricoMoradorRepository extends JpaRepository<RegistroAcesso, Long> {

    // ASSUMIDO: RegistroAcesso#usuario (o mesmo atributo usado por findByUsuarioId)
    Page<RegistroAcesso> findByUsuarioIdIn(Collection<Long> usuarioIds, Pageable pageable);

    @Query("select v.convidado.id from MoradorConvidado v where v.morador.id = :moradorId and v.ativo = true")
    List<Long> convidadosVinculados(@Param("moradorId") Long moradorId);

    @Query("select distinct c.convidado.id from Convite c where c.morador.id = :moradorId")
    List<Long> convidadosComConvite(@Param("moradorId") Long moradorId);
}
