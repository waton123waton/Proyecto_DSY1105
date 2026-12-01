package cl.corpaliv.mscatalogo.controller;

import cl.corpaliv.mscatalogo.model.Producto;
import cl.corpaliv.mscatalogo.repository.ProductoRepository;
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

@WebMvcTest(ProductoController.class)
class ProductoControllerTest {

    @Autowired private MockMvc mockMvc;
    @Autowired private ObjectMapper objectMapper;
    @MockBean private ProductoRepository repo;

    @Test
    void crearProducto_retorna201() throws Exception {
        Producto p = new Producto();
        p.setId(1L);
        p.setNombre("Libreta Alba Lab");
        p.setCategoria("Papelería");
        p.setPrecio(4500);
        p.setStock(10);

        when(repo.save(any(Producto.class))).thenReturn(p);

        mockMvc.perform(post("/api/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(p)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Libreta Alba Lab"));
    }

    @Test
    void listarProductos_retorna200() throws Exception {
        when(repo.findAll()).thenReturn(List.of());
        mockMvc.perform(get("/api/productos")).andExpect(status().isOk());
    }
}
