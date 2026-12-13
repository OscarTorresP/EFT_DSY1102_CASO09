package cl.dsy1102.caso09.controller;

import cl.dsy1102.caso09.dao.IntVehiculosDAO;
import cl.dsy1102.caso09.dao.VehiculoDAO;
import cl.dsy1102.caso09.model.Auto;
import cl.dsy1102.caso09.model.Moto;
import cl.dsy1102.caso09.model.Vehiculo;
import javafx.application.Platform;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;

import java.time.LocalDateTime;

public class MainController {

    private final IntVehiculosDAO dao = new VehiculoDAO();

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtBuscar;
    @FXML private TextField txtPatente;
    @FXML private TextField txtPuertas;
    @FXML private TextField txtCilindrada;
    @FXML private TitledPane tpAuto;
    @FXML private TitledPane tpMoto;
    @FXML private TitledPane tpRegistrar;
    @FXML private Label lblTitulo;
    @FXML private Label lblNotificaciones;

    @FXML private Button btnEntrada;
    @FXML private Button btnSalida;
    @FXML private Button btnRestablecer;
    @FXML private Button btnEliminar;

    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, String> colCodigo;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colFecha;
    @FXML private TableColumn<Vehiculo, String> colHraIngreso;
    @FXML private TableColumn<Vehiculo, String> colHraSalida;
    @FXML private TableColumn<Vehiculo, String> colResultado;

