package cl.corpaliv.msprogramas.repository;

import cl.corpaliv.msprogramas.model.Programa;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgramaRepository extends JpaRepository<Programa, Long> {
}
