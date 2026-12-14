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
    @FXML private TableColumn<Vehiculo, String> colHoras;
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
        colHoras.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getHorasFormateadas()));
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
            if (vehiculoSeleccionado == null) {
                String tipo = cbTipo.getValue();
                if (tipo == null || tipo.isBlank()) {
                    mostrarError("Debe seleccionar el tipo de vehículo (Auto o Moto).");
                    return;
                }

                String patente = txtPatente.getText();
                Vehiculo nuevoVehiculo;

                if (Auto.TIPO.equals(tipo)) {
                    int puertas = Integer.parseInt(txtPuertas.getText().trim());
                    nuevoVehiculo = new Auto("", patente, puertas);
                } else if (Moto.TIPO.equals(tipo)) {
                    int cilindrada = Integer.parseInt(txtCilindrada.getText().trim());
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
                return;
            }

            if (!vehiculoEnEdicion()) {
                mostrarInfo("El vehículo " + vehiculoSeleccionado.getCodigo() + " ya tiene una salida registrada y no se puede editar.");
                return;
            }

            Vehiculo vehiculoEditado = editorVehiculo(vehiculoSeleccionado);
            dao.editar(vehiculoEditado);

            cargarTabla();
            limpiarFormulario();
            mostrarExito("Datos actualizados para el vehículo " + vehiculoEditado.getCodigo() + ".");
        } catch (Exception e) {
            mostrarError("Error al guardar los datos: " + e.getMessage());
        }
    }

    private boolean vehiculoEnEdicion() {
        return vehiculoSeleccionado != null && !vehiculoSeleccionado.tieneSalidaRegistrada();
    }

    private Vehiculo editorVehiculo(Vehiculo base) {
        String tipo = cbTipo.getValue();
        if (tipo == null || tipo.isBlank()) {
            throw new IllegalArgumentException("Debe seleccionar el tipo de vehículo (Auto o Moto).");
        }

        String patente = txtPatente.getText();
        String prefijoNuevo = Auto.TIPO.equals(tipo) ? "A" : "B";
        String codigoActualizado = actualizarPrefijoCodigo(base.getCodigo(), prefijoNuevo);

        if (Auto.TIPO.equals(tipo)) {
            int puertas = Integer.parseInt(txtPuertas.getText().trim());
            return new Auto(
                    base.getId(),
                    codigoActualizado,
                    patente,
                    puertas,
                    base.getFechaIngreso(),
                    base.getFechaSalida(),
                    base.getValorEstadia()
            );
        }

        if (Moto.TIPO.equals(tipo)) {
            int cilindrada = Integer.parseInt(txtCilindrada.getText().trim());
            return new Moto(
                    base.getId(),
                    codigoActualizado,
                    patente,
                    cilindrada,
                    base.getFechaIngreso(),
                    base.getFechaSalida(),
                    base.getValorEstadia()
            );
        }

        throw new IllegalArgumentException("Tipo de vehículo no válido.");
    }

    private String actualizarPrefijoCodigo(String codigoActual, String nuevoPrefijo) {
        if (codigoActual == null || codigoActual.isBlank()) {
            return "";
        }
        String limpio = codigoActual.trim().toUpperCase();
        int guion = limpio.indexOf('-');
        if (guion >= 0 && guion + 1 < limpio.length()) {
            return nuevoPrefijo + limpio.substring(guion);
        }
        return nuevoPrefijo + "-" + limpio;
    }

    @FXML
    private void onSalida() {
        Vehiculo base = (vehiculoSeleccionado != null) ? vehiculoSeleccionado : tabla.getSelectionModel().getSelectedItem();
        if (base == null) {
            mostrarError("Seleccione un vehículo en la tabla para registrar su salida.");
            return;
        }

        if (base.tieneSalidaRegistrada()) {
            mostrarInfo("El vehículo " + base.getCodigo() + " ya tiene una salida registrada.");
            return;
        }

        try {
            Vehiculo vehiculoActualizado = editorVehiculo(base);
            double horas = vehiculoActualizado.calcularEstadia(LocalDateTime.now());
            vehiculoActualizado.calcularTarifa(horas);
            dao.editar(vehiculoActualizado);

            cargarTabla();
            limpiarFormulario();
            mostrarExito("Salida registrada para " + vehiculoActualizado.getCodigo() + ". Estadía: " + vehiculoActualizado.getValorEstadiaFormateado() + ".");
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
        Vehiculo vehiculo = (vehiculoSeleccionado != null) ? vehiculoSeleccionado : tabla.getSelectionModel().getSelectedItem();
        if (vehiculo == null) {
            mostrarError("Seleccione un vehículo en la tabla para eliminar.");
            return;
        }

        try {
            dao.eliminar(vehiculo.getId());
            cargarTabla();
            limpiarFormulario();
            mostrarExito("Vehículo " + vehiculo.getCodigo() + " eliminado.");
        } catch (Exception e) {
            mostrarError("Error al eliminar el vehículo: " + e.getMessage());
        }
    }

    private void actualizarCamposPorTipo() {
        boolean haySeleccion = vehiculoSeleccionado != null;
        boolean enEdicion = vehiculoEnEdicion();
        String tipo = cbTipo.getValue();
        boolean esAuto = Auto.TIPO.equals(tipo);
        boolean esMoto = Moto.TIPO.equals(tipo);
        boolean hayTipoSeleccionado = esAuto || esMoto;

        cbTipo.setDisable(haySeleccion && !enEdicion);
        txtPatente.setDisable(haySeleccion ? !enEdicion : !hayTipoSeleccionado);
        tpAuto.setDisable(haySeleccion ? (!enEdicion || !esAuto) : !esAuto);
        tpMoto.setDisable(haySeleccion ? (!enEdicion || !esMoto) : !esMoto);
        tpRegistrar.setDisable(!haySeleccion && !hayTipoSeleccionado);

        if (!esAuto && !haySeleccion) {
            txtPuertas.clear();
        }
        if (!esMoto && !haySeleccion) {
            txtCilindrada.clear();
        }

        btnEntrada.setDisable(haySeleccion && !enEdicion);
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
                + "; -fx-border-color: " + borde + "; -fx-text-fill: " + texto + ";-fx-background-radius: 15; -fx-border-radius:15;");
        lblNotificaciones.setText(mensaje);
    }
}