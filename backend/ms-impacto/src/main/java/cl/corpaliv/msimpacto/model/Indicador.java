package cl.corpaliv.msimpacto.model;

import jakarta.persistence.*;

@Entity
@Table(name = "indicadores")
public class Indicador {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 120)
    private String nombre;
    @Column(nullable = false)
    private int anio;
    @Column(nullable = false)
    private int cantidad;

    protected Indicador() {}

    public Indicador(String nombre, int anio, int cantidad) {
        actualizar(nombre, anio, cantidad);
    }

    public void actualizar(String nombre, int anio, int cantidad) {
        this.nombre = nombre.trim();
        this.anio = anio;
        this.cantidad = cantidad;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public int getAnio() { return anio; }
    public int getCantidad() { return cantidad; }
}
