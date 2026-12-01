package cl.corpaliv.msprogramas.controller;

import cl.corpaliv.msprogramas.model.Programa;
import cl.corpaliv.msprogramas.repository.ProgramaRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/programas")
public class ProgramaController {

    private final ProgramaRepository repo;

    public ProgramaController(ProgramaRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Programa> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Programa> obtenerPorId(@PathVariable Long id) {
        return repo.findById(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<Programa> crear(@Valid @RequestBody Programa programa) {
        programa.setId(null);
        return ResponseEntity.status(HttpStatus.CREATED).body(repo.save(programa));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Programa> actualizar(@PathVariable Long id, @Valid @RequestBody Programa datos) {
        return repo.findById(id).map(p -> {
            p.setTitulo(datos.getTitulo());
            p.setModalidad(datos.getModalidad());
            p.setDescripcion(datos.getDescripcion());
            p.setCupos(datos.getCupos());
            p.setActivo(datos.getActivo());
            return ResponseEntity.ok(repo.save(p));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
