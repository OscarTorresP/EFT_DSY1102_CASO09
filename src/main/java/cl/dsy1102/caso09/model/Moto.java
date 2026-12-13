package cl.dsy1102.caso09.model;

import java.time.LocalDateTime;

public class Moto extends Vehiculo {

    public static final String TIPO = "Moto";
    public static final double TARIFA_HORA = 900.0;

    private int cilindrada;

    public Moto(String codigo, String patente, int cilindrada) {
        super(codigo, patente);
        setCilindrada(cilindrada);
    }

    public Moto(long id, String codigo, String patente, int cilindrada, LocalDateTime fechaIngreso, LocalDateTime fechaSalida, double valorEstadia) {
        super(id, codigo, patente, fechaIngreso, fechaSalida, valorEstadia);
        setCilindrada(cilindrada);
    }

    public int getCilindrada() {
        return cilindrada;
    }

    public void setCilindrada(int cilindrada) {
        if (cilindrada <= 0) {
            throw new IllegalArgumentException("La cilindrada debe ser mayor a 0.");
        }
        this.cilindrada = cilindrada;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double getTarifaHora() {
        return TARIFA_HORA;
    }

    @Override
    public String toString() {
        return "Moto{" +
                "id=" + getId() +
                ", codigo='" + getCodigo() + '\'' +
                ", patente='" + getPatente() + '\'' +
                ", cilindrada=" + cilindrada +
                ", fechaIngreso=" + getFechaIngreso() +
                ", fechaSalida=" + getFechaSalida() +
                ", valorEstadia=" + getValorEstadia() +
                '}';
    }
}