package cl.corpaliv.msusuarios.controller;

import cl.corpaliv.msusuarios.model.Usuario;
import cl.corpaliv.msusuarios.repository.UsuarioRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Locale;
import java.util.Map;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioRepository repo;
    private final org.springframework.security.crypto.password.Pbkdf2PasswordEncoder claves =
        org.springframework.security.crypto.password.Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    private static final String FORMATO = "{pbkdf2}";

    private String codificar(String clave) {
        return FORMATO + claves.encode(clave);
    }

    private boolean validarClave(Usuario usuario, String clave) {
        if (clave == null) return false;
        String guardada = usuario.getPassword();
        if (guardada.startsWith(FORMATO))
            return claves.matches(clave, guardada.substring(FORMATO.length()));
        // Las cuentas de la primera versión del kit se actualizan al iniciar sesión.
        if (!guardada.equals(clave)) return false;
        usuario.setPassword(codificar(clave));
        repo.save(usuario);
        return true;
    }

    public UsuarioController(UsuarioRepository repo) {
        this.repo = repo;
    }

    @GetMapping
    public List<Usuario> listar() {
        return repo.findAll();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Usuario> obtenerPorId(@PathVariable Long id) {
        return repo.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    private ResponseEntity<?> conflicto(String codigo, String mensaje) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("codigo", codigo, "mensaje", mensaje));
    }

    private ResponseEntity<?> comprobarDuplicado(Usuario datos, Long id) {
        datos.setCorreo(datos.getCorreo().trim().toLowerCase(Locale.ROOT));
        if (repo.findByCorreoIgnoreCase(datos.getCorreo()).filter(u -> !u.getId().equals(id)).isPresent()) {
            return conflicto("CORREO_EXISTENTE", "El correo ya se encuentra registrado");
        }
        String rut = datos.getRut().replace(".", "").replace("-", "").replace(" ", "").toUpperCase(Locale.ROOT);
        if (repo.contarPorRut(rut, id) > 0) {
            return conflicto("RUT_EXISTENTE", "El RUT ya se encuentra registrado");
        }
        return null;
    }

    @PostMapping("/registro")
    public synchronized ResponseEntity<?> registrar(@Valid @RequestBody Usuario usuario) {
        var duplicado = comprobarDuplicado(usuario, null);
        if (duplicado != null) return duplicado;
        usuario.setId(null);
        usuario.setPassword(codificar(usuario.getPassword()));
        Usuario guardado = repo.save(usuario);
        return ResponseEntity.status(HttpStatus.CREATED).body(guardado);
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credenciales) {
        String correo = credenciales.get("correo");
        String password = credenciales.get("password");
        if (correo == null || password == null) return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        return repo.findByCorreoIgnoreCase(correo.trim())
                .filter(u -> validarClave(u, password))
                .<ResponseEntity<?>>map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("mensaje", "Credenciales inválidas")));
    }

    @PutMapping("/{id}")
    public synchronized ResponseEntity<?> actualizar(@PathVariable Long id, @Valid @RequestBody Usuario datos) {
        return repo.findById(id).<ResponseEntity<?>>map(u -> {
            var duplicado = comprobarDuplicado(datos, id);
            if (duplicado != null) return duplicado;
            u.setNombre(datos.getNombre());
            u.setRut(datos.getRut());
            u.setCorreo(datos.getCorreo());
            u.setPassword(codificar(datos.getPassword()));
            u.setFotoUri(datos.getFotoUri());
            return ResponseEntity.ok(repo.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
