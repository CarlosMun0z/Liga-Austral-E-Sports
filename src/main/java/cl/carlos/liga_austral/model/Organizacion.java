package cl.carlos.liga_austral.model;

import java.util.ArrayList;
import java.util.List;

public class Organizacion {
    public static final List<String> CIUDADES = List.of("Temuco", "Valdivia", "Osorno", "Puerto Montt", "Punta Arenas");

    private int id;
    private String nombre;
    private String ciudad;
    private String telefono;
    private final List<Competidor> competidores = new ArrayList<>();

    public Organizacion(String nombre, String ciudad, String telefono) {
        setNombre(nombre);
        setCiudad(ciudad);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre de la organización no puede estar vacío.");
        }
        if (nombre.trim().length() < 3 ||  nombre.trim().length() > 40) {
            throw new IllegalArgumentException("El nombre de la organización debe tener entre 3 y 40 caracteres.");
        }
        this.nombre = nombre.trim();
    }

    public String getCiudad() {
        return ciudad;
    }

    public void setCiudad(String ciudad) {
        if(ciudad == null || !CIUDADES.contains(ciudad)) {
            throw new IllegalArgumentException("Selecciona una ciudad de la lista: "
                    + String.join(", ", CIUDADES) + ".");
        }
        this.ciudad = ciudad;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("9\\d{8}")) {
            throw new IllegalArgumentException("El teléfono debe tener 9 dígitos y empezar con 9 (ej: 912345678).");
        }
        this.telefono = telefono.trim();
    }

    public List<Competidor> getCompetidores() {
        return List.copyOf(competidores);
    }

    public void agregarCompetidor(Competidor competidor) {
        competidores.add(competidor);
    }

    @Override
    public String toString() {
        return nombre + " (" + ciudad + ")";
    }
}
