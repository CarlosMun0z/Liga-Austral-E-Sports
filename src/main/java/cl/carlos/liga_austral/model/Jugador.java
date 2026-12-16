package cl.carlos.liga_austral.model;

import java.util.List;

public class Jugador extends Competidor implements Patrocinable{
    public static final String TIPO = "Jugador";
    public static final String PREFIJO = "JUG";
    public static final List<String> JUEGOS = List.of("Fortnite", "EA Sports FC", "Street Fighter 6", "Clash Royale");
    public static final List<String> PLATAFORMAS = List.of("PC","PlayStation","Xbox","Nintendo Switch");
    public static final int EDAD_MINIMA=16;
    public static final int EDAD_MAXIMA=45;
    private static final double COSTO_BASE=8000;
    private static final double RECARGO_PATROCINIO= 0.30;

    private int edad;
    private String plataforma;
    private boolean patrocinado;

    public Jugador(String codigo, String nombre, String juego, int victorias, Organizacion organizacion, int edad, String plataforma, boolean patrocinado){
        super(codigo, nombre, juego, victorias,organizacion);
        setEdad(edad);
        setPlataforma(plataforma);
        this.patrocinado=patrocinado;
    }
    public int getEdad(){
        return edad;
    }
    public void setEdad(int edad){
        if(edad < EDAD_MINIMA || edad>EDAD_MAXIMA){
            throw new IllegalArgumentException("La edad debe estar entre 16 y 45 años para poder participar");
        }
        this.edad=edad;
    }
    public String getPlataforma(){
        return plataforma;
    }
    public void setPlataforma(String plataforma){
        if(plataforma==null || !PLATAFORMAS.contains(plataforma)){
            throw new IllegalArgumentException("Selecciona una plataforma de la lista: " + String.join(", ", PLATAFORMAS) + ".");
        }
        this.plataforma=plataforma;
    }
    @Override
    public boolean isPatrocinado(){
        return patrocinado;
    }
    @Override
    public void setPatrocinado(boolean patrocinado) {
        this.patrocinado = patrocinado;
    }
    @Override
    public double getRecargoPatrocinio() {
        return RECARGO_PATROCINIO;
    }
    @Override
    public String getTipo(){
        return TIPO;
    }
    @Override
    public String getPrefijoCodigo(){
        return PREFIJO;
    }
    @Override
    public List<String> getJuegosPermitidos() {
        return JUEGOS;
    }
    @Override
    public double calcularCostoInscripcion(){
        double costo = COSTO_BASE;
        if(patrocinado){
            costo += COSTO_BASE * RECARGO_PATROCINIO;
        }
        return costo;
    }
}
