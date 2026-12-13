package cl.duoc.amunacion.dao;

import cl.duoc.amunacion.model.Cliente;
import cl.duoc.amunacion.model.EstadoVenta;
import cl.duoc.amunacion.model.Venta;

import java.util.List;
import java.util.Optional;

public class VentaRepository {

    private static VentaRepository instancia;
    private final VentaDao dao;

    private VentaRepository(VentaDao dao) {this.dao = dao;}

    public static void inicializar(VentaDao dao) {
        if (dao == null) {
            throw new IllegalArgumentException("Se necesita un VentaDao para crear el repositorio.");
        }
        instancia = new VentaRepository(dao);
    }

    public static VentaRepository getInstancia() {
        if (instancia == null) {
            throw new IllegalStateException("El repositorio no está inicializado");
        }
        return instancia;
    }
    public void registrarVenta(Venta venta) {
        dao.guardar(venta);
    }

    public Optional<Venta> buscarPorCodigo(String codigo) {
        return dao.buscarPorCodigo(codigo);
    }

    public List<Venta> obtenerTodas() {
        return dao.listarTodas();
    }

    public List<Venta> filtrarVentas(String texto, EstadoVenta estado) {
        return dao.buscarPorCriterio(texto, estado);
    }

    public void actualizarVenta(Venta venta) {
        dao.actualizar(venta);
    }

    public EstadoVenta avanzarEstadoVenta(String codigo) {
        return dao.avanzarEstado(codigo);
    }

    public void eliminarVenta(String codigo) {
        dao.eliminar(codigo);
    }

    public List<Cliente> obtenerClientes() {
        return dao.listarClientes();
    }

    public void registrarCliente(Cliente cliente) {
        dao.registrarCliente(cliente);
    }
}
