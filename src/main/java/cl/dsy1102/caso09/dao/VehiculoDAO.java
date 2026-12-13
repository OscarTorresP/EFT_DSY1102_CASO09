package cl.dsy1102.caso09.dao;

import cl.dsy1102.caso09.conexion.ConexionBD;
import cl.dsy1102.caso09.model.Auto;
import cl.dsy1102.caso09.model.Moto;
import cl.dsy1102.caso09.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO implements IntVehiculosDAO {

    private static final String COLUMNAS_SELECT =
            "id, codigo, patente, tipo, puertas, cilindrada, fecha_ingreso, fecha_salida, valor_estadia";

    @Override
    public List<Vehiculo> listar() throws Exception {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT " + COLUMNAS_SELECT + " FROM vehiculo ORDER BY id";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            while (resultado.next()) {
                lista.add(mapearVehiculo(resultado));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error de sistema al listar los vehículos.", e);
        }

        return lista;
    }

    @Override
    public List<Vehiculo> buscar(String filtro) throws Exception {
        if (filtro == null || filtro.isBlank()) {
            return listar();
        }

        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT " + COLUMNAS_SELECT + " FROM vehiculo "
                + "WHERE UPPER(codigo) LIKE UPPER(?) OR UPPER(patente) LIKE UPPER(?) "
                + "ORDER BY id";

        String patron = "%" + filtro.trim() + "%";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, patron);
            consulta.setString(2, patron);

            try (ResultSet resultado = consulta.executeQuery()) {
                while (resultado.next()) {
                    lista.add(mapearVehiculo(resultado));
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error de sistema al buscar vehículos.", e);
        }

        return lista;
    }

    @Override
    public void registrar(Vehiculo vehiculo) throws Exception {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }

        LocalDateTime ingreso = (vehiculo.getFechaIngreso() != null)
                ? vehiculo.getFechaIngreso()
                : LocalDateTime.now();

        String prefijo = (vehiculo instanceof Auto) ? "A" : "B";
        String codigoTemporal = (vehiculo.getCodigo() == null || vehiculo.getCodigo().isBlank())
                ? prefijo
                : vehiculo.getCodigo();

        String sqlInsert = "INSERT INTO vehiculo "
                + "(codigo, patente, tipo, puertas, cilindrada, fecha_ingreso, fecha_salida, valor_estadia) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        String sqlUpdateCodigo = "UPDATE vehiculo SET codigo = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);

            try {
                long idGenerado;

                try (PreparedStatement consulta = conexion.prepareStatement(sqlInsert, new String[]{"ID"})) {
                    consulta.setString(1, codigoTemporal);
                    consulta.setString(2, vehiculo.getPatente());
                    asignarCamposVehiculo(consulta, 3, vehiculo, ingreso);
                    consulta.executeUpdate();

                    try (ResultSet claves = consulta.getGeneratedKeys()) {
                        if (claves.next()) {
                            idGenerado = claves.getLong(1);
                        } else {
                            throw new IllegalStateException("No se pudo obtener el ID generado para el vehículo.");
                        }
                    }
                }

                String codigoGenerado = String.format("%s-%02d", prefijo, idGenerado);

                try (PreparedStatement actCodigo = conexion.prepareStatement(sqlUpdateCodigo)) {
                    actCodigo.setString(1, codigoGenerado);
                    actCodigo.setLong(2, idGenerado);
                    actCodigo.executeUpdate();
                }

                conexion.commit();
                vehiculo.setId(idGenerado);
                vehiculo.setCodigo(codigoGenerado);
                vehiculo.setFechaIngreso(ingreso);
            } catch (Exception e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error de sistema al registrar el vehículo.", e);
        }
    }

    @Override
    public void editar(Vehiculo vehiculo) throws Exception {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }

        String sql = "UPDATE vehiculo "
                + "SET codigo = ?, patente = ?, tipo = ?, puertas = ?, cilindrada = ?, "
                + "fecha_ingreso = ?, fecha_salida = ?, valor_estadia = ? "
                + "WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            LocalDateTime ingreso = (vehiculo.getFechaIngreso() != null)
                    ? vehiculo.getFechaIngreso()
                    : LocalDateTime.now();

            consulta.setString(1, vehiculo.getCodigo());
            consulta.setString(2, vehiculo.getPatente());
            asignarCamposVehiculo(consulta, 3, vehiculo, ingreso);
            consulta.setLong(9, vehiculo.getId());

            int filas = consulta.executeUpdate();
            if (filas == 0) {
                throw new IllegalStateException("No se encontró el vehículo con ID " + vehiculo.getId() + " para actualizar.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error de sistema al actualizar el vehículo.", e);
        }
    }

    @Override
    public void eliminar(long id) throws Exception {
        String sql = "DELETE FROM vehiculo WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setLong(1, id);

            int filas = consulta.executeUpdate();
            if (filas == 0) {
                throw new IllegalStateException("No se encontró el vehículo con ID " + id + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error de sistema al eliminar el vehículo.", e);
        }
    }

    private void asignarCamposVehiculo(PreparedStatement consulta, int indiceInicio, Vehiculo vehiculo, LocalDateTime ingreso)
            throws SQLException {
        consulta.setString(indiceInicio, vehiculo.getTipo());

        if (vehiculo instanceof Auto auto) {
            consulta.setInt(indiceInicio + 1, auto.getPuertas());
            consulta.setNull(indiceInicio + 2, Types.NUMERIC);
        } else if (vehiculo instanceof Moto moto) {
            consulta.setNull(indiceInicio + 1, Types.NUMERIC);
            consulta.setInt(indiceInicio + 2, moto.getCilindrada());
        } else {
            throw new IllegalArgumentException("Tipo de vehículo no soportado: " + vehiculo.getTipo());
        }

        consulta.setTimestamp(indiceInicio + 3, Timestamp.valueOf(ingreso));

        if (vehiculo.getFechaSalida() != null) {
            consulta.setTimestamp(indiceInicio + 4, Timestamp.valueOf(vehiculo.getFechaSalida()));
            consulta.setDouble(indiceInicio + 5, vehiculo.getValorEstadia());
        } else {
            consulta.setNull(indiceInicio + 4, Types.TIMESTAMP);
            consulta.setNull(indiceInicio + 5, Types.NUMERIC);
        }
    }

    private Vehiculo mapearVehiculo(ResultSet resultado) throws SQLException {
        long id = resultado.getLong("id");
        String codigo = resultado.getString("codigo");
        String patente = resultado.getString("patente");
        String tipo = resultado.getString("tipo");

        Timestamp tsIngreso = resultado.getTimestamp("fecha_ingreso");
        LocalDateTime fechaIngreso = (tsIngreso != null) ? tsIngreso.toLocalDateTime() : LocalDateTime.now();

        Timestamp tsSalida = resultado.getTimestamp("fecha_salida");
        LocalDateTime fechaSalida = (tsSalida != null) ? tsSalida.toLocalDateTime() : null;

        double valorRaw = resultado.getDouble("valor_estadia");
        double valorEstadia = resultado.wasNull() ? 0.0 : valorRaw;

        if (Auto.TIPO.equalsIgnoreCase(tipo)) {
            int puertas = resultado.getInt("puertas");
            return new Auto(id, codigo, patente, puertas, fechaIngreso, fechaSalida, valorEstadia);
        }
        if (Moto.TIPO.equalsIgnoreCase(tipo)) {
            int cilindrada = resultado.getInt("cilindrada");
            return new Moto(id, codigo, patente, cilindrada, fechaIngreso, fechaSalida, valorEstadia);
        }

        throw new IllegalStateException("Tipo de vehículo no soportado en base de datos: " + tipo);
    }
}