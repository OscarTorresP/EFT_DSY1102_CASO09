package cl.dsy1102.caso09.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public abstract class Vehiculo implements IntVehiculos {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final Locale LOCALE_CL = Locale.forLanguageTag("es-CL");

    private long id;
    private String codigo;
    private String patente;
    private LocalDateTime fechaIngreso;
    private LocalDateTime fechaSalida;
    private double valorEstadia;

    public Vehiculo(String codigo, String patente) {
        this.codigo = (codigo == null) ? "" : codigo.trim().toUpperCase();
        setPatente(patente);
        this.fechaIngreso = LocalDateTime.now();
    }

    public Vehiculo(long id, String codigo, String patente, LocalDateTime fechaIngreso, LocalDateTime fechaSalida, double valorEstadia) {
        setId(id);
        this.codigo = (codigo == null) ? "" : codigo.trim().toUpperCase();
        setPatente(patente);
        this.fechaIngreso = (fechaIngreso != null) ? fechaIngreso : LocalDateTime.now();
        this.fechaSalida = fechaSalida;
        setValorEstadia(valorEstadia);
    }

    /**
     * Calcula la estadía en función de la diferencia de horas entre la fecha/hora
     * de ingreso y la de salida, multiplicada por la tarifa por hora del vehículo.
     * Se invoca al registrar la salida.
     */
    @Override
    public double calcularEstadia(LocalDateTime salida) {
        if (salida == null || fechaIngreso == null || salida.isBefore(fechaIngreso)) {
            setValorEstadia(0.0);
            return 0.0;
        }
        this.fechaSalida = salida;
        long minutos = Duration.between(fechaIngreso, fechaSalida).toMinutes();
        return (minutos <= 0) ? 0.0 : Math.ceil(minutos / 60.0);
    }

    @Override
    public double calcularTarifa(double horas) {
        setValorEstadia(horas * getTarifaHora());
        return this.valorEstadia;
    }

    public String getHorasFormateadas() {
        if (!tieneSalidaRegistrada() || fechaIngreso == null || fechaSalida.isBefore(fechaIngreso)) {
            return "-";
        }
        long minutos = Duration.between(fechaIngreso, fechaSalida).toMinutes();
        double horas = (minutos <= 0) ? 0.0 : Math.ceil(minutos / 60.0);
        return String.format(LOCALE_CL, "%.0f Hrs", horas);
    }

    public boolean tieneSalidaRegistrada() {
        return fechaSalida != null;
    }

    public String getFechaFormateada() {
        return (fechaIngreso != null) ? fechaIngreso.toLocalDate().format(FORMATO_FECHA) : "";
    }

    public String getHoraIngresoFormateada() {
        return (fechaIngreso != null) ? fechaIngreso.toLocalTime().format(FORMATO_HORA) : "";
    }

    public String getHoraSalidaFormateada() {
        return (fechaSalida != null) ? fechaSalida.toLocalTime().format(FORMATO_HORA) : "-";
    }

    public String getValorEstadiaFormateado() {
        if (!tieneSalidaRegistrada()) {
            return "-";
        }
        return String.format(LOCALE_CL, "$%,.0f", valorEstadia);
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigo = codigo.trim().toUpperCase();
    }

    public String getPatente() {
        return patente;
    }

    public void setPatente(String patente) {
        if (patente == null || patente.isBlank()) {
            throw new IllegalArgumentException("Debe ingresar una patente.");
        }
        this.patente = patente.trim().toUpperCase();
    }

    public LocalDateTime getFechaIngreso() {
        return fechaIngreso;
    }

    public void setFechaIngreso(LocalDateTime fechaIngreso) {
        this.fechaIngreso = fechaIngreso;
    }

    public LocalDateTime getFechaSalida() {
        return fechaSalida;
    }

    public void setFechaSalida(LocalDateTime fechaSalida) {
        this.fechaSalida = fechaSalida;
    }

    public double getValorEstadia() {
        return valorEstadia;
    }

    public void setValorEstadia(double valorEstadia) {
        if (valorEstadia < 0) {
            throw new IllegalArgumentException("El valor de estadía no puede ser negativo.");
        }
        this.valorEstadia = valorEstadia;
    }

    public abstract String getTipo();

    /**
     * Tarifa por hora según el tipo de vehículo.
     */
    public abstract double getTarifaHora();

    @Override
    public String toString() {
        return "Vehiculo{" +
                "id=" + id +
                ", codigo='" + codigo + '\'' +
                ", patente='" + patente + '\'' +
                ", fechaIngreso=" + fechaIngreso +
                ", fechaSalida=" + fechaSalida +
                ", valorEstadia=" + valorEstadia +
                '}';
    }
}