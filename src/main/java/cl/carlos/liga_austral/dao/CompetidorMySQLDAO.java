package cl.carlos.liga_austral.dao;

import cl.carlos.liga_austral.conexion.ConexionBD;
import cl.carlos.liga_austral.model.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class CompetidorMySQLDAO implements CompetidorDAO{
    private static final int JUGADOR = 1;
    private static final int EQUIPO = 2;
    private static final int ERROR_DUPLICADO = 1062;

    private PersistenciaException error(String operacion, Exception causa){
        String ayuda = "Revisa los datos y la configuracion de MySQL (" + causa.getMessage() + ")";
        if (causa instanceof SQLException sql && sql.getSQLState() != null && sql.getSQLState().startsWith("08")){
            ayuda= "No hay conexcion con MySQL. Verifica que este iniciado en Laragon.";
        }else if (causa instanceof SQLException sql && sql.getErrorCode() == ERROR_DUPLICADO){
            ayuda = sql.getMessage().contains("uq_competidor_codigo")
                    ? "Ya existe un competidor con ese código."
                    : "Ya existe un competidor con ese nombre.";
        }
        return new PersistenciaException("No se pudo " + operacion + ". " + ayuda, causa);
    }
    private void asignarDatos(PreparedStatement sentencia, Competidor competidor) throws SQLException{
        sentencia.setString(2, competidor.getCodigo());
        sentencia.setString(3, competidor.getNombre());
        sentencia.setString(4,competidor.getJuego());
        sentencia.setInt(5, competidor.getVictorias());
        sentencia.setString(6,competidor.getEstado());
        sentencia.setInt(7,competidor.getOrganizacion().getId());
        if (competidor instanceof Jugador jugador){
            sentencia.setInt(1, JUGADOR);
            sentencia.setBoolean(8,jugador.isPatrocinado());
            sentencia.setInt(9,jugador.getEdad());
            sentencia.setString(10, jugador.getPlataforma());
            sentencia.setNull(11, Types.INTEGER);
            sentencia.setNull(12,Types.BOOLEAN);
        }else if (competidor instanceof Equipo equipo){
            sentencia.setInt(1, EQUIPO);
            sentencia.setBoolean(8, equipo.isPatrocinado());
            sentencia.setNull(9,Types.INTEGER);
            sentencia.setNull(10,Types.VARCHAR);
            sentencia.setInt(11,equipo.getIntegrantes());
            sentencia.setBoolean(12,equipo.isTieneCoach());
        }else{
            throw new SQLException("Tipo de competidor no existe");
        }
    }

    private Competidor leerCompetidor(ResultSet fila, Organizacion organizacion) throws SQLException {
        String codigo = fila.getString("codigo");
        String nombre = fila.getString("nombre");
        String juego = fila.getString("juego");
        int victorias = fila.getInt("victorias");
        boolean patrocinado = fila.getBoolean("patrocinado");
        Competidor competidor = switch (fila.getInt("id_tipo")) {
            case JUGADOR -> new Jugador(codigo, nombre, juego, victorias, organizacion,
                    fila.getInt("edad"), fila.getString("plataforma"), patrocinado);
            case EQUIPO -> new Equipo(codigo, nombre, juego, victorias, organizacion,
                    fila.getInt("integrantes"), fila.getBoolean("tiene_coach"), patrocinado);
            default -> throw new SQLException("Tipo de competidor no existe");
        };
        competidor.setId(fila.getInt("id"));
        competidor.setEstado(fila.getString("estado"));
        return competidor;
    }
    @Override
    public List<Competidor> obtenerTodos() throws PersistenciaException {
        String sql = """
                SELECT c.id, c.id_tipo, c.codigo, c.nombre, c.juego, c.victorias, c.estado, c.id_organizacion,
                       c.patrocinado, c.edad, c.plataforma, c.integrantes, c.tiene_coach,
                       o.nombre AS nombre_organizacion, o.ciudad, o.telefono
                FROM competidor c JOIN organizacion o ON o.id = c.id_organizacion
                ORDER BY c.id
                """;
        List<Competidor> competidores = new ArrayList<>();
        Map<Integer, Organizacion> organizaciones = new HashMap<>();
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet filas = sentencia.executeQuery()) {
            while (filas.next()) {
                Organizacion organizacion = organizaciones.get(filas.getInt("id_organizacion"));
                if (organizacion == null) {
                    organizacion = new Organizacion(filas.getString("nombre_organizacion"),
                            filas.getString("ciudad"), filas.getString("telefono"));
                    organizacion.setId(filas.getInt("id_organizacion"));
                    organizaciones.put(organizacion.getId(), organizacion);
                }
                Competidor competidor = leerCompetidor(filas, organizacion);
                organizacion.agregarCompetidor(competidor);
                competidores.add(competidor);
            }
        } catch (SQLException | IllegalArgumentException e) {
            throw error("cargar los competidores", e);
        }
        return competidores;
    }

    @Override
    public void insertar(Competidor competidor) throws PersistenciaException {
        String sql = """
                INSERT INTO competidor(id_tipo, codigo, nombre, juego, victorias, estado, id_organizacion,
                                       patrocinado, edad, plataforma, integrantes, tiene_coach)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignarDatos(sentencia, competidor);
            sentencia.executeUpdate();
            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new PersistenciaException("No se obtuvo el id del competidor");
                }
                competidor.setId(claves.getInt(1));
            }
        } catch (SQLException e) {
            throw error("inscribir el competidor", e);
        }
    }

    @Override
    public void actualizar(Competidor competidor) throws PersistenciaException {
        String sql = """
                UPDATE competidor
                SET id_tipo=?, codigo=?, nombre=?, juego=?, victorias=?, estado=?, id_organizacion=?,
                    patrocinado=?, edad=?, plataforma=?, integrantes=?, tiene_coach=?
                WHERE id=?
                """;
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            asignarDatos(sentencia, competidor);
            sentencia.setInt(13, competidor.getId());
            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No se ha encontrado el competidor");
            }
        } catch (SQLException e) {
            throw error("actualizar el competidor", e);
        }
    }

    @Override
    public void eliminar(int id) throws PersistenciaException {
        String sql = "DELETE FROM competidor WHERE id=?";
        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setInt(1, id);
            if (sentencia.executeUpdate() == 0) {
                throw new PersistenciaException("No se ha encontrado el competidor");
            }
        } catch (SQLException e) {
            throw error("eliminar el competidor", e);
        }
    }
}
