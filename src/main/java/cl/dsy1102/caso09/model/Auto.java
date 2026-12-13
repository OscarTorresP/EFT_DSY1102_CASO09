package cl.dsy1102.caso09.model;

public class Auto extends Vehiculo {

    public static final String TIPO = "Auto";
    private static final double COBRO_INICIAL = 1500.0;

    private int puertas;

    public Auto(String codigo, String patente, int puertas) {
        super(codigo, patente);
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
    public double calcularResultado() {
        return COBRO_INICIAL;
    }

    @Override
    public String toString() {
        return "Auto{" +
                "id=" + getId() +
                ", codigo='" + getCodigo() + '\'' +
                ", patente='" + getPatente() + '\'' +
                ", puertas=" + puertas +
                '}';
    }
}