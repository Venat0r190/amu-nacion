package cl.duoc.amunacion.controller;

import cl.duoc.amunacion.dao.PersistenciaException;
import cl.duoc.amunacion.model.DatoInvalidoException;
import cl.duoc.amunacion.dao.VentaRepository;
import cl.duoc.amunacion.model.Arma;
import cl.duoc.amunacion.model.Cliente;
import cl.duoc.amunacion.model.Escopeta;
import cl.duoc.amunacion.model.Rifle;
import cl.duoc.amunacion.model.Venta;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

public class FormularioVentaController {

    private static final String OPCION_NUEVO_CLIENTE = "+ Registrar nuevo cliente...";

    @FXML private Label lblTitulo;

    @FXML private ComboBox<Object> cmbClienteExistente;
    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtApellido;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCredencial;

    @FXML private ToggleGroup grupoTipoArma;
    @FXML private RadioButton rbEscopeta;
    @FXML private RadioButton rbRifle;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtPrecio;

    @FXML private GridPane panelEscopeta;
    @FXML private ComboBox<Integer> cmbCalibre;
    @FXML private Spinner<Integer> spnLargoCanon;

    @FXML private GridPane panelRifle;
    @FXML private CheckBox chkMira;
    @FXML private Spinner<Integer> spnCargador;

    @FXML private Label lblError;
    @FXML private Button btnGuardar;

    private final VentaRepository repositorio = VentaRepository.getInstancia();
    private Venta ventaEdicion;
    private boolean guardadoExitoso = false;

    @FXML
    public void initialize() {
        cmbCalibre.getItems().setAll(Escopeta.CALIBRES_VALIDOS);
        cmbCalibre.setValue(12);

        spnLargoCanon.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                Escopeta.LARGO_CANON_MIN, Escopeta.LARGO_CANON_MAX, 60
        ));

        spnCargador.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(
                Rifle.CARGADOR_MIN, Rifle.CARGADOR_MAX, 5
        ));

