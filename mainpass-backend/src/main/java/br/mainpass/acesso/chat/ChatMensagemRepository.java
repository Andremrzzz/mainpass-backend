package br.mainpass.acesso.chat;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ChatMensagemRepository extends JpaRepository<ChatMensagem, Long> {
    List<ChatMensagem> findTop200ByMoradorIdAndConvidadoIdOrderByIdDesc(Long moradorId, Long convidadoId);

    @Modifying
    @Query("update ChatMensagem m set m.lida = true where m.moradorId = :mid and m.convidadoId = :cid "
            + "and m.remetenteId <> :leitor and m.lida = false")
    int marcarLidas(@Param("mid") Long moradorId, @Param("cid") Long convidadoId, @Param("leitor") Long leitorId);
}
