package cl.corpaliv.msusuarios.controller;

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
}
