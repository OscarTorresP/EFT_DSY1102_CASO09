package cl.dsy1102.caso09.controller;

import cl.dsy1102.caso09.dao.IntVehiculosDAO;
import cl.dsy1102.caso09.dao.VehiculoDAO;
import cl.dsy1102.caso09.model.Auto;
import cl.dsy1102.caso09.model.Moto;
import cl.dsy1102.caso09.model.Vehiculo;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ListCell;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

public class MainController {

    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");
    private final IntVehiculosDAO dao = new VehiculoDAO();

    @FXML private ComboBox<String> cbTipo;
    @FXML private TextField txtBuscar;
    @FXML private TextField txtPatente;
    @FXML private TextField txtPuertas;
    @FXML private TextField txtCilindrada;
    @FXML private TitledPane tpAuto;
    @FXML private TitledPane tpMoto;
    @FXML private Label lblNotificaciones;
    @FXML private Button btnNuevo;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    @FXML private Button btnEliminar;
    @FXML private TableView<Vehiculo> tabla;
    @FXML private TableColumn<Vehiculo, String> colCodigo;
    @FXML private TableColumn<Vehiculo, String> colPatente;
    @FXML private TableColumn<Vehiculo, String> colTipo;
    @FXML private TableColumn<Vehiculo, String> colResultado;

    private Vehiculo vehiculoEnEdicion;

    @FXML
    private void initialize() {
        cbTipo.setItems(FXCollections.observableArrayList(Auto.TIPO, Moto.TIPO));
        cbTipo.valueProperty().addListener((obs, anterior, actual) -> actualizarCamposPorTipo());

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colPatente.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatente()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colResultado.setCellValueFactory(c -> new SimpleStringProperty(formatearResultado(c.getValue().calcularResultado())));

        tabla.setPlaceholder(new Label("No hay vehículos para mostrar."));

        tabla.getSelectionModel().selectedItemProperty().addListener((obs, anterior, seleccionado) -> {
            if (seleccionado != null) {
                cargarEnFormulario(seleccionado);
            }
        });

        txtBuscar.textProperty().addListener((obs, anterior, actual) -> filtrarVehiculos(actual));

        limpiarFormulario();
        cargarTabla();
    }

    @FXML
    private void onNuevo() {
        limpiarFormulario();
        cbTipo.requestFocus();
        mostrarInfo("Formulario reiniciado. Seleccione un tipo de vehículo para comenzar.");
    }

