package cl.dsy1102.caso09.dao;

import cl.dsy1102.caso09.conexion.ConexionBD;
import cl.dsy1102.caso09.model.Auto;
import cl.dsy1102.caso09.model.Moto;
import cl.dsy1102.caso09.model.Vehiculo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO implements IntVehiculosDAO {

    @Override
    public List<Vehiculo> listar() throws Exception {
        List<Vehiculo> lista = new ArrayList<>();

        String sql = "SELECT id, codigo, patente, tipo, puertas, cilindrada "
                + "FROM vehiculo "
                + "ORDER BY id";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(sql);
             ResultSet resultado = consulta.executeQuery()) {

            while (resultado.next()) {
                lista.add(mapearVehiculo(resultado));
            }
        } catch (SQLException e) {
            throw new Exception("Error al listar los vehículos desde la base de datos.", e);
        }

        return lista;
    }

    @Override
    public List<Vehiculo> buscar(String filtro) throws Exception {
        if (filtro == null || filtro.isBlank()) {
            return listar();
        }

        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT id, codigo, patente, tipo, puertas, cilindrada "
                + "FROM vehiculo "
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
            throw new Exception("Error al buscar vehículos en la base de datos.", e);
        }

        return lista;
    }

    @Override
    public void registrar(Vehiculo vehiculo) throws Exception {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }

        String sqlInsert = "INSERT INTO vehiculo (codigo, patente, tipo, puertas, cilindrada) "
                + "VALUES (?, ?, ?, ?, ?)";
        String sqlUpdateCodigo = "UPDATE vehiculo SET codigo = ? WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection()) {
            conexion.setAutoCommit(false);

            try {
                long idGenerado;
                String prefijo = (vehiculo instanceof Auto) ? "A" : "B";
                String codigoInicial = (vehiculo.getCodigo() == null || vehiculo.getCodigo().isBlank())
                        ? prefijo
                        : vehiculo.getCodigo();

                try (PreparedStatement consulta = conexion.prepareStatement(sqlInsert, new String[]{"ID"})) {
                    consulta.setString(1, codigoInicial);
                    consulta.setString(2, vehiculo.getPatente());
                    consulta.setString(3, vehiculo.getTipo());

                    if (vehiculo instanceof Auto auto) {
                        consulta.setInt(4, auto.getPuertas());
                        consulta.setNull(5, Types.NUMERIC);
                    } else if (vehiculo instanceof Moto moto) {
                        consulta.setNull(4, Types.NUMERIC);
                        consulta.setInt(5, moto.getCilindrada());
                    } else {
                        throw new SQLException("Tipo de vehículo no soportado: " + vehiculo.getTipo());
                    }

                    consulta.executeUpdate();

                    try (ResultSet claves = consulta.getGeneratedKeys()) {
                        if (claves.next()) {
                            idGenerado = claves.getLong(1);
                        } else {
                            throw new SQLException("No se pudo obtener el ID generado para el vehículo.");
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
            } catch (Exception e) {
                conexion.rollback();
                throw e;
            } finally {
                conexion.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new Exception("Error al registrar el vehículo en la base de datos.", e);
        }
    }

    @Override
    public void editar(Vehiculo vehiculo) throws Exception {
        if (vehiculo == null) {
            throw new IllegalArgumentException("El vehículo no puede ser nulo.");
        }

        String sql = "UPDATE vehiculo SET codigo = ?, patente = ?, tipo = ?, puertas = ?, cilindrada = ? "
                + "WHERE id = ?";

        try (Connection conexion = ConexionBD.getConnection();
             PreparedStatement consulta = conexion.prepareStatement(sql)) {

            consulta.setString(1, vehiculo.getCodigo());
            consulta.setString(2, vehiculo.getPatente());
            consulta.setString(3, vehiculo.getTipo());

            if (vehiculo instanceof Auto auto) {
                consulta.setInt(4, auto.getPuertas());
                consulta.setNull(5, Types.NUMERIC);
            } else if (vehiculo instanceof Moto moto) {
                consulta.setNull(4, Types.NUMERIC);
                consulta.setInt(5, moto.getCilindrada());
            } else {
                throw new SQLException("Tipo de vehículo no soportado: " + vehiculo.getTipo());
            }

            consulta.setLong(6, vehiculo.getId());

            int filas = consulta.executeUpdate();
            if (filas == 0) {
                throw new Exception("No se encontró el vehículo con ID " + vehiculo.getId() + " para editar.");
            }
        } catch (SQLException e) {
            throw new Exception("Error al editar el vehículo en la base de datos.", e);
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
                throw new Exception("No se encontró el vehículo con ID " + id + " para eliminar.");
            }
        } catch (SQLException e) {
            throw new Exception("Error al eliminar el vehículo de la base de datos.", e);
        }
    }

    private Vehiculo mapearVehiculo(ResultSet resultado) throws SQLException {
        long id = resultado.getLong("id");
        String codigo = resultado.getString("codigo");
        String patente = resultado.getString("patente");
        String tipo = resultado.getString("tipo");

        Vehiculo vehiculo;
        if (Auto.TIPO.equalsIgnoreCase(tipo)) {
            int puertas = resultado.getInt("puertas");
            vehiculo = new Auto(codigo, patente, puertas);
        } else if (Moto.TIPO.equalsIgnoreCase(tipo)) {
            int cilindrada = resultado.getInt("cilindrada");
            vehiculo = new Moto(codigo, patente, cilindrada);
        } else {
            throw new SQLException("Tipo de vehículo no soportado en base de datos: " + tipo);
        }

        vehiculo.setId(id);
        return vehiculo;
    }
}