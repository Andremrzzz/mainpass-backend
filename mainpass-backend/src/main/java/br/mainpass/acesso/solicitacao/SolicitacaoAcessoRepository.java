package br.mainpass.acesso.solicitacao;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SolicitacaoAcessoRepository extends JpaRepository<SolicitacaoAcesso, Long> {

    @EntityGraph(attributePaths = {"convidado", "ambiente", "convite"})
    @Query("select s from SolicitacaoAcesso s where s.morador.id = :moradorId order by s.criadoEm desc, s.id desc")
    List<SolicitacaoAcesso> listarDoMorador(@Param("moradorId") Long moradorId, Pageable pageable);

    @EntityGraph(attributePaths = {"convidado", "ambiente", "convite"})
    @Query("select s from SolicitacaoAcesso s where s.morador.id = :moradorId and s.status = :status order by s.criadoEm desc, s.id desc")
    List<SolicitacaoAcesso> listarDoMoradorPorStatus(@Param("moradorId") Long moradorId,
                                                     @Param("status") StatusSolicitacao status, Pageable pageable);

    @EntityGraph(attributePaths = {"convidado", "ambiente", "convite"})
    @Query("select s from SolicitacaoAcesso s where s.convidado.id = :convidadoId order by s.criadoEm desc, s.id desc")
    List<SolicitacaoAcesso> listarDoConvidado(@Param("convidadoId") Long convidadoId, Pageable pageable);

    long countByMoradorIdAndStatus(Long moradorId, StatusSolicitacao status);

    long countByConvidadoIdAndStatus(Long convidadoId, StatusSolicitacao status);

    boolean existsByConviteIdAndTipoAndStatus(Long conviteId, TipoSolicitacao tipo, StatusSolicitacao status);

    /** Bloqueia a linha: dois cliques/abas nao decidem a mesma solicitacao duas vezes. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select s from SolicitacaoAcesso s where s.id = :id")
    Optional<SolicitacaoAcesso> findByIdForUpdate(@Param("id") Long id);
}
