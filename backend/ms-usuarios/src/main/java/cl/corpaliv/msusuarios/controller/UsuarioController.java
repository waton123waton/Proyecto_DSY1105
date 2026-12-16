package cl.corpaliv.msusuarios.controller;

import cl.corpaliv.msusuarios.model.Rol;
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
        String rut = limpiarRut(datos.getRut());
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
        // Nadie elige su propio rol al registrarse: lo asigna un administrador.
        usuario.setRol(Rol.USUARIO);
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

    // Edita los datos personales. Para confirmar la identidad exige la contraseña actual.
    @PutMapping("/{id}/perfil")
    public synchronized ResponseEntity<?> actualizarPerfil(@PathVariable Long id, @RequestBody Map<String, String> datos) {
        String nombre = texto(datos, "nombre");
        String correo = texto(datos, "correo").toLowerCase(Locale.ROOT);
        if (nombre.length() < 3 || !correo.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Nombre o correo no válido"));
        }
        return repo.findById(id).<ResponseEntity<?>>map(u -> {
            if (!validarClave(u, datos.get("password"))) return noAutorizado("La contraseña actual no es correcta");
            if (repo.findByCorreoIgnoreCase(correo).filter(otro -> !otro.getId().equals(id)).isPresent()) {
                return conflicto("CORREO_EXISTENTE", "El correo ya se encuentra registrado");
            }
            u.setNombre(nombre);
            u.setCorreo(correo);
            return ResponseEntity.ok(repo.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }

    // Versión académica: sin servidor de correo, la identidad se comprueba con correo + RUT.
    @PostMapping("/recuperar")
    public ResponseEntity<?> recuperarClave(@RequestBody Map<String, String> datos) {
        String nueva = datos.get("passwordNueva");
        if (nueva == null || nueva.length() < 8) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "La contraseña debe tener al menos 8 caracteres"));
        }
        return repo.findByCorreoIgnoreCase(texto(datos, "correo"))
                .filter(u -> limpiarRut(u.getRut()).equals(limpiarRut(texto(datos, "rut"))))
                .<ResponseEntity<?>>map(u -> {
                    u.setPassword(codificar(nueva));
                    repo.save(u);
                    return ResponseEntity.noContent().build();
                })
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("mensaje", "El correo y el RUT no coinciden con una cuenta")));
    }

    // Solo un administrador, confirmando su contraseña, puede cambiar el rol de otra cuenta.
    @PutMapping("/{id}/rol")
    public ResponseEntity<?> cambiarRol(@PathVariable Long id, @RequestBody Map<String, String> datos) {
        boolean autorizado = repo.findByCorreoIgnoreCase(texto(datos, "correoAdmin"))
                .filter(a -> a.getRol() == Rol.ADMINISTRADOR)
                .filter(a -> validarClave(a, datos.get("passwordAdmin")))
                .isPresent();
        if (!autorizado) return noAutorizado("Se requieren credenciales de administrador");
        Rol rol;
        try {
            rol = Rol.valueOf(texto(datos, "rol"));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("mensaje", "Rol no válido"));
        }
        return repo.findById(id).<ResponseEntity<?>>map(u -> {
            u.setRol(rol);
            return ResponseEntity.ok(repo.save(u));
        }).orElse(ResponseEntity.notFound().build());
    }

    private ResponseEntity<?> noAutorizado(String mensaje) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("mensaje", mensaje));
    }

    private static String texto(Map<String, String> datos, String campo) {
        String valor = datos.get(campo);
        return valor == null ? "" : valor.trim();
    }

    private static String limpiarRut(String rut) {
        return rut.replace(".", "").replace("-", "").replace(" ", "").toUpperCase(Locale.ROOT);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        if (!repo.existsById(id)) return ResponseEntity.notFound().build();
        repo.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