    private Vehiculo vehiculoSeleccionado;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Auto.TIPO, Moto.TIPO));
        cbTipo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setText((empty || item == null) ? "Seleccione..." : item);
            }
        });
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colFecha.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFechaFormateada()));
        colHraIngreso.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHoraIngresoFormateada()));
        colHraSalida.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHoraSalidaFormateada()));
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getValorEstadiaFormateado()));

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            vehiculoSeleccionado = actual;
            if (actual != null) {
                cbTipo.setValue(actual.getTipo());
                txtPatente.setText(actual.getPatente());
                txtPuertas.setText((actual instanceof Auto auto) ? String.valueOf(auto.getPuertas()) : "");
                txtCilindrada.setText((actual instanceof Moto moto) ? String.valueOf(moto.getCilindrada()) : "");
            }
            actualizarCamposPorTipo();
        });

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> {
            try {
                var datos = (actual == null || actual.isBlank()) ? dao.listar() : dao.buscar(actual);
                tabla.setItems(FXCollections.observableArrayList(datos));
            } catch (Exception e) {
                mostrarError("Error al buscar vehículos: " + e.getMessage());
            }
        });

        tabla.setPlaceholder(new Label("No hay vehículos para mostrar."));
        limpiarFormulario();
        cargarTabla();

        Platform.runLater(() -> tabla.requestFocus());
    }

    @FXML
    private void onEntrada() {
        try {
            String tipo = cbTipo.getValue();
            if (tipo == null || tipo.isBlank()) {
                mostrarError("Debe seleccionar el tipo de vehículo (Auto o Moto).");
                return;
            }

            String patente = txtPatente.getText();
            Vehiculo nuevoVehiculo;

            if (Auto.TIPO.equals(tipo)) {
                int puertas = parsearEntero(txtPuertas.getText(), "La cantidad de puertas debe ser un número mayor a 0.");
                nuevoVehiculo = new Auto("", patente, puertas);
            } else if (Moto.TIPO.equals(tipo)) {
                int cilindrada = parsearEntero(txtCilindrada.getText(), "La cilindrada debe ser un número mayor a 0.");
                nuevoVehiculo = new Moto("", patente, cilindrada);
            } else {
                mostrarError("Tipo de vehículo no válido.");
                return;
            }

            nuevoVehiculo.setFechaIngreso(LocalDateTime.now());
            dao.registrar(nuevoVehiculo);

            cargarTabla();
            limpiarFormulario();
            mostrarExito("Ingreso registrado con código " + nuevoVehiculo.getCodigo() + ".");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Error al registrar el ingreso: " + e.getMessage());
        }
    }

    @FXML
    private void onSalida() {
        Vehiculo objetivo = (vehiculoSeleccionado != null) ? vehiculoSeleccionado : tabla.getSelectionModel().getSelectedItem();
        if (objetivo == null) {
            mostrarError("Seleccione un vehículo en la tabla para registrar su salida.");
            return;
        }

        if (objetivo.tieneSalidaRegistrada()) {
            mostrarInfo("El vehículo " + objetivo.getCodigo() + " ya tiene una salida registrada.");
            return;
        }

        try {
            objetivo.calcularEstadia(LocalDateTime.now());
            dao.editar(objetivo);

            cargarTabla();
            limpiarFormulario();
            mostrarExito("Salida registrada para " + objetivo.getCodigo() + ". Estadía: " + objetivo.getValorEstadiaFormateado() + ".");
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Error al registrar la salida: " + e.getMessage());
        }
    }

    @FXML
    private void onRestablecer() {
        limpiarFormulario();
        txtBuscar.clear();
        cargarTabla();
        mostrarInfo("Formulario restablecido.");
    }

    @FXML
    private void onEliminar() {
        Vehiculo objetivo = (vehiculoSeleccionado != null) ? vehiculoSeleccionado : tabla.getSelectionModel().getSelectedItem();
        if (objetivo == null) {
            mostrarError("Seleccione un vehículo en la tabla para eliminar.");
            return;
        }

        try {
            dao.eliminar(objetivo.getId());
            cargarTabla();
            limpiarFormulario();
            mostrarExito("Vehículo " + objetivo.getCodigo() + " eliminado.");
        } catch (Exception e) {
            mostrarError("Error al eliminar el vehículo: " + e.getMessage());
        }
    }

    private int parsearEntero(String texto, String mensajeError) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException(mensajeError);
        }
    }

    private void actualizarCamposPorTipo() {
        boolean haySeleccion = vehiculoSeleccionado != null;
        boolean puedeEditarSeleccion = haySeleccion && !vehiculoSeleccionado.tieneSalidaRegistrada();
        String tipo = cbTipo.getValue();
        boolean esAuto = Auto.TIPO.equals(tipo);
        boolean esMoto = Moto.TIPO.equals(tipo);
        boolean hayTipoSeleccionado = esAuto || esMoto;

        cbTipo.setDisable(haySeleccion);
        txtPatente.setDisable(haySeleccion ? !puedeEditarSeleccion : !hayTipoSeleccionado);
        tpAuto.setDisable(haySeleccion ? (!puedeEditarSeleccion || !esAuto) : !esAuto);
        tpMoto.setDisable(haySeleccion ? (!puedeEditarSeleccion || !esMoto) : !esMoto);
        tpRegistrar.setDisable(!haySeleccion && !hayTipoSeleccionado);

        if (!esAuto && !haySeleccion) {
            txtPuertas.clear();
        }
        if (!esMoto && !haySeleccion) {
            txtCilindrada.clear();
        }

        btnEntrada.setDisable(haySeleccion);
        btnSalida.setDisable(!haySeleccion || vehiculoSeleccionado.tieneSalidaRegistrada());
        btnEliminar.setDisable(!haySeleccion);
    }

    private void cargarTabla() {
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.listar()));
        } catch (Exception e) {
            tabla.getItems().clear();
            mostrarError("Error al cargar los vehículos: " + e.getMessage());
        }
    }

    private void limpiarFormulario() {
        vehiculoSeleccionado = null;
        cbTipo.setValue(null);
        txtPatente.clear();
        txtPuertas.clear();
        txtCilindrada.clear();
        tabla.getSelectionModel().clearSelection();
        actualizarCamposPorTipo();
    }

    private void mostrarExito(String mensaje) {
        mostrarMensaje(mensaje, "#eef5ec", "#a9cfa1", "#1e4620");
    }

    private void mostrarInfo(String mensaje) {
        mostrarMensaje(mensaje, "#eef3f8", "#a8c1d9", "#1f3a56");
    }

    private void mostrarError(String mensaje) {
        mostrarMensaje(mensaje, "#fbeeee", "#e0a3a3", "#8a1f1f");
    }

    private void mostrarMensaje(String mensaje, String fondo, String borde, String texto) {
        lblNotificaciones.setStyle("-fx-padding: 8 10 8 10; -fx-background-color: " + fondo
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";");
        lblNotificaciones.setText(mensaje);
    }
}