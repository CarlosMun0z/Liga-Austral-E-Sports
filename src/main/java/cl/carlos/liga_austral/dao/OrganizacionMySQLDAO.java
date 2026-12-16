package cl.carlos.liga_austral.dao;

import cl.carlos.liga_austral.conexion.ConexionBD;
import cl.carlos.liga_austral.model.Organizacion;
import com.mysql.cj.jdbc.result.ResultSetImpl;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OrganizacionMySQLDAO implements OrganizacionDAO {
    private static final int ERROR_DUPLICADO = 1602;

    private PersistenciaException error(String operacion,Exception causa){
        String ayuda = "Revisa los datos y la configuracion de MySQL ("+causa.getMessage()+")";
        if (causa instanceof SQLException sql && sql.getSQLState() != null && sql.getSQLState().startsWith("08")) {
            ayuda = "No hay conexion con MySQL. Verifica que este iniciado en Laragon.";
        } else if (causa instanceof SQLException sql && sql.getErrorCode() == ERROR_DUPLICADO) {
            ayuda = "Ya existe una organizacion con ese nombre";
        }
        return new PersistenciaException("No se pudo"+operacion+". "+ayuda, causa);
    }

    @Override
    public List<Organizacion> listar() throws PersistenciaException {
        String sql = "SELECT id,nombre,ciudad,telefono FROM organizacion ORDER BY nombre";
        List<Organizacion> organizaciones = new ArrayList<>();
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement sentencia = conexion.prepareStatement(sql);
            ResultSet filas = sentencia.executeQuery()){
            while (filas.next()){
                Organizacion organizacion = new Organizacion(filas.getString("nombre"),
                        filas.getString("ciudad"),filas.getString("telefono"));
                organizacion.setId(filas.getInt("id"));
                organizaciones.add(organizacion);
            }

        } catch (SQLException | IllegalArgumentException e) {
            throw error("cargar las organizaciones",e);
        }
        return organizaciones;
    }

    @Override
    public void insertar(Organizacion organizacion) throws PersistenciaException {
        String sql = "INSERT INTO organizacion(nombre,ciudad,telefono) VALUES(?,?,?)";
        try (Connection conexion = ConexionBD.getConnection();
            PreparedStatement sentencia = conexion.prepareStatement(sql,Statement.RETURN_GENERATED_KEYS)){
            sentencia.setString(1,organizacion.getNombre());
            sentencia.setString(2,organizacion.getCiudad());
            sentencia.setString(3,organizacion.getTelefono());
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new PersistenciaException("No se obtuvo el id de la organizacion.");
                }
                organizacion.setId(claves.getInt(1));
            }
        } catch (SQLException e) {
            throw error("registrar la organizacion",e);
        }
    }
}
