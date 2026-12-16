package cl.corpaliv.msusuarios;

import cl.corpaliv.msusuarios.model.Rol;
import cl.corpaliv.msusuarios.model.Usuario;
import cl.corpaliv.msusuarios.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;

/** Crea una cuenta ficticia por rol para la demostración, solo si todavía no existe. */
@Configuration
public class DatosDemo {

    @Bean
    CommandLineRunner crearCuentasDemo(UsuarioRepository repo) {
        return args -> {
            crear(repo, "Usuario Demo", "11.111.111-1", "usuario@corpaliv.cl", Rol.USUARIO);
            crear(repo, "Voluntario Demo", "22.222.222-2", "voluntario@corpaliv.cl", Rol.VOLUNTARIO);
            crear(repo, "Coordinador Demo", "33.333.333-3", "coordinador@corpaliv.cl", Rol.COORDINADOR);
            crear(repo, "Administrador Demo", "44.444.444-4", "admin@corpaliv.cl", Rol.ADMINISTRADOR);
        };
    }

    private void crear(UsuarioRepository repo, String nombre, String rut, String correo, Rol rol) {
        if (repo.findByCorreoIgnoreCase(correo).isPresent()) return;
        Usuario u = new Usuario();
        u.setNombre(nombre);
        u.setRut(rut);
        u.setCorreo(correo);
        u.setPassword("{pbkdf2}" + Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8().encode("Corpaliv2026"));
        u.setRol(rol);
        repo.save(u);
    }
}
