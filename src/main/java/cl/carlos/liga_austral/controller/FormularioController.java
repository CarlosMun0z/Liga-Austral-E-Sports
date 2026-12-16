package cl.carlos.liga_austral.controller;

import cl.carlos.liga_austral.dao.CompetidorDAO;
import cl.carlos.liga_austral.dao.CompetidorMySQLDAO;
import cl.carlos.liga_austral.dao.OrganizacionDAO;
import cl.carlos.liga_austral.dao.OrganizacionMySQLDAO;
import cl.carlos.liga_austral.dao.PersistenciaException;
import cl.carlos.liga_austral.model.Competidor;
import cl.carlos.liga_austral.model.Equipo;
import cl.carlos.liga_austral.model.Jugador;
import cl.carlos.liga_austral.model.Organizacion;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class FormularioController {

    private final CompetidorDAO dao = new CompetidorMySQLDAO();
    private final OrganizacionDAO organizacionDao = new OrganizacionMySQLDAO();

    @FXML
    private ComboBox<String> cbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtNombre;
    @FXML private ComboBox<String> cbJuego;
    @FXML private TextField txtVictorias;
    @FXML private ComboBox<String> cbEstado;
    @FXML private CheckBox chkPatrocinado;
    @FXML private TextField txtEdad;
    @FXML private ComboBox<String> cbPlataforma;
    @FXML private TextField txtIntegrantes;
    @FXML private CheckBox chkCoach;
    @FXML private ComboBox<Organizacion> cbOrganizacion;
    @FXML private TextField txtOrgNombre;
    @FXML private ComboBox<String> cbOrgCiudad;
    @FXML private TextField txtOrgTelefono;
    @FXML private Button btnRegistrar;
    @FXML private Label lblMensaje;

    private Competidor competidorEnEdicion;
    
    private String mensajeExito;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Jugador.TIPO, Equipo.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());
        cbEstado.setItems(FXCollections.observableArrayList(Competidor.ESTADOS));
        cbPlataforma.setItems(FXCollections.observableArrayList(Jugador.PLATAFORMAS));
        cbOrgCiudad.setItems(FXCollections.observableArrayList(Organizacion.CIUDADES));
        cargarOrganizaciones();
        actualizarCamposPorTipo();
    }

    public void cargarCompetidor(Competidor competidor) {
        competidorEnEdicion = competidor;
        if (competidor == null) {
            cbEstado.setValue(Competidor.ESTADOS.get(0));
            cbEstado.setDisable(true);
            return;
        }
        cbTipo.setValue(competidor.getTipo());
        cbTipo.setDisable(true);
        txtCodigo.setText(competidor.getCodigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(competidor.getNombre());
        cbJuego.setValue(competidor.getJuego());
        txtVictorias.setText(String.valueOf(competidor.getVictorias()));
        cbEstado.setValue(competidor.getEstado());
        if (competidor instanceof Jugador jugador) {
            txtEdad.setText(String.valueOf(jugador.getEdad()));
            cbPlataforma.setValue(jugador.getPlataforma());
            chkPatrocinado.setSelected(jugador.isPatrocinado());
        } else if (competidor instanceof Equipo equipo) {
            txtIntegrantes.setText(String.valueOf(equipo.getIntegrantes()));
            chkCoach.setSelected(equipo.isTieneCoach());
            chkPatrocinado.setSelected(equipo.isPatrocinado());
        }
        for (Organizacion organizacion : cbOrganizacion.getItems()) {
            if (organizacion.getId() == competidor.getOrganizacion().getId()) {
                cbOrganizacion.setValue(organizacion);
            }
        }
        btnRegistrar.setText("Guardar cambios");
        mostrarInfo("Editando a " + describir(competidor) + ". El código y el tipo no se pueden cambiar.");
    }

    public String getMensajeExito() {
        return mensajeExito;
    }

    @FXML
    private void onRegistrar() {
        Competidor competidor;
        try {
            competidor = crearCompetidorDesdeFormulario();
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
            return;
        }

        try {
            if (competidorEnEdicion == null) {
                dao.insertar(competidor);
                mensajeExito = describir(competidor) + " registrado correctamente.";
            } else {
                competidor.setId(competidorEnEdicion.getId());
                dao.actualizar(competidor);
                mensajeExito = describir(competidor) + " actualizado correctamente.";
            }
            cerrarVentana();
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    @FXML
    private void onRegistrarOrganizacion() {
        try {
            Organizacion organizacion = new Organizacion(txtOrgNombre.getText(), cbOrgCiudad.getValue(),
                    txtOrgTelefono.getText());
            organizacionDao.insertar(organizacion);
            cbOrganizacion.getItems().add(organizacion);
            cbOrganizacion.setValue(organizacion);
            txtOrgNombre.clear();
            cbOrgCiudad.setValue(null);
            txtOrgTelefono.clear();
            mostrarExito("Organización " + organizacion.getNombre() + " registrada y seleccionada.");
        } catch (IllegalArgumentException | PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void cargarOrganizaciones() {
        try {
            cbOrganizacion.setItems(FXCollections.observableArrayList(organizacionDao.listar()));
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private Competidor crearCompetidorDesdeFormulario() {
        String tipo = cbTipo.getValue();
        if (tipo == null) {
            throw new IllegalArgumentException("Selecciona el tipo de competidor.");
        }
        String codigo = txtCodigo.getText();
        String nombre = txtNombre.getText();
        String juego = cbJuego.getValue();
        int victorias = leerEntero(txtVictorias.getText(), "Las victorias deben ser un número entero.");
        Organizacion organizacion = cbOrganizacion.getValue();

        Competidor competidor;
        if (Jugador.TIPO.equals(tipo)) {
            int edad = leerEntero(txtEdad.getText(), "La edad debe ser un número entero.");
            competidor = new Jugador(codigo, nombre, juego, victorias, organizacion,
                    edad, cbPlataforma.getValue(), chkPatrocinado.isSelected());
        } else {
            int integrantes = leerEntero(txtIntegrantes.getText(), "Los integrantes deben ser un número entero.");
            competidor = new Equipo(codigo, nombre, juego, victorias, organizacion,
                    integrantes, chkCoach.isSelected(), chkPatrocinado.isSelected());
        }
        competidor.setEstado(cbEstado.getValue());
        return competidor;
    }

    private int leerEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean esJugador = Jugador.TIPO.equals(cbTipo.getValue());
        boolean esEquipo = Equipo.TIPO.equals(cbTipo.getValue());
        if (esJugador) {
            cbJuego.setItems(FXCollections.observableArrayList(Jugador.JUEGOS));
        } else if (esEquipo) {
            cbJuego.setItems(FXCollections.observableArrayList(Equipo.JUEGOS));
        }
        cbJuego.setDisable(!esJugador && !esEquipo);
        txtEdad.setDisable(!esJugador);
        cbPlataforma.setDisable(!esJugador);
        txtIntegrantes.setDisable(!esEquipo);
        chkCoach.setDisable(!esEquipo);
    }

    private void cerrarVentana() {
        ((Stage) btnRegistrar.getScene().getWindow()).close();
    }

    private String describir(Competidor competidor) {
        return competidor.getNombre() + " (" + competidor.getTipo() + ")";
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#16261a", "#3f8f4f", "#a6e3b0");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#161b26", "#3d5a80", "#b8cde6");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#2e1117", "#ff2e4d", "#ffc1c8");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblMensaje.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblMensaje.setText(mensaje);
    }
}
