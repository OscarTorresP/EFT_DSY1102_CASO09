package cl.dsy1102.caso09.dao;

import cl.dsy1102.caso09.model.Vehiculo;
import java.util.List;

public interface IntVehiculosDAO {
    List<Vehiculo> listar() throws Exception;
    List<Vehiculo> buscar(String filtro) throws Exception;
    void registrar(Vehiculo vehiculo) throws Exception;
    void editar(Vehiculo vehiculo) throws Exception;
    void eliminar(long id) throws Exception;
}