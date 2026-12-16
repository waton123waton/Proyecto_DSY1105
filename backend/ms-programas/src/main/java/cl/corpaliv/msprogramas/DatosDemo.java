package cl.corpaliv.msprogramas;

import cl.corpaliv.msprogramas.model.Programa;
import cl.corpaliv.msprogramas.repository.ProgramaRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Carga registros demostrativos la primera vez, cuando la tabla está vacía. */
@Configuration
public class DatosDemo {

    @Bean
    CommandLineRunner cargarDatosDemo(ProgramaRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(crear("Formación y preparación laboral", "Presencial",
                    "Desarrollo de habilidades, autonomía y preparación para el empleo.", 20));
            repo.save(crear("Red Sociolaboral Alba Lab", "Híbrida",
                    "Participación, producción y comercialización de productos con impacto social.", 15));
            repo.save(crear("Vinculación con empresas", "En línea",
                    "Colaboración con empresas, familias y donantes para fortalecer la inclusión.", 10));
        };
    }

    private Programa crear(String titulo, String modalidad, String descripcion, int cupos) {
        Programa nuevo = new Programa();
        nuevo.setTitulo(titulo);
        nuevo.setModalidad(modalidad);
        nuevo.setDescripcion(descripcion);
        nuevo.setCupos(cupos);
        return nuevo;
    }
}
