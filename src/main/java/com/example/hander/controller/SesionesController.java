package com.example.hander.controller;

import com.example.hander.Dao.PersistenciaException;
import com.example.hander.Dao.ServicioMasajeDAO;
import com.example.hander.Dao.ServicioMasajeDAOImpl;
import com.example.hander.Dao.SesionMasajeDAO;
import com.example.hander.Dao.SesionMasajeDAOImpl;
import com.example.hander.model.SesionMasaje;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Optional;

public class SesionesController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroTipo;
    @FXML private TableView<SesionMasaje> tablaSesiones;
    @FXML private TableColumn<SesionMasaje, String> colCodigo;
    @FXML private TableColumn<SesionMasaje, String> colFechaHora;
    @FXML private TableColumn<SesionMasaje, String> colCliente;
    @FXML private TableColumn<SesionMasaje, String> colTipo;
    @FXML private TableColumn<SesionMasaje, String> colZonaDuracion;
    @FXML private TableColumn<SesionMasaje, String> colEstado;
    @FXML private TableColumn<SesionMasaje, String> colTotal;
    @FXML private Label lblMensaje;

    private final SesionMasajeDAO sesionDAO = new SesionMasajeDAOImpl();
    private final ServicioMasajeDAO servicioDAO = new ServicioMasajeDAOImpl();

    private final ObservableList<SesionMasaje> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<SesionMasaje> listaFiltrada;

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarFiltrosCombinados();
        cargarTiposFiltro();
        cargarDatosDesdeBD();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getCodigo()));
        colFechaHora.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getFechaHoraFormateada()));
        colCliente.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getCliente().getNombre()));
        colTipo.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getServicio().getTipoMasaje()));
        colZonaDuracion.setCellValueFactory(dato ->
                new SimpleStringProperty(
                        dato.getValue().getServicio().getZona() + " (" +
                                dato.getValue().getServicio().getDuracionFormateada() + ")"
                ));
        colEstado.setCellValueFactory(dato ->
                new SimpleStringProperty(dato.getValue().getEstado().name()));
        colTotal.setCellValueFactory(dato ->
                new SimpleStringProperty(String.format("$%,.0f", dato.getValue().calcularTotal())));
    }

    private void configurarFiltrosCombinados() {
        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tablaSesiones.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroTipo.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
    }

    private void cargarTiposFiltro() {
        ObservableList<String> opciones = FXCollections.observableArrayList("Todos");
        try {
            opciones.addAll(servicioDAO.listarTiposUnicos());
        } catch (PersistenciaException e) {
            mostrarError("Error de BD", "No se pudieron cargar los tipos de masaje:\n" + e.getMessage());
        }
        cmbFiltroTipo.setItems(opciones);
        cmbFiltroTipo.setValue("Todos");
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String tipoSeleccionado = cmbFiltroTipo.getValue();

        listaFiltrada.setPredicate(sesion -> {
            boolean coincideTexto = texto.isEmpty()
                    || sesion.getCodigo().toLowerCase().contains(texto)
                    || sesion.getCliente().getNombre().toLowerCase().contains(texto)
                    || sesion.getCliente().getRut().toLowerCase().contains(texto);

            boolean coincideTipo = (tipoSeleccionado == null || tipoSeleccionado.equals("Todos"))
                    || sesion.getServicio().getTipoMasaje().equals(tipoSeleccionado);

            return coincideTexto && coincideTipo;
        });

        actualizarResumen();
    }

    private void cargarDatosDesdeBD() {
        try {
            listaMaestra.setAll(sesionDAO.listarTodas());
            actualizarResumen();
        } catch (PersistenciaException e) {
            mostrarError("Error de BD", "No se pudieron cargar las sesiones:\n" + e.getMessage());
        }
    }

    private void actualizarResumen() {
        int cantidad = listaFiltrada.size();
        double totalMostrado = listaFiltrada.stream()
                .mapToDouble(SesionMasaje::calcularTotal)
                .sum();
        lblMensaje.setText("Mostrando " + cantidad + " sesiones | Total: $" + String.format("%,.0f", totalMostrado));
    }

    @FXML
    private void onNuevaSesion() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarSesion() {
        SesionMasaje seleccionada = tablaSesiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selecciona una sesión", "Debes seleccionar una sesión de la tabla para editar.");
            return;
        }
        abrirFormulario(seleccionada);
    }

    @FXML
    private void onEliminarSesion() {
        SesionMasaje seleccionada = tablaSesiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selecciona una sesión", "Debes seleccionar una sesión de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar sesión " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Cliente: " + seleccionada.getCliente().getNombre());

        Optional<ButtonType> resultado = confirmacion.showAndWait();
        if (resultado.isPresent() && resultado.get() == ButtonType.OK) {
            try {
                sesionDAO.eliminar(seleccionada.getCodigo());
                cargarDatosDesdeBD();
            } catch (PersistenciaException e) {
                mostrarError("Error al eliminar", e.getMessage());
            }
        }
    }

    @FXML
    private void onVerComprobante() {
        SesionMasaje seleccionada = tablaSesiones.getSelectionModel().getSelectedItem();
        if (seleccionada == null) {
            mostrarAlerta("Selecciona una sesión", "Debes seleccionar una sesión para ver su comprobante.");
            return;
        }

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Comprobante Händer - " + seleccionada.getCodigo());
        alert.setHeaderText("Detalle de atención");

        TextArea area = new TextArea(seleccionada.generarComprobante());
        area.setEditable(false);
        area.setWrapText(true);
        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    @FXML
    private void onGestionarClientes() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/hander/clientes-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Gestión de Clientes - Händer");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            mostrarError("Error de interfaz", "No se pudo abrir la gestión de clientes:\n" + e.getMessage());
        }
    }

    private void abrirFormulario(SesionMasaje sesionParaEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/hander/formulario-sesion.fxml"));
            Parent root = loader.load();

            FormularioSesionController controller = loader.getController();
            controller.setAlGuardarCallback(this::cargarDatosDesdeBD);
            if (sesionParaEditar != null) {
                controller.setSesionParaEditar(sesionParaEditar);
            }

            Stage stage = new Stage();
            stage.setTitle(sesionParaEditar == null ? "Nueva Sesión - Händer" : "Editar Sesión - Händer");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            mostrarError("Error de interfaz", "No se pudo abrir el formulario:\n" + e.getMessage());
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}