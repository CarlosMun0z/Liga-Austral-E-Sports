package cl.carlos.liga_austral.dao;

import cl.carlos.liga_austral.model.Organizacion;

import java.util.List;

public interface OrganizacionDAO {

    List<Organizacion> listar() throws PersistenciaException;
    void insertar(Organizacion organizacion) throws PersistenciaException;
}
