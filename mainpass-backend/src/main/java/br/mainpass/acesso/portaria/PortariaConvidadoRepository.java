package br.mainpass.acesso.portaria;

import br.mainpass.acesso.usuario.Perfil;
import br.mainpass.acesso.usuario.Usuario;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Busca de convidados para a portaria (repositorio proprio). `texto`/`cpf` ja chegam como padroes LIKE. */
public interface PortariaConvidadoRepository extends JpaRepository<Usuario, Long> {

    @Query("""
            select u from Usuario u
            where u.perfil = :perfil
              and (lower(u.nome) like :texto
                   or lower(u.email) like :texto
                   or replace(replace(coalesce(u.cpf, ''), '.', ''), '-', '') like :cpf)
            """)
    Page<Usuario> buscar(@Param("perfil") Perfil perfil, @Param("texto") String texto,
                         @Param("cpf") String cpf, Pageable pageable);
}
