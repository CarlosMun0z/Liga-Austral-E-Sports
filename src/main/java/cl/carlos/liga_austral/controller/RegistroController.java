package cl.carlos.liga_austral.controller;

import cl.carlos.liga_austral.App;
import cl.carlos.liga_austral.dao.CompetidorDAO;
import cl.carlos.liga_austral.dao.CompetidorMySQLDAO;
import cl.carlos.liga_austral.dao.PersistenciaException;
import cl.carlos.liga_austral.model.Competidor;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Locale;


public class RegistroController {

    private final CompetidorDAO dao = new CompetidorMySQLDAO();

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    @FXML private TextField txtBuscar;

    @FXML private TableView<Competidor> tabla;
    @FXML private TableColumn<Competidor, String> colCodigo;
    @FXML private TableColumn<Competidor, String> colTipo;
    @FXML private TableColumn<Competidor, String> colNombre;
    @FXML private TableColumn<Competidor, String> colOrganizacion;
    @FXML private TableColumn<Competidor, String> colJuego;
    @FXML private TableColumn<Competidor, String> colEstado;
    @FXML private TableColumn<Competidor, String> colCosto;

    @FXML private Label lblMensaje;

    private final ObservableList<Competidor> competidores = FXCollections.observableArrayList();

    private final FilteredList<Competidor> competidoresFiltrados = new FilteredList<>(competidores);

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colNombre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNombre()));
        colOrganizacion.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getOrganizacion().getNombre()));
        colJuego.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getJuego()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCosto.setCellValueFactory(c ->
                new SimpleStringProperty(formatearCosto(c.getValue().calcularCostoInscripcion())));
        tabla.setPlaceholder(new Label("No hay competidores para mostrar."));
        tabla.setItems(competidoresFiltrados);
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrarTabla());

        cargarTabla();
    }

    @FXML
    private void onRegistrar() {
        if (!hayDao()) {
            return;
        }
        abrirFormulario(null);
    }

    @FXML
    private void onEditar() {
        if (!hayDao()) {
            return;
        }
        Competidor seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un competidor de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    @FXML
    private void onEliminar() {
        if (!hayDao()) {
            return;
        }
        Competidor seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Selecciona un competidor de la tabla para eliminar.");
            return;
        }
        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION,
                "¿Eliminar a " + describir(seleccionado) + "? Esta acción no se puede deshacer.");
        confirmacion.setHeaderText("Confirmar eliminación");
        confirmacion.getDialogPane().getStylesheets().addAll(tabla.getScene().getStylesheets());
        if (confirmacion.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
            mostrarInfo("Eliminación cancelada.");
            return;
        }
        try {
            dao.eliminar(seleccionado.getId());
            cargarTabla();
            mostrarExito(describir(seleccionado) + " eliminado correctamente.");
        } catch (PersistenciaException e) {
            mostrarError(e.getMessage());
        }
    }

    private void abrirFormulario(Competidor competidor) {
        try {
            FXMLLoader loader = new FXMLLoader(App.class.getResource("view/formulario-view.fxml"));
            Scene scene = new Scene(loader.load());
            scene.getStylesheets().addAll(tabla.getScene().getStylesheets());
            FormularioController formulario = loader.getController();
            formulario.cargarCompetidor(competidor);
            Stage stage = new Stage();
            stage.setTitle(competidor == null ? "Registrar competidor" : "Editar competidor");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.showAndWait();
            if (formulario.getMensajeExito() != null) {
                cargarTabla();
                mostrarExito(formulario.getMensajeExito());
            }
        } catch (IOException e) {
            mostrarError("No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    private void cargarTabla() {
        if (!hayDao()) {
            competidores.clear();
            return;
        }
        try {
            competidores.setAll(dao.obtenerTodos());
        } catch (PersistenciaException e) {
            competidores.clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }

    private void filtrarTabla() {
        String texto = txtBuscar.getText().trim().toLowerCase();
        competidoresFiltrados.setPredicate(c -> c.getCodigo().toLowerCase().contains(texto)
                || c.getOrganizacion().getNombre().toLowerCase().contains(texto));
    }

    private boolean hayDao() {
        if (dao == null) {
            mostrarError("Aún no hay una implementación de CompetidorDAO asignada en RegistroController.");
            return false;
        }
        return true;
    }

    private String describir(Competidor competidor) {
        return competidor.getNombre() + " (" + competidor.getTipo() + ")";
    }

    private String formatearCosto(double costo) {
        return String.format(LOCALE_CL, "$%,.0f", costo);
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
