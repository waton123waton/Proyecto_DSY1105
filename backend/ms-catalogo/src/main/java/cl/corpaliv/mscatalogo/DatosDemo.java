package cl.corpaliv.mscatalogo;

import cl.corpaliv.mscatalogo.model.Producto;
import cl.corpaliv.mscatalogo.repository.ProductoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Carga registros demostrativos la primera vez, cuando la tabla está vacía. */
@Configuration
public class DatosDemo {

    @Bean
    CommandLineRunner cargarDatosDemo(ProductoRepository repo) {
        return args -> {
            if (repo.count() > 0) return;
            repo.save(crear("Libreta Alba Lab", "Productos", "Producto demostrativo con impacto social.", 4500, 10));
            repo.save(crear("Taller de capacitación", "Servicios", "Servicio demostrativo de formación.", 15000, 5));
            repo.save(crear("Jornada para empresas", "Empresas", "Iniciativa demostrativa de responsabilidad social.", 50000, 2));
        };
    }

    private Producto crear(String nombre, String categoria, String descripcion, int precio, int stock) {
        Producto nuevo = new Producto();
        nuevo.setNombre(nombre);
        nuevo.setCategoria(categoria);
        nuevo.setDescripcion(descripcion);
        nuevo.setPrecio(precio);
        nuevo.setStock(stock);
        return nuevo;
    }
}
