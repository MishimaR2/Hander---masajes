package com.example.enviosrapidin.controller;

import com.example.enviosrapidin.Dao.*;
import com.example.enviosrapidin.model.*;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.util.List;

public class FormularioEnvioController {

    // R3: Capacidad máxima de envíos activos (excluyendo ENTREGADO) por tipo
    private static final int MAX_ACTIVOS_NORMAL = 5;
    private static final int MAX_ACTIVOS_EXPRESS = 3;

    @FXML private Label lblTituloFormulario;
    @FXML private TextField txtCodigo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private ComboBox<Cliente> cmbCliente;
    @FXML private TextField txtCiudad;
    @FXML private TextField txtCostoBase;
    @FXML private ComboBox<EstadoEnvio> cmbEstado;

    // Panel nuevo cliente
    @FXML private VBox boxNuevoCliente;
    @FXML private TextField txtNuevoRut;
    @FXML private TextField txtNuevoNombre;
    @FXML private TextField txtNuevoTelefono;

    // Campos propios por tipo
    @FXML private VBox boxNormal;
    @FXML private TextField txtPesoKg;
    @FXML private TextField txtDiasEstimados;

    @FXML private VBox boxExpress;
    @FXML private TextField txtRecargoUrgencia;
    @FXML private CheckBox chkRequiereFirma;

    private final ClienteDAO clienteDAO = new ClienteDAOImpl();
    private final EnvioDAO envioDAO = new EnvioDAOImpl();
    private Envio envioEnEdicion = null;

