package cl.dsy1102.caso09.model;

public abstract class Vehiculo {
    private long id;
    private String codigo;
    private String patente;

    public Vehiculo(String codigo, String patente) {
        this.codigo = (codigo == null) ? "" : codigo.trim().toUpperCase();
        setPatente(patente);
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

    public abstract String getTipo();

    public abstract double calcularResultado();

    @Override
    public String toString() {
        return "Vehiculo{" +
                "id=" + id +
                ", codigo='" + codigo + '\'' +
                ", patente='" + patente + '\'' +
                '}';
    }
}