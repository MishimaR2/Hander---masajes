package com.example.hander.controller;

import com.example.hander.Dao.ClienteDAO;
import com.example.hander.Dao.ClienteDAOImpl;
import com.example.hander.Dao.PersistenciaException;
import com.example.hander.model.Cliente;
import com.example.hander.model.DatoInvalidoException;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.util.Optional;

public class ClientesController {

    // Buscador
    @FXML private TextField txtBuscarCliente;

    // Datos básicos
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private TextField txtOcupacion;
    @FXML private TextField txtHijos;

    // Antecedentes médicos
    @FXML private TextArea txtEnfermedades;
    @FXML private TextArea txtLesiones;
    @FXML private TextArea txtAlergias;
    @FXML private TextArea txtCirugias;
    @FXML private TextArea txtImplantes;
    @FXML private TextArea txtFarmacos;
    @FXML private CheckBox chkLentesContacto;

    @FXML private Button btnGuardar;
    @FXML private Label lblMensaje;

    @FXML private TableView<Cliente> tablaClientes;
    @FXML private TableColumn<Cliente, String> colRut;
    @FXML private TableColumn<Cliente, String> colNombre;
    @FXML private TableColumn<Cliente, String> colTelefono;
    @FXML private TableColumn<Cliente, String> colCorreo;
    @FXML private TableColumn<Cliente, String> colOcupacion;
    @FXML private TableColumn<Cliente, String> colLentes;

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final ObservableList<Cliente> listaClientes = FXCollections.observableArrayList();
    private FilteredList<Cliente> listaFiltrada;
    private Cliente clienteEnEdicion = null;

    @FXML
    public void initialize() {
        colRut.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getRut()));
        colNombre.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNombre()));
        colTelefono.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTelefono()));
        colCorreo.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCorreo()));
        colOcupacion.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getOcupacion()));
        colLentes.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isUsaLentesContacto() ? "Sí" : "No"));

        listaFiltrada = new FilteredList<>(listaClientes, p -> true);
        tablaClientes.setItems(listaFiltrada);

        txtBuscarCliente.textProperty().addListener((obs, ant, nuevo) -> {
            String filtro = nuevo == null ? "" : nuevo.trim().toLowerCase();
            listaFiltrada.setPredicate(c ->
                    filtro.isEmpty()
                            || c.getNombre().toLowerCase().contains(filtro)
                            || c.getRut().toLowerCase().contains(filtro)
            );
        });

        tablaClientes.getSelectionModel().selectedItemProperty().addListener((obs, ant, seleccionado) -> {
            if (seleccionado != null) {
                cargarEnFormulario(seleccionado);
            }
        });

        cargarClientes();
    }

    private void cargarClientes() {
        try {
            listaClientes.setAll(clienteDAO.obtenerTodos());
            lblMensaje.setText("");
        } catch (PersistenciaException e) {
            mostrarError("Error de BD", e.getMessage());
        }
    }

    private void cargarEnFormulario(Cliente c) {
        clienteEnEdicion = c;
        txtRut.setText(c.getRut());
        txtNombre.setText(c.getNombre());
        txtTelefono.setText(c.getTelefono());
        txtCorreo.setText(c.getCorreo());
        txtOcupacion.setText(c.getOcupacion());
        txtHijos.setText(c.getHijos());
        txtEnfermedades.setText(c.getEnfermedades());
        txtLesiones.setText(c.getLesiones());
        txtAlergias.setText(c.getAlergias());
        txtCirugias.setText(c.getCirugias());
        txtImplantes.setText(c.getImplantes());
        txtFarmacos.setText(c.getFarmacos());
        chkLentesContacto.setSelected(c.isUsaLentesContacto());
        btnGuardar.setText("Actualizar Cliente");
        lblMensaje.setText("Editando ficha de: " + c.getNombre());
    }

    @FXML
    private void onAgregar() {
        try {
            Cliente datos = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText(),
                    txtOcupacion.getText(),
                    txtHijos.getText(),
                    txtEnfermedades.getText(),
                    txtLesiones.getText(),
                    txtAlergias.getText(),
                    txtCirugias.getText(),
                    txtImplantes.getText(),
                    txtFarmacos.getText(),
                    chkLentesContacto.isSelected()
            );

            if (clienteEnEdicion == null) {
                clienteDAO.insertar(datos);
            } else {
                datos.setIdCliente(clienteEnEdicion.getIdCliente());
                clienteDAO.actualizar(datos);
            }

            limpiarCampos();
            cargarClientes();
        } catch (DatoInvalidoException e) {
            lblMensaje.setText(e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error al guardar cliente", e.getMessage());
        }
    }

    @FXML
    private void onLimpiar() {
        limpiarCampos();
        tablaClientes.getSelectionModel().clearSelection();
    }

    @FXML
    private void onEliminar() {
        Cliente seleccionado = tablaClientes.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            lblMensaje.setText("Selecciona un cliente de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar cliente");
        confirmacion.setHeaderText("¿Eliminar a " + seleccionado.getNombre() + "?");
        confirmacion.setContentText("RUT: " + seleccionado.getRut());

        Optional<ButtonType> res = confirmacion.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            try {
                clienteDAO.eliminar(seleccionado.getRut());
                limpiarCampos();
                cargarClientes();
            } catch (PersistenciaException e) {
                mostrarError("No se puede eliminar", e.getMessage());
            }
        }
    }

    private void limpiarCampos() {
        clienteEnEdicion = null;
        txtRut.clear();
        txtNombre.clear();
        txtTelefono.clear();
        txtCorreo.clear();
        txtOcupacion.clear();
        txtHijos.clear();
        txtEnfermedades.clear();
        txtLesiones.clear();
        txtAlergias.clear();
        txtCirugias.clear();
        txtImplantes.clear();
        txtFarmacos.clear();
        chkLentesContacto.setSelected(false);
        btnGuardar.setText("Guardar Cliente");
        lblMensaje.setText("");
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }
}