package cl.carlos.liga_austral.model;

import java.util.List;

public abstract class Competidor {
    public static final int VICTORIAS_MINIMAS = 0;
    public static final int VICTORIAS_MAXIMAS=999;
    public static final List<String> ESTADOS= List.of("Inscrito", "Confirmado", "En competencia", "Finalizado");
}
