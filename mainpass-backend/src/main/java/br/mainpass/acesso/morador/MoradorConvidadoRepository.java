package br.mainpass.acesso.morador;

import br.mainpass.acesso.usuario.Usuario;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface MoradorConvidadoRepository extends JpaRepository<MoradorConvidado, Long> {

    Optional<MoradorConvidado> findByMoradorIdAndConvidadoId(Long moradorId, Long convidadoId);

    @Query("select v from MoradorConvidado v join fetch v.convidado "
            + "where v.morador.id = :moradorId and v.ativo = true order by v.criadoEm desc, v.id desc")
    List<MoradorConvidado> listarAtivos(@Param("moradorId") Long moradorId);

    /** Anfitrioes (moradores) oficiais de um convidado. */
    @Query("select v from MoradorConvidado v join fetch v.morador where v.convidado.id = :convidadoId and v.ativo = true order by v.criadoEm desc")
    List<MoradorConvidado> anfitrioes(@Param("convidadoId") Long convidadoId);

    /** Busca por CPF nas duas formas ja gravadas no banco (so digitos ou 000.000.000-00), sem mexer no UsuarioRepository. */
    @Query("select u from Usuario u where u.cpf in :cpfs")
    List<Usuario> buscarPorCpf(@Param("cpfs") Collection<String> cpfs);
}
