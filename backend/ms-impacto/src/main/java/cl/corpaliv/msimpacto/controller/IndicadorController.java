package cl.corpaliv.msimpacto.controller;

import cl.corpaliv.msimpacto.model.Indicador;
import cl.corpaliv.msimpacto.repository.IndicadorRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/indicadores")
public class IndicadorController {
    public record Datos(@NotBlank @Size(max = 120) String nombre,
                        @NotNull @Min(1000) @Max(9999) Integer anio,
                        @NotNull @PositiveOrZero Integer cantidad) {}

    private final IndicadorRepository repo;

    public IndicadorController(IndicadorRepository repo) { this.repo = repo; }

    @GetMapping
    public List<Indicador> listar() { return repo.findAll(); }

    @GetMapping("/{id}")
    public Indicador obtener(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Indicador crear(@Valid @RequestBody Datos datos) {
        return repo.save(new Indicador(datos.nombre(), datos.anio(), datos.cantidad()));
    }

    @PutMapping("/{id}")
    @Transactional
    public Indicador editar(@PathVariable Long id, @Valid @RequestBody Datos datos) {
        Indicador indicador = obtener(id);
        indicador.actualizar(datos.nombre(), datos.anio(), datos.cantidad());
        return indicador;
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void eliminar(@PathVariable Long id) { repo.delete(obtener(id)); }
}
