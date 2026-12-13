package cl.dsy1102.caso09.model;

public class Moto extends Vehiculo {

    public static final String TIPO = "Moto";
    private static final double COBRO_INICIAL = 900.0;

    private int cilindrada;

    public Moto(String codigo, String patente, int cilindrada) {
        super(codigo, patente);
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
    public double calcularResultado() {
        return COBRO_INICIAL;
    }

    @Override
    public String toString() {
        return "Moto{" +
                "id=" + getId() +
                ", codigo='" + getCodigo() + '\'' +
                ", patente='" + getPatente() + '\'' +
                ", cilindrada=" + cilindrada +
                '}';
    }
}