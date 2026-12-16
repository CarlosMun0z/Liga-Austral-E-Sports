package cl.carlos.liga_austral.dao;

import cl.carlos.liga_austral.model.Competidor;
import java.util.List;

public interface CompetidorDAO {
    List<Competidor> obtenerTodos() throws PersistenciaException;
    void insertar(Competidor competidor) throws PersistenciaException;
    void actualizar(Competidor competidor) throws PersistenciaException;
    void eliminar(int id) throws PersistenciaException;
}
