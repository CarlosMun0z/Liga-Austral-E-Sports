package cl.carlos.liga_austral.model;

import java.util.List;

public class Equipo extends Competidor implements Patrocinable{

    public static final String TIPO = "Equipo";
    public static final String PREFIJO = "EQP";
    public static final List<String> JUEGOS = List.of("Valorant", "League of Legends","Counter-Strike 2","Rocket League");
    public static final int INTEGRANTES_MINIMOS = 2;
    public static final int INTEGRANTES_MAXIMOS = 10;
    private static final double COSTO_POR_INTEGRANTE = 5000;
    private static final double CARGO_COACH = 10000;
    private static final double RECARGO_PATROCINIO = 0.20;

    private int integrantes;
    private boolean tieneCoach;
    private boolean patrocinado;

    public Equipo(String codigo, String nombre, String juego, int victorias, Organizacion organizacion,
                  int integrantes, boolean tieneCoach, boolean patrocinado) {
        super(codigo, nombre, juego, victorias, organizacion);
        setIntegrantes(integrantes);
        this.tieneCoach = tieneCoach;
        this.patrocinado = patrocinado;
    }

    public int getIntegrantes() { return integrantes; }
    public void setIntegrantes(int integrantes) {
        if (integrantes < INTEGRANTES_MINIMOS || integrantes > INTEGRANTES_MAXIMOS) {
            throw new IllegalArgumentException("El equipo debe tener entre 2 y 10 integrantes para poder participar.");
        }
        this.integrantes = integrantes;
    }

    public boolean isTieneCoach() { return tieneCoach; }

    public void setTieneCoach(boolean tieneCoach) {
        this.tieneCoach = tieneCoach;
    }

    @Override
    public boolean isPatrocinado() { return patrocinado; }

    @Override
    public void setPatrocinado(boolean patrocinado) {
        this.patrocinado = patrocinado;
    }

    @Override
    public double getRecargoPatrocinio() {
        return RECARGO_PATROCINIO;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public String getPrefijoCodigo() {
        return PREFIJO;
    }

    @Override
    public List<String> getJuegosPermitidos() {
        return JUEGOS;
    }

    @Override
    public double calcularCostoInscripcion() {
        double costo = COSTO_POR_INTEGRANTE * integrantes;
        if(tieneCoach) {
            costo += CARGO_COACH;
        }
        if(patrocinado) {
            costo += costo * RECARGO_PATROCINIO;
        }
        return costo;
    }
}

