package cl.carlos.liga_austral.model;

import java.util.List;
import java.util.Locale;

public abstract class Competidor {
    public static final int VICTORIAS_MINIMAS = 0;
    public static final int VICTORIAS_MAXIMAS=999;
    public static final List<String> ESTADOS= List.of("Inscrito", "Confirmado", "En competencia", "Finalizado");

    private int id;
    private final String codigo;
    private String nombre;
    private String juego;
    private int victorias;
    private String estado;
    private Organizacion organizacion;

    protected Competidor(String codigo, String nombre, String juego, int victorias, Organizacion organizacion){
        this.codigo=validarCodigo(codigo);
        setNombre(nombre);
        setJuego(juego);
        setVictorias(victorias);
        setEstado(ESTADOS.get(0));
        setOrganizacion(organizacion);
    }

    public int getId(){
        return id;
    }
    public void setId(int id){
        if(id<0){
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id=id;
    }
    public String getCodigo() {
        return codigo;
    }
    private String validarCodigo(String codigo){
        String formato = getPrefijoCodigo() + "-\\d{4}";
        if (codigo == null || !codigo.trim().toUpperCase().matches(formato)){
            throw new IllegalArgumentException("El codigo debe tener el formato " + getPrefijoCodigo() + "-0000 (ej: " + getPrefijoCodigo() + "-0001).");
        }
        return codigo.trim().toUpperCase();
    }
    public String getNombre(){
        return nombre;
    }
    public void setNombre(String nombre){
        if(nombre == null || nombre.isBlank()){
            throw new IllegalArgumentException("El nombre no puede estar vacio.");
        } else if (nombre.trim().length() < 3 || nombre.trim().length() > 30) {
            throw new IllegalArgumentException("El nombre debe tener entre 3 y 30 caracteres.");
        }
        this.nombre=nombre.trim();
    }
    public String getJuego(){
        return juego;
    }
    public void setJuego(String juego){
        if (juego==null ||!getJuegosPermitidos().contains(juego)){
            throw new IllegalArgumentException("Selecciona un juego de la lista: " + String.join(", ", getJuegosPermitidos()) + ".");
        }
        this.juego=juego;
    }
    public int getVictorias(){
        return victorias;
    }
    public void setVictorias(int victorias){
        if(victorias < VICTORIAS_MINIMAS || victorias>VICTORIAS_MAXIMAS){
            throw new IllegalArgumentException("Las victorias deben estar entre 0 y 999.");
        }
        this.victorias=victorias;
    }
    public String getEstado(){
        return estado;
    }
    public void setEstado(String estado){
        if(estado==null || !ESTADOS.contains(estado)){
            throw new IllegalArgumentException("Selecciona un estado de la lista: " + String.join(", ", ESTADOS));
        }
        this.estado=estado;
    }

    public Organizacion getOrganizacion() {
        return organizacion;
    }
    public void setOrganizacion(Organizacion organizacion){
        if(organizacion == null){
            throw new IllegalArgumentException("Selecciona una organizacion o registra una nueva.");
        }
        this.organizacion=organizacion;
    }
    public abstract String getTipo();
    public abstract String getPrefijoCodigo();
    public abstract List<String> getJuegosPermitidos();
    public abstract double calcularCostoInscripcion();
}

