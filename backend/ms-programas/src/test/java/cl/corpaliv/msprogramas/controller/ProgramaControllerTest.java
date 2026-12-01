package cl.corpaliv.msprogramas.controller;

import cl.corpaliv.msprogramas.model.Programa;
import cl.corpaliv.msprogramas.repository.ProgramaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProgramaController.class)
class ProgramaControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private ProgramaRepository repo;

    @Test
    void crearPrograma_retorna201() throws Exception {
        Programa p = new Programa();
        p.setId(1L);
        p.setTitulo("Inclusión Laboral");
        p.setModalidad("Presencial");
        p.setCupos(20);

        when(repo.save(any(Programa.class))).thenReturn(p);

        mockMvc.perform(post("/api/programas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(p)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Inclusión Laboral"));
    }

    @Test
    void listarProgramas_retorna200() throws Exception {
        when(repo.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/api/programas")).andExpect(status().isOk());
    }
}
