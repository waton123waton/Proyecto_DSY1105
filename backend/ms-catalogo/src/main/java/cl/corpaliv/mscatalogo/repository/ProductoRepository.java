package cl.corpaliv.mscatalogo.repository;

import cl.corpaliv.mscatalogo.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProductoRepository extends JpaRepository<Producto, Long> {
}