// AL ELEGIR TIPO, SLO QUEDAN HABILITADOS Y VISIBLES LOS DATOS DE ESE TIPO
        grupoTipoArma.selectedToggleProperty().addListener((obs, anterior, nuevo) -> {
            boolean esEscopeta = rbEscopeta.isSelected();
            panelEscopeta.setVisible(esEscopeta);
            panelEscopeta.setManaged(esEscopeta);
            panelRifle.setVisible(!esEscopeta);
            panelRifle.setManaged(!esEscopeta);

            if (ventaEdicion == null) {
                String actual = txtCodigo.getText().trim();
                if (actual.isEmpty() || actual.equals("E-") || actual.equals("R-")) {
                    txtCodigo.setText(esEscopeta ? "E-" : "R-");
                }
            }
        });


        cmbClienteExistente.getItems().add(OPCION_NUEVO_CLIENTE);
        cmbClienteExistente.getItems().addAll(repositorio.obtenerClientes());
        cmbClienteExistente.setValue(OPCION_NUEVO_CLIENTE);

        cmbClienteExistente.valueProperty().addListener((obs, anterior, seleccion) -> {
            if (seleccion instanceof Cliente cliente) {
                rellenarCamposCliente(cliente, true);
            } else {
                limpiarCamposCliente();
            }
        });

        txtCodigo.setText("E-");
    }

    public void inicializarDatos(Venta venta) {
        this.ventaEdicion = venta;
        if (venta == null) {
            return;
        }

        lblTitulo.setText("Editar Venta " + venta.getCodigo());
        btnGuardar.setText("Actualizar");

//El código, cliente y tipo de arma no son editables
        cmbClienteExistente.setValue(venta.getCliente());
        cmbClienteExistente.setDisable(true);
        rellenarCamposCliente(venta.getCliente(), true);

        txtCodigo.setText(venta.getCodigo());
        txtCodigo.setDisable(true);

        Arma arma = venta.getArma();
        txtMarca.setText(arma.getMarca());
        txtModelo.setText(arma.getModelo());
        txtPrecio.setText(String.valueOf(arma.getPrecio()));

        rbEscopeta.setDisable(true);
        rbRifle.setDisable(true);

        if (arma instanceof Escopeta escopeta) {
            rbEscopeta.setSelected(true);
            cmbCalibre.setValue(escopeta.getCalibre());
            spnLargoCanon.getValueFactory().setValue(escopeta.getLargoCanon());
        } else if (arma instanceof Rifle rifle) {
            rbRifle.setSelected(true);
            chkMira.setSelected(rifle.isMira());
            spnCargador.getValueFactory().setValue(rifle.getCapacidadCargador());
        }
    }

    private void rellenarCamposCliente(Cliente cliente, boolean bloquear) {
        txtRut.setText(cliente.getRut());
        txtNombre.setText(cliente.getNombre());
        txtApellido.setText(cliente.getApellido());
        txtTelefono.setText(cliente.getTelefono());
        txtCredencial.setText(cliente.getIdCredencial());

        txtRut.setDisable(bloquear);
        txtNombre.setDisable(bloquear);
        txtApellido.setDisable(bloquear);
        txtTelefono.setDisable(bloquear);
        txtCredencial.setDisable(bloquear);
    }

    private void limpiarCamposCliente() {
        txtRut.clear();
        txtNombre.clear();
        txtApellido.clear();
        txtTelefono.clear();
        txtCredencial.clear();

        txtRut.setDisable(false);
        txtNombre.setDisable(false);
        txtApellido.setDisable(false);
        txtTelefono.setDisable(false);
        txtCredencial.setDisable(false);
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");

        try {
            int precio;
            try {
                precio = Integer.parseInt(txtPrecio.getText().trim());
            } catch (NumberFormatException e) {
                throw new DatoInvalidoException("El precio debe ser un número entero válido (sin puntos ni signos).");
            }

            Arma armaConstruida;
            if (rbEscopeta.isSelected()) {
                armaConstruida = new Escopeta(
                        txtMarca.getText(),
                        txtModelo.getText(),
                        precio,
                        cmbCalibre.getValue(),
                        spnLargoCanon.getValue()
                );
            } else {
                armaConstruida = new Rifle(
                        txtMarca.getText(),
                        txtModelo.getText(),
                        precio,
                        chkMira.isSelected(),
                        spnCargador.getValue()
                );
            }

            if (ventaEdicion == null) {
                Cliente cliente;
                boolean clienteNuevo = false;
                if (cmbClienteExistente.getValue() instanceof Cliente existente) {
                    cliente = existente;
                } else {
                    cliente = new Cliente(
                            txtRut.getText(),
                            txtNombre.getText(),
                            txtApellido.getText(),
                            txtTelefono.getText(),
                            txtCredencial.getText()
                    );
                    clienteNuevo = true;
                }

//PRIMERO SE VALIDA TODO Y LUEGO SE ESCRIBE
                Venta nuevaVenta = new Venta(txtCodigo.getText(), armaConstruida, cliente);
                if (repositorio.buscarPorCodigo(nuevaVenta.getCodigo()).isPresent()) {
                    throw new DatoInvalidoException("Ya existe una venta con el código "
                            + nuevaVenta.getCodigo());
                }
                if (clienteNuevo) {
                    repositorio.registrarCliente(cliente);
                }
                repositorio.registrarVenta(nuevaVenta);

            } else {
                armaConstruida.setId(ventaEdicion.getArma().getId());
                ventaEdicion.setArma(armaConstruida);
                repositorio.actualizarVenta(ventaEdicion);
            }

            guardadoExitoso = true;
            cerrarVentana();

        } catch (DatoInvalidoException | IllegalStateException | PersistenciaException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    private void cerrarVentana() {
        Stage stage = (Stage) btnGuardar.getScene().getWindow();
        stage.close();
    }

    public boolean isGuardadoExitoso() {
        return guardadoExitoso;
    }
}