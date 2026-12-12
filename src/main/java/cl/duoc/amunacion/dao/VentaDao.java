package cl.duoc.amunacion.dao;
//import
import cl.duoc.amunacion.model.Cliente;
import cl.duoc.amunacion.model.EstadoVenta;
import cl.duoc.amunacion.model.Venta;

import java.util.List;
import java.util.Optional;

// Métodos para guardar,buscar, actualizar y eliminar ventas

public interface VentaDao {

    //guarda
    void guardar(Venta venta);

    Optional<Venta> buscarPorCodigo(String codigo);

    List<Venta> listarTodas();

    List<Venta> buscarPorCriterio(String texto, EstadoVenta estado);

    //actualiza

    void actualizar(Venta venta);

    EstadoVenta avanzarEstado(String codigo);

    //elimina
    void eliminar(String codigo);

    List<Cliente> listarClientes();

    void registrarCliente(Cliente cliente);
}