    @FXML
    public void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList("Normal", "Express"));
        cmbEstado.setItems(FXCollections.observableArrayList(EstadoEnvio.values()));
        cargarClientes();

        //Habilitar solo los campos propios del tipo seleccionado
        cmbTipo.valueProperty().addListener((obs, ant, nuevoTipo) -> actualizarCamposPorTipo(nuevoTipo));

        cmbTipo.setValue("Normal");
        cmbEstado.setValue(EstadoEnvio.REGISTRADO);
    }

    private void cargarClientes() {
        try {
            List<Cliente> clientes = clienteDAO.obtenerTodos();
            cmbCliente.setItems(FXCollections.observableArrayList(clientes));
        } catch (PersistenciaException e) {
            mostrarError("Error al cargar clientes", e.getMessage());
        }
    }

    //Bloquea los datos del tipo no elegido
    private void actualizarCamposPorTipo(String tipo) {
        boolean esNormal = "Normal".equals(tipo);

        boxNormal.setDisable(!esNormal);
        boxExpress.setDisable(esNormal);

        if (esNormal) {
            txtRecargoUrgencia.clear();
            chkRequiereFirma.setSelected(false);
        } else {
            txtPesoKg.clear();
            txtDiasEstimados.clear();
        }
    }

    //Cargar datos si viene un envío a editar (bloqueando el código)
    public void inicializarDatos(Envio envio) {
        this.envioEnEdicion = envio;

        if (envio == null) {
            lblTituloFormulario.setText("Registrar Nuevo Envío");
            txtCodigo.setDisable(false);
            cmbEstado.setValue(EstadoEnvio.REGISTRADO);
            cmbEstado.setDisable(true);
        } else {
            lblTituloFormulario.setText("Editar Envío — " + envio.getCodigo());
            txtCodigo.setText(envio.getCodigo());
            txtCodigo.setDisable(true);
            txtCiudad.setText(envio.getCiudadDestino());
            txtCostoBase.setText(String.valueOf(envio.getCostoBase()));
            cmbEstado.setValue(envio.getEstado());
            cmbEstado.setDisable(false);

            for (Cliente c : cmbCliente.getItems()) {
                if (c.getIdCliente() == envio.getCliente().getIdCliente()) {
                    cmbCliente.setValue(c);
                    break;
                }
            }

            if (envio instanceof EnvioNormal normal) {
                cmbTipo.setValue("Normal");
                txtPesoKg.setText(String.valueOf(normal.getPesoKg()));
                txtDiasEstimados.setText(String.valueOf(normal.getDiasEstimados()));
            } else if (envio instanceof EnvioExpress express) {
                cmbTipo.setValue("Express");
                txtRecargoUrgencia.setText(String.valueOf(express.getRecargoUrgencia()));
                chkRequiereFirma.setSelected(express.isRequiereFirma());
            }
        }
    }

    @FXML
    private void alternarPanelCliente() {
        boolean visible = !boxNuevoCliente.isVisible();
        boxNuevoCliente.setVisible(visible);
        boxNuevoCliente.setManaged(visible);
    }

    //Registrar cliente nuevo en el momento y seleccionarlo
    @FXML
    private void guardarClienteRapido() {
        try {
            String rut = txtNuevoRut.getText().trim();
            String nombre = txtNuevoNombre.getText().trim();
            String telefono = txtNuevoTelefono.getText().trim();

            Cliente nuevo = new Cliente(0, rut, nombre, telefono);
            clienteDAO.insertar(nuevo);

            cargarClientes();
            for (Cliente c : cmbCliente.getItems()) {
                if (c.getRut().equalsIgnoreCase(rut)) {
                    cmbCliente.setValue(c);
                    break;
                }
            }

            txtNuevoRut.clear();
            txtNuevoNombre.clear();
            txtNuevoTelefono.clear();
            alternarPanelCliente();
        } catch (DatoInvalidoException e) {
            mostrarError("Datos de cliente inválidos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error en base de datos", e.getMessage());
        }
    }

    @FXML
    private void guardarEnvio() {
        try {
            String codigo = txtCodigo.getText().trim().toUpperCase();
            String tipo = cmbTipo.getValue();
            Cliente cliente = cmbCliente.getValue();
            String ciudad = txtCiudad.getText().trim();
            EstadoEnvio estado = cmbEstado.getValue();

            if (cliente == null) {
                throw new DatoInvalidoException("Debes seleccionar un cliente o registrar uno nuevo.");
            }

            double costoBase;
            try {
                costoBase = Double.parseDouble(txtCostoBase.getText().trim());
            } catch (NumberFormatException e) {
                throw new DatoInvalidoException("El costo base debe ser un número válido.");
            }

            // R3: Validar capacidad máxima por tipo (solo al registrar un envío nuevo)
            if (envioEnEdicion == null) {
                int activos = envioDAO.contarActivosPorTipo(tipo);
                int limite = "Normal".equals(tipo) ? MAX_ACTIVOS_NORMAL : MAX_ACTIVOS_EXPRESS;

                if (activos >= limite) {
                    throw new DatoInvalidoException(
                            "Capacidad máxima alcanzada para envíos " + tipo +
                                    " (" + activos + "/" + limite + " activos sin entregar)."
                    );
                }
            }

            Envio envioConstruido;
            if ("Normal".equals(tipo)) {
                double pesoKg;
                int dias;
                try {
                    pesoKg = Double.parseDouble(txtPesoKg.getText().trim());
                    dias = Integer.parseInt(txtDiasEstimados.getText().trim());
                } catch (NumberFormatException e) {
                    throw new DatoInvalidoException("Peso (kg) y días estimados deben ser valores numéricos.");
                }
                envioConstruido = new EnvioNormal(codigo, cliente, ciudad, costoBase, estado, pesoKg, dias);
            } else {
                double recargo;
                try {
                    recargo = Double.parseDouble(txtRecargoUrgencia.getText().trim());
                } catch (NumberFormatException e) {
                    throw new DatoInvalidoException("El recargo de urgencia debe ser un número válido.");
                }
                boolean firma = chkRequiereFirma.isSelected();
                envioConstruido = new EnvioExpress(codigo, cliente, ciudad, costoBase, estado, firma, recargo);
            }

            if (envioEnEdicion == null) {
                envioDAO.insertar(envioConstruido);
            } else {
                envioDAO.actualizar(envioConstruido);
            }

            cerrarVentana();
        } catch (DatoInvalidoException e) {
            mostrarError("Validación de datos", e.getMessage());
        } catch (PersistenciaException e) {
            mostrarError("Error de persistencia", e.getMessage());
        }
    }

    @FXML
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