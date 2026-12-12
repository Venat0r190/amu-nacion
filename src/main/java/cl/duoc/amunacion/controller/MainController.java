package cl.duoc.amunacion.controller;

import cl.duoc.amunacion.dao.VentaRepository;
import cl.duoc.amunacion.model.EstadoVenta;
import cl.duoc.amunacion.model.Venta;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    @FXML private TextField txtBuscar;
    @FXML private ComboBox<String> cmbFiltroEstado;
    @FXML private Label lblContador;

    @FXML private TableView<Venta> tablaVentas;
    @FXML private TableColumn<Venta, String> colCodigo;
    @FXML private TableColumn<Venta, String> colTipo;
    @FXML private TableColumn<Venta, String> colArma;
    @FXML private TableColumn<Venta, String> colCliente;
    @FXML private TableColumn<Venta, String> colRut;
    @FXML private TableColumn<Venta, String> colPrecio;
    @FXML private TableColumn<Venta, String> colRevision;
    @FXML private TableColumn<Venta, String> colDias;
    @FXML private TableColumn<Venta, String> colEstado;

    @FXML private Label lblSeleccion;
    @FXML private Button btnEditar;
    @FXML private Button btnAvanzarEstado;
    @FXML private Button btnEliminar;

    private final VentaRepository repositorio = VentaRepository.getInstancia();
    private final ObservableList<Venta> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Venta> listaFiltrada;
    private final NumberFormat formatoPesos = NumberFormat.getCurrencyInstance(Locale.of("es", "CL"));

    @FXML
    public void initialize() {
        configurarColumnas();
        configurarEstilosPorEstado();
        configurarFiltros();
        configurarSeleccionTabla();
        recargarTabla();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getCodigo()));
        colTipo.setCellValueFactory(cell -> new SimpleStringProperty(cell.getValue().getTipo()));
        colArma.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getArma().getMarca() + " " + cell.getValue().getArma().getModelo()
        ));
        colCliente.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCliente().getNombreCompleto()
        ));
        colRut.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getCliente().getRut()
        ));
        colPrecio.setCellValueFactory(cell -> new SimpleStringProperty(
                formatoPesos.format(cell.getValue().getArma().getPrecio())
        ));
        colRevision.setCellValueFactory(cell -> new SimpleStringProperty(
                formatoPesos.format(cell.getValue().getCostoRevision())
        ));
        colDias.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getDiasEntrega() + " días"
        ));
        colEstado.setCellValueFactory(cell -> new SimpleStringProperty(
                cell.getValue().getEstado().getEtiqueta()
        ));
    }

    /**
     * Variante I2: Asigna una clase CSS distinta a cada fila según el estado de la venta
     * y la actualiza automáticamente cuando el estado cambia.
     */
    private void configurarEstilosPorEstado() {
        tablaVentas.setRowFactory(tv -> new TableRow<>() {
            @Override
            protected void updateItem(Venta venta, boolean empty) {
                super.updateItem(venta, empty);
                getStyleClass().removeAll("fila-en-tramite", "fila-autorizada", "fila-entregada");

                if (empty || venta == null || venta.getEstado() == null) {
                    return;
                }

                switch (venta.getEstado()) {
                    case EN_TRAMITE -> getStyleClass().add("fila-en-tramite");
                    case AUTORIZADA -> getStyleClass().add("fila-autorizada");
                    case ENTREGADA -> getStyleClass().add("fila-entregada");
                }
            }
        });
    }

    private void configurarFiltros() {
        cmbFiltroEstado.getItems().add("Todos");
        for (EstadoVenta estado : EstadoVenta.values()) {
            cmbFiltroEstado.getItems().add(estado.getEtiqueta());
        }
        cmbFiltroEstado.setValue("Todos");

        listaFiltrada = new FilteredList<>(listaMaestra, v -> true);
        tablaVentas.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
        cmbFiltroEstado.valueProperty().addListener((obs, anterior, nuevo) -> aplicarFiltros());
    }

    private void aplicarFiltros() {
        String texto = (txtBuscar.getText() == null) ? "" : txtBuscar.getText().trim().toLowerCase();
        String estadoSeleccionado = cmbFiltroEstado.getValue();

        listaFiltrada.setPredicate(venta -> {
            boolean coincideEstado = estadoSeleccionado == null
                    || "Todos".equals(estadoSeleccionado)
                    || venta.getEstado().getEtiqueta().equals(estadoSeleccionado);

            if (!coincideEstado) {
                return false;
            }

            if (texto.isEmpty()) {
                return true;
            }

            return venta.getCodigo().toLowerCase().contains(texto)
                    || venta.getCliente().getRut().toLowerCase().contains(texto)
                    || venta.getCliente().getNombreCompleto().toLowerCase().contains(texto)
                    || venta.getArma().getMarca().toLowerCase().contains(texto)
                    || venta.getArma().getModelo().toLowerCase().contains(texto);
        });

        actualizarContador();
    }

    /**
     * Regla R1: Un elemento en el último estado (Entregada) no puede avanzar, editarse ni eliminarse.
     */
    private void configurarSeleccionTabla() {
        tablaVentas.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionada) -> {
            if (seleccionada == null) {
                lblSeleccion.setText("Selecciona una venta de la tabla para operar");
                btnEditar.setDisable(true);
                btnAvanzarEstado.setDisable(true);
                btnEliminar.setDisable(true);
                return;
            }

            lblSeleccion.setText("Seleccionada: " + seleccionada.getCodigo()
                    + " (" + seleccionada.getCliente().getNombreCompleto() + ")");

            boolean esModificable = seleccionada.puedeModificarse();
            btnEditar.setDisable(!esModificable);
            btnAvanzarEstado.setDisable(!esModificable);
            btnEliminar.setDisable(!seleccionada.puedeEliminarse());
        });
    }

    public void recargarTabla() {
        listaMaestra.setAll(repositorio.obtenerTodas());
        tablaVentas.refresh();
        aplicarFiltros();
    }

    private void actualizarContador() {
        lblContador.setText("Mostrando " + listaFiltrada.size() + " de " + listaMaestra.size() + " ventas");
    }

    @FXML
    private void onLimpiarFiltros() {
        txtBuscar.clear();
        cmbFiltroEstado.setValue("Todos");
    }

    @FXML
    private void onNuevaVenta() {
        abrirFormulario(null);
    }

    @FXML
    private void onEditarVenta() {
        Venta seleccionada = tablaVentas.getSelectionModel().getSelectedItem();
        if (seleccionada != null) {
            abrirFormulario(seleccionada);
        }
    }

    @FXML
    private void onAvanzarEstado() {
        Venta seleccionada = tablaVentas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) return;

        EstadoVenta siguiente = seleccionada.getEstado().siguiente();
        if (siguiente == null) return;

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Avanzar Estado de Venta");
        confirmacion.setHeaderText("Venta " + seleccionada.getCodigo());
        confirmacion.setContentText("¿Confirmas cambiar el estado de '"
                + seleccionada.getEstado().getEtiqueta() + "' a '"
                + siguiente.getEtiqueta() + "'?");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.avanzarEstadoVenta(seleccionada.getCodigo());
                recargarTabla();
            } catch (Exception e) {
                mostrarError("No se pudo avanzar el estado", e.getMessage());
            }
        }
    }

    @FXML
    private void onEliminarVenta() {
        Venta seleccionada = tablaVentas.getSelectionModel().getSelectedItem();
        if (seleccionada == null) return;

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Eliminar Venta");
        confirmacion.setHeaderText("¿Eliminar la venta " + seleccionada.getCodigo() + "?");
        confirmacion.setContentText("Esta acción quitará el registro del cliente "
                + seleccionada.getCliente().getNombreCompleto() + " y no se puede deshacer.");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                repositorio.eliminarVenta(seleccionada.getCodigo());
                recargarTabla();
            } catch (Exception e) {
                mostrarError("No se pudo eliminar la venta", e.getMessage());
            }
        }
    }

    private void abrirFormulario(Venta ventaAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/cl/duoc/amunacion/formulario-venta.fxml")
            );
            Parent root = loader.load();

            FormularioVentaController controller = loader.getController();
            controller.inicializarDatos(ventaAEditar);

            Stage stage = new Stage();
            stage.setTitle(ventaAEditar == null ? "Registrar Nueva Venta" : "Editar Venta " + ventaAEditar.getCodigo());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setResizable(false);
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (controller.isGuardadoExitoso()) {
                recargarTabla();
            }

        } catch (IOException e) {
            mostrarError("Error de interfaz", "No se pudo abrir el formulario de venta: " + e.getMessage());
        }
    }

    private void mostrarError(String titulo, String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.ERROR);
        alerta.setTitle("Error");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        alerta.showAndWait();
    }
}