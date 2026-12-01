package cl.corpaliv.msimpacto;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:impacto_test")
@AutoConfigureMockMvc
class IndicadorTest {
    @Autowired MockMvc http;
    @Autowired ObjectMapper json;
    private static final String BASE = "/api/indicadores";
    private static final String EJEMPLO = """
            {"nombre":"Personas beneficiadas","anio":2026,"cantidad":25}
            """;

    @Test void cicloCompleto() throws Exception {
        var respuesta = http.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(EJEMPLO))
                .andExpect(status().isCreated()).andReturn().getResponse();
        String ruta = BASE + "/" + json.readTree(respuesta.getContentAsByteArray()).get("id").asLong();
        http.perform(get(ruta)).andExpect(jsonPath("$.cantidad").value(25));
        http.perform(put(ruta).contentType(MediaType.APPLICATION_JSON).content(EJEMPLO.replace("25", "30")))
                .andExpect(status().isOk());
        http.perform(get(ruta)).andExpect(jsonPath("$.cantidad").value(30));
        http.perform(delete(ruta)).andExpect(status().isNoContent());
        http.perform(get(ruta)).andExpect(status().isNotFound());
    }

    @Test void rechazaCantidadNegativa() throws Exception {
        http.perform(post(BASE).contentType(MediaType.APPLICATION_JSON).content(EJEMPLO.replace("25", "-1")))
                .andExpect(status().isBadRequest());
    }
}
