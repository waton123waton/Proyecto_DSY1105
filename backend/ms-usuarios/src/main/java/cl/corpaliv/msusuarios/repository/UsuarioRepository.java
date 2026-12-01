package cl.corpaliv.msusuarios.repository;

import cl.corpaliv.msusuarios.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    @Query("""
            select count(u) from Usuario u
            where upper(replace(replace(replace(u.rut, '.', ''), '-', ''), ' ', '')) = :rut
              and (:id is null or u.id <> :id)
            """)
    long contarPorRut(@Param("rut") String rut, @Param("id") Long id);
}