    @FXML
    private void onGuardar() {
        try {
            String tipo = cbTipo.getValue();
            if (tipo == null || tipo.isBlank()) {
                mostrarError("Debe seleccionar el tipo de vehículo (Auto o Moto).");
                return;
            }

            String patente = txtPatente.getText();
            if (patente == null || patente.isBlank()) {
                mostrarError("Debe ingresar una patente.");
                return;
            }

            if (vehiculoEnEdicion == null) {
                Vehiculo nuevo = construirVehiculoDesdeFormulario(tipo, "", patente);
                dao.registrar(nuevo);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Vehículo registrado con código " + nuevo.getCodigo() + ".");
            } else {
                Vehiculo editado = construirVehiculoDesdeFormulario(tipo, vehiculoEnEdicion.getCodigo(), patente);
                editado.setId(vehiculoEnEdicion.getId());
                dao.editar(editado);
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Vehículo actualizado correctamente.");
            }
        } catch (IllegalArgumentException e) {
            mostrarError(e.getMessage());
        } catch (Exception e) {
            mostrarError("Error al guardar el vehículo: " + e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        limpiarFormulario();
        mostrarInfo("Operación cancelada.");
    }

    @FXML
    private void onEliminar() {
        Vehiculo seleccionado = tabla.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarError("Seleccione un vehículo de la tabla para eliminar.");
            return;
        }

        Alert confirmacion = new Alert(Alert.AlertType.CONFIRMATION);
        confirmacion.setTitle("Confirmar eliminación");
        confirmacion.setHeaderText("¿Eliminar vehículo?");
        confirmacion.setContentText("Se eliminará el vehículo " + seleccionado.getCodigo()
                + " (" + seleccionado.getPatente() + ").");

        Optional<ButtonType> respuesta = confirmacion.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                dao.eliminar(seleccionado.getId());
                cargarTabla();
                limpiarFormulario();
                mostrarExito("Vehículo eliminado correctamente.");
            } catch (Exception e) {
                mostrarError("Error al eliminar el vehículo: " + e.getMessage());
            }
        }
    }

    private Vehiculo construirVehiculoDesdeFormulario(String tipo, String codigo, String patente) {
        if (Auto.TIPO.equals(tipo)) {
            int puertas = parsearEnteroPositivo(txtPuertas.getText(), "cantidad de puertas");
            return new Auto(codigo, patente, puertas);
        } else if (Moto.TIPO.equals(tipo)) {
            int cilindrada = parsearEnteroPositivo(txtCilindrada.getText(), "cilindrada");
            return new Moto(codigo, patente, cilindrada);
        } else {
            throw new IllegalArgumentException("Tipo de vehículo no válido: " + tipo);
        }
    }

    private int parsearEnteroPositivo(String valor, String nombreCampo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar la " + nombreCampo + ".");
        }
        try {
            int numero = Integer.parseInt(valor.trim());
            if (numero <= 0) {
                throw new IllegalArgumentException("La " + nombreCampo + " debe ser mayor a 0.");
            }
            return numero;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("La " + nombreCampo + " debe ser un número entero válido.");
        }
    }

    private void cargarEnFormulario(Vehiculo vehiculo) {
        vehiculoEnEdicion = vehiculo;
        cbTipo.setValue(vehiculo.getTipo());
        cbTipo.setDisable(true);
        txtPatente.setText(vehiculo.getPatente());

        if (vehiculo instanceof Auto auto) {
            txtPuertas.setText(String.valueOf(auto.getPuertas()));
            txtCilindrada.clear();
        } else if (vehiculo instanceof Moto moto) {
            txtCilindrada.setText(String.valueOf(moto.getCilindrada()));
            txtPuertas.clear();
        }

        btnNuevo.setDisable(false);
        btnCancelar.setDisable(false);
        btnEliminar.setDisable(false);
        actualizarCamposPorTipo();
    }

    private void filtrarVehiculos(String filtro) {
        try {
            List<Vehiculo> resultados = dao.buscar(filtro);
            tabla.setItems(FXCollections.observableArrayList(resultados));
        } catch (Exception e) {
            mostrarError("Error al filtrar vehículos: " + e.getMessage());
        }
    }

    private String formatearResultado(double resultado) {
        return String.format(LOCALE_CL, "$%,.0f", resultado);
    }

    private void actualizarCamposPorTipo() {
        String tipoSeleccionado = cbTipo.getValue();
        boolean hayTipo = tipoSeleccionado != null && !tipoSeleccionado.isBlank();
        boolean esAuto = Auto.TIPO.equals(tipoSeleccionado);
        boolean esMoto = Moto.TIPO.equals(tipoSeleccionado);

        txtPatente.setDisable(!hayTipo);
        tpAuto.setDisable(!esAuto);
        tpMoto.setDisable(!esMoto);
        btnCancelar.setDisable(!hayTipo);

        if (!hayTipo) {
            txtPatente.clear();
        }
        if (!esAuto) {
            txtPuertas.clear();
        }
        if (!esMoto) {
            txtCilindrada.clear();
        }
    }

    private void cargarTabla() {
        tabla.getItems().clear();
        try {
            tabla.setItems(FXCollections.observableArrayList(dao.listar()));
        } catch (Exception e) {
            tabla.getItems().clear();
            mostrarError("Error al leer la información: " + e.getMessage());
        }
    }
    private void resetearComboTipo() {
        cbTipo.getSelectionModel().clearSelection();
        cbTipo.setValue(null);

        cbTipo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(cbTipo.getPromptText());
                } else {
                    setText(item);
                }
            }
        });
    }
    private void limpiarFormulario() {
        vehiculoEnEdicion = null;
        cbTipo.getSelectionModel().clearSelection();
        cbTipo.setDisable(false);
        cbTipo.setValue(null);
        resetearComboTipo();
        txtPatente.clear();
        txtPuertas.clear();
        txtBuscar.clear();
        txtCilindrada.clear();
        btnNuevo.setDisable(false);
        btnCancelar.setDisable(true);
        btnEliminar.setDisable(true);
        actualizarCamposPorTipo();
        tabla.getSelectionModel().clearSelection();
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