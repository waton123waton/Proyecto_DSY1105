package cl.corpaliv.msusuarios.controller;

import cl.corpaliv.msusuarios.model.Rol;
import cl.corpaliv.msusuarios.model.Usuario;
import cl.corpaliv.msusuarios.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UsuarioController.class)
class UsuarioControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private UsuarioRepository repo;

    @Test
    void registrarUsuario_retorna201() throws Exception {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Enzo Muñoz");
        u.setRut("12.345.678-9");
        u.setCorreo("enzo@test.cl");
        u.setPassword("123456");

        when(repo.save(any(Usuario.class))).thenReturn(u);

        mockMvc.perform(post("/api/usuarios/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(java.util.Map.of(
                    "nombre", u.getNombre(), "rut", u.getRut(), "correo", u.getCorreo(), "password", u.getPassword()))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.password").doesNotExist())
                .andExpect(jsonPath("$.correo").value("enzo@test.cl"));
    }

    @Test
    void registroConRutRepetidoRetornaConflicto() throws Exception {
        when(repo.contarPorRut("123456785", null)).thenReturn(1L);
        mockMvc.perform(post("/api/usuarios/registro")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"nombre":"Ana","rut":"12.345.678-5","correo":"ana@example.test","password":"Prueba1234"}
                    """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("RUT_EXISTENTE"));
    }

    @Test
    void listarUsuarios_retorna200() throws Exception {
        Usuario u = new Usuario();
        u.setId(1L);
        u.setNombre("Enzo");
        when(repo.findAll()).thenReturn(List.of(u));

        mockMvc.perform(get("/api/usuarios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].nombre").value("Enzo"));
    }

    @Test
    void obtenerPorId_noExiste_retorna404() throws Exception {
        when(repo.findById(99L)).thenReturn(Optional.empty());
        mockMvc.perform(get("/api/usuarios/99"))
                .andExpect(status().isNotFound());
    }

    private Usuario cuenta(Long id, Rol rol) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombre("Ana Soto");
        u.setRut("12.345.678-5");
        u.setCorreo("ana@example.test");
        u.setPassword("Prueba1234");
        u.setRol(rol);
        when(repo.findById(id)).thenReturn(Optional.of(u));
        when(repo.findByCorreoIgnoreCase("ana@example.test")).thenReturn(Optional.of(u));
        when(repo.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        return u;
    }

    private org.springframework.test.web.servlet.ResultActions enviar(
            org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder peticion, String json) throws Exception {
        return mockMvc.perform(peticion.contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void registroIgnoraElRolEnviado() throws Exception {
        when(repo.save(any(Usuario.class))).thenAnswer(i -> i.getArgument(0));
        enviar(post("/api/usuarios/registro"), """
                {"nombre":"Ana","rut":"12.345.678-5","correo":"ana@example.test","password":"Prueba1234","rol":"ADMINISTRADOR"}
                """).andExpect(status().isCreated()).andExpect(jsonPath("$.rol").value("USUARIO"));
    }

    @Test
    void actualizarPerfilExigeLaClaveActual() throws Exception {
        cuenta(1L, Rol.USUARIO);
        enviar(put("/api/usuarios/1/perfil"), """
                {"nombre":"Ana Rojas","correo":"ana@example.test","password":"incorrecta"}
                """).andExpect(status().isUnauthorized());
        enviar(put("/api/usuarios/1/perfil"), """
                {"nombre":"Ana Rojas","correo":"ana@example.test","password":"Prueba1234"}
                """).andExpect(status().isOk()).andExpect(jsonPath("$.nombre").value("Ana Rojas"));
    }

    @Test
    void recuperarClaveCompruebaElRut() throws Exception {
        Usuario u = cuenta(1L, Rol.USUARIO);
        enviar(post("/api/usuarios/recuperar"), """
                {"correo":"ana@example.test","rut":"11.111.111-1","passwordNueva":"NuevaClave1"}
                """).andExpect(status().isNotFound());
        enviar(post("/api/usuarios/recuperar"), """
                {"correo":"ana@example.test","rut":"123456785","passwordNueva":"NuevaClave1"}
                """).andExpect(status().isNoContent());
        org.junit.jupiter.api.Assertions.assertTrue(u.getPassword().startsWith("{pbkdf2}"));
    }

    @Test
    void soloUnAdministradorCambiaRoles() throws Exception {
        Usuario u = cuenta(1L, Rol.USUARIO);
        String json = """
                {"rol":"COORDINADOR","correoAdmin":"ana@example.test","passwordAdmin":"Prueba1234"}
                """;
        enviar(put("/api/usuarios/1/rol"), json).andExpect(status().isUnauthorized());
        u.setRol(Rol.ADMINISTRADOR);
        enviar(put("/api/usuarios/1/rol"), json)
                .andExpect(status().isOk()).andExpect(jsonPath("$.rol").value("COORDINADOR"));
    }
}
