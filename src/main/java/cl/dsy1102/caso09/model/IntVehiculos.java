package cl.dsy1102.caso09.model;

import java.time.LocalDateTime;

public interface IntVehiculos {
    double calcularEstadia(LocalDateTime salida);
    double calcularTarifa(double horas);
}