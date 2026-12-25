package com.example.hander.controller;

import com.example.hander.Dao.ClienteDAO;
import com.example.hander.Dao.ClienteDAOImpl;
import com.example.hander.Dao.PersistenciaException;
import com.example.hander.Dao.ServicioMasajeDAO;
import com.example.hander.Dao.ServicioMasajeDAOImpl;
import com.example.hander.Dao.SesionMasajeDAO;
import com.example.hander.Dao.SesionMasajeDAOImpl;
import com.example.hander.model.Cliente;
import com.example.hander.model.DatoInvalidoException;
import com.example.hander.model.EstadoSesion;
import com.example.hander.model.ServicioMasaje;
import com.example.hander.model.SesionMasaje;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public class FormularioSesionController {

    @FXML private TextField txtCodigo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private ComboBox<String> cmbTipoMasaje;
    @FXML private ComboBox<ServicioMasaje> cmbZonaDuracion;
    @FXML private Spinner<Integer> spnCantidad;
    @FXML private DatePicker dpFecha;
    @FXML private Spinner<Integer> spnHora;
    @FXML private Spinner<Integer> spnMinuto;
    @FXML private ComboBox<EstadoSesion> cmbEstado;
    @FXML private TextArea txtObservaciones;
    @FXML private Label lblTotal;
    @FXML private Label lblMensaje;

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final ServicioMasajeDAO servicioDAO = new ServicioMasajeDAOImpl();
    private final SesionMasajeDAO sesionDAO = new SesionMasajeDAOImpl();

    private SesionMasaje sesionEnEdicion = null;
    private Runnable alGuardarCallback;

    @FXML
    public void initialize() {
        cargarCombosIniciales();
        configurarListenersDinamicos();

        dpFecha.setValue(LocalDate.now());
        cmbEstado.setValue(EstadoSesion.AGENDADA);

        // Spinner de cantidad de sesiones (se desbloquea si es Paquete)
        spnCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1, 1));
        spnCantidad.setDisable(true);

        // Selector de hora tipo alarma (0–23) y minutos (0–59)
        SpinnerValueFactory.IntegerSpinnerValueFactory horaFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 23, 10);
        horaFactory.setWrapAround(true);
        spnHora.setValueFactory(horaFactory);
        spnHora.setEditable(true);

        SpinnerValueFactory.IntegerSpinnerValueFactory minutoFactory =
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 59, 0);
        minutoFactory.setWrapAround(true);
        spnMinuto.setValueFactory(minutoFactory);
        spnMinuto.setEditable(true);

        // Sugiere el próximo código de sesión automáticamente (ej: SES-1002)
        sugerirCodigoAutomatico();
    }

    private void cargarCombosIniciales() {
        try {
            cmbCliente.setItems(FXCollections.observableArrayList(clienteDAO.obtenerTodos()));
            cmbTipoMasaje.setItems(FXCollections.observableArrayList(servicioDAO.listarTiposUnicos()));
            cmbEstado.setItems(FXCollections.observableArrayList(EstadoSesion.values()));
        } catch (PersistenciaException e) {
            mostrarError("Error de BD", "No se pudieron cargar los datos iniciales:\n" + e.getMessage());
        }
    }

    private void configurarListenersDinamicos() {
        cmbTipoMasaje.getSelectionModel().selectedItemProperty().addListener((obs, anterior, tipoSeleccionado) -> {
            if (tipoSeleccionado == null) return;
            try {
                cmbZonaDuracion.setItems(FXCollections.observableArrayList(
                        servicioDAO.listarPorTipo(tipoSeleccionado)
                ));
                if (!cmbZonaDuracion.getItems().isEmpty()) {
                    cmbZonaDuracion.getSelectionModel().selectFirst();
                }
            } catch (PersistenciaException e) {
                mostrarError("Error de BD", "No se pudieron cargar las opciones de " + tipoSeleccionado);
            }
        });

        cmbZonaDuracion.getSelectionModel().selectedItemProperty().addListener((obs, anterior, servicio) -> {
            if (servicio == null) return;

            if (servicio.isEsPaquete()) {
                int min = servicio.getSesionesMinimas();
                spnCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(min, 20, min));
                spnCantidad.setDisable(false);
            } else {
                spnCantidad.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 1, 1));
                spnCantidad.setDisable(true);
            }
            actualizarTotal();
        });

        spnCantidad.valueProperty().addListener((obs, anterior, nuevo) -> actualizarTotal());
    }

    private void sugerirCodigoAutomatico() {
        try {
            int siguiente = sesionDAO.listarTodas().size() + 1001;
            txtCodigo.setText("SES-" + siguiente);
        } catch (PersistenciaException ignored) {
            txtCodigo.setText("SES-1001");
        }
    }

    @FXML
    private void onNuevoClienteRapido() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/hander/clientes-view.fxml"));
            Parent root = loader.load();

            Stage stage = new Stage();
            stage.setTitle("Gestión de Clientes - Händer");
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            cmbCliente.setItems(FXCollections.observableArrayList(clienteDAO.obtenerTodos()));
            if (!cmbCliente.getItems().isEmpty()) {
                cmbCliente.getSelectionModel().selectLast();
            }
        } catch (IOException | PersistenciaException e) {
            mostrarError("Error", "No se pudo abrir la gestión de clientes:\n" + e.getMessage());
        }
    }

    private void actualizarTotal() {
        ServicioMasaje servicio = cmbZonaDuracion.getValue();
        Integer cantidad = spnCantidad.getValue();
        if (servicio != null && cantidad != null) {
            double total = servicio.getPrecio() * cantidad;
            lblTotal.setText("Total: $" + String.format("%,.0f", total));
        } else {
            lblTotal.setText("Total: $0");
        }
    }

    public void setSesionParaEditar(SesionMasaje sesion) {
        this.sesionEnEdicion = sesion;
        txtCodigo.setText(sesion.getCodigo());
        txtCodigo.setDisable(true);
        cmbCliente.setValue(sesion.getCliente());
        cmbTipoMasaje.setValue(sesion.getServicio().getTipoMasaje());
        cmbZonaDuracion.setValue(sesion.getServicio());
        spnCantidad.getValueFactory().setValue(sesion.getCantidadSesiones());
        dpFecha.setValue(sesion.getFechaHora().toLocalDate());
        spnHora.getValueFactory().setValue(sesion.getFechaHora().getHour());
        spnMinuto.getValueFactory().setValue(sesion.getFechaHora().getMinute());
        cmbEstado.setValue(sesion.getEstado());
        txtObservaciones.setText(sesion.getObservaciones());
        actualizarTotal();
    }

    public void setAlGuardarCallback(Runnable callback) {
        this.alGuardarCallback = callback;
    }

    @FXML
    private void onGuardar() {
        try {
            String codigo = txtCodigo.getText();
            Cliente cliente = cmbCliente.getValue();
            ServicioMasaje servicio = cmbZonaDuracion.getValue();
            Integer cantidad = spnCantidad.getValue();
            LocalDate fecha = dpFecha.getValue();
            EstadoSesion estado = cmbEstado.getValue();
            String observaciones = txtObservaciones.getText();

            if (fecha == null) {
                lblMensaje.setText("Debes indicar una fecha.");
                return;
            }

            LocalTime hora = LocalTime.of(spnHora.getValue(), spnMinuto.getValue());
            LocalDateTime fechaHora = LocalDateTime.of(fecha, hora);

            SesionMasaje sesion = new SesionMasaje(
                    codigo, cliente, servicio, fechaHora, cantidad, estado, observaciones
            );

            if (sesionEnEdicion == null) {
                sesionDAO.guardar(sesion);
            } else {
                sesionDAO.actualizar(sesion);
            }

            if (alGuardarCallback != null) {
                alGuardarCallback.run();
            }
            cerrarVentana();

        } catch (DatoInvalidoException e) {
            lblMensaje.setText(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error al guardar", e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) txtCodigo.getScene().getWindow();
        stage.close();
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}