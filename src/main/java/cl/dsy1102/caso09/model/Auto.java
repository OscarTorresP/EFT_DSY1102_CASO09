package cl.dsy1102.caso09.model;

import java.time.LocalDateTime;

public class Auto extends Vehiculo {

    public static final String TIPO = "Auto";
    public static final double TARIFA_HORA = 1500.0;

    private int puertas;

    public Auto(String codigo, String patente, int puertas) {
        super(codigo, patente);
        setPuertas(puertas);
    }

    public Auto(long id, String codigo, String patente, int puertas, LocalDateTime fechaIngreso, LocalDateTime fechaSalida, double valorEstadia) {
        super(id, codigo, patente, fechaIngreso, fechaSalida, valorEstadia);
        setPuertas(puertas);
    }

    public int getPuertas() {
        return puertas;
    }

    public void setPuertas(int puertas) {
        if (puertas <= 0) {
            throw new IllegalArgumentException("La cantidad de puertas debe ser mayor a 0.");
        }
        this.puertas = puertas;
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
        return "Auto{" +
                "id=" + getId() +
                ", codigo='" + getCodigo() + '\'' +
                ", patente='" + getPatente() + '\'' +
                ", puertas=" + puertas +
                ", fechaIngreso=" + getFechaIngreso() +
                ", fechaSalida=" + getFechaSalida() +
                ", valorEstadia=" + getValorEstadia() +
                '}';
    }
}