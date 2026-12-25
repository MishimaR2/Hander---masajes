package com.example.enviosrapidin.controller;

import com.example.enviosrapidin.Dao.EnvioDAO;
import com.example.enviosrapidin.Dao.EnvioDAOImpl;
import com.example.enviosrapidin.Dao.PersistenciaException;
import com.example.enviosrapidin.HelloApplication;
import com.example.enviosrapidin.model.Envio;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class EnviosController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<Envio> tablaEnvios;
    @FXML private TableColumn<Envio, String> colCodigo;
    @FXML private TableColumn<Envio, String> colTipo;
    @FXML private TableColumn<Envio, String> colCliente;
    @FXML private TableColumn<Envio, String> colDestino;
    @FXML private TableColumn<Envio, String> colEstado;
    @FXML private TableColumn<Envio, String> colTotal;
    @FXML private Label lblMensaje;

    private final EnvioDAO envioDAO = new EnvioDAOImpl();
    private final ObservableList<Envio> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Envio> listaFiltrada;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltrosCombinados();
        cargarDatosDesdeBD();
    }

    // RF2: Configurar columnas usando métodos polimórficos del modelo
    private void configurarColumnas() {
        colCodigo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCodigo()));
        colTipo.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getTipo()));
        colCliente.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCliente().toString()));
        colDestino.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getCiudadDestino()));
        colEstado.setCellValueFactory(dato -> new SimpleStringProperty(dato.getValue().getEstado().name()));
        colTotal.setCellValueFactory(dato -> new SimpleStringProperty(
                String.format("$%,.0f", dato.getValue().calcularCostoTotal())
        ));
    }

    // RF3 + I3: Filtro combinado por texto (código/cliente) y por tipo (Todos / Normal / Express)
    private void configurarFiltrosCombinados() {
        cmbFiltroTipo.setItems(FXCollections.observableArrayList("Todos", "Normal", "Express"));
        cmbFiltroTipo.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);

        txtBuscar.textProperty().addListener((obs, ant, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, ant, nuevo) -> aplicarFiltros());

        tablaEnvios.setItems(listaFiltrada);
    }

    private void aplicarFiltros() {
        String filtroTexto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(envio -> {
            boolean coincideTexto = filtroTexto.isEmpty()
                    || envio.getCodigo().toLowerCase().contains(filtroTexto)
                    || envio.getCliente().getNombre().toLowerCase().contains(filtroTexto)
                    || envio.getCliente().getRut().toLowerCase().contains(filtroTexto);

            boolean coincideTipo = tipoSeleccionado == null
                    || "Todos".equals(tipoSeleccionado)
                    || envio.getTipo().equalsIgnoreCase(tipoSeleccionado);

            return coincideTexto && coincideTipo;
        });
    }

    // RF8: Cargar datos desde MySQL
    public void cargarDatosDesdeBD() {
        try {
            listaMaestra.setAll(envioDAO.obtenerTodos());
            aplicarFiltros();
            lblMensaje.setText("Registros cargados: " + listaMaestra.size());
        } catch (PersistenciaException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error de Base de Datos", e.getMessage());
        }
    }

    @FXML
    private void limpiarBusqueda() {
        txtBuscar.clear();
        cmbFiltroTipo.setValue("Todos");
    }

    // RF1: Abrir formulario secundario en modo registro
    @FXML
    private void abrirNuevoEnvio() {
        abrirFormulario(null);
    }

    // RF4: Abrir formulario secundario con el envío seleccionado cargado
    @FXML
    private void abrirEditarEnvio() {
        Envio seleccionado = tablaEnvios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un envío de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionado);
    }

    private void abrirFormulario(Envio envioAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(HelloApplication.class.getResource("formulario-envio.fxml"));
            Scene scene = new Scene(loader.load());

            if (HelloApplication.class.getResource("estilos.css") != null) {
                scene.getStylesheets().add(HelloApplication.class.getResource("estilos.css").toExternalForm());
            }

            FormularioEnvioController controller = loader.getController();
            controller.inicializarDatos(envioAEditar);

            Stage modal = new Stage();
            modal.setTitle(envioAEditar == null ? "Registrar Nuevo Envío" : "Editar Envío " + envioAEditar.getCodigo());
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setScene(scene);
            modal.showAndWait();

            cargarDatosDesdeBD();
        } catch (IOException e) {
            mostrarAlerta(Alert.AlertType.ERROR, "Error al abrir ventana", "No se pudo cargar el formulario: " + e.getMessage());
        }
    }

    // RF5: Eliminar envío con confirmación previa
    @FXML
    private void eliminarEnvio() {
        Envio seleccionado = tablaEnvios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un envío de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar el envío " + seleccionado.getCodigo() + "?");
        confirmacion.setContentText("Cliente: " + seleccionado.getCliente().getNombre() + "\nEsta acción no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                envioDAO.eliminar(seleccionado.getCodigo());
                cargarDatosDesdeBD();
                lblMensaje.setText("Envío " + seleccionado.getCodigo() + " eliminado correctamente.");
            } catch (PersistenciaException e) {
                mostrarAlerta(Alert.AlertType.ERROR, "Error al eliminar", e.getMessage());
            }
        }
    }

    // C3: Aprovechar la interfaz Trazable en la vista principal
    @FXML
    private void verEtiqueta() {
        Envio seleccionado = tablaEnvios.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarAlerta(Alert.AlertType.WARNING, "Selección requerida", "Selecciona un envío para ver su etiqueta.");
            return;
        }
        mostrarAlerta(Alert.AlertType.INFORMATION, "Etiqueta de Despacho — " + seleccionado.getCodigo(), seleccionado.generarResumenEtiqueta());
    }

    private void mostrarAlerta(Alert.AlertType tipo, String titulo, String contenido) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(contenido);
        alert.showAndWait();
    }
}