package cl.duoc.amunacion.dao;

import cl.duoc.amunacion.model.Cliente;
import cl.duoc.amunacion.model.Escopeta;
import cl.duoc.amunacion.model.EstadoVenta;
import cl.duoc.amunacion.model.Rifle;
import cl.duoc.amunacion.model.Venta;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


// guarda ventas y clientes en memoria mientras el programa está abierto

public class VentaDaoMemoria implements VentaDao {

    //se guardan las ventas por código y los clientes por rut

    private final Map<String, Venta> ventas = new LinkedHashMap<>();
    private final Map<String, Cliente> clientes = new LinkedHashMap<>();

    public VentaDaoMemoria() {
        cargarDatosPrueba();
    }
    //Carga clientes y ventas de ejemplo al iniciar para no partir con la tabla vacía
    private void cargarDatosPrueba() {
        Cliente cliente1 = new Cliente("12345678-9", "Carlos", "Mendoza", "987654321", "CRED-101");
        Cliente cliente2 = new Cliente("9876543-2", "Valentina", "Rojas", "912345678", "CRED-202");
        Cliente cliente3 = new Cliente("15432198-K", "Matías", "Soto", "956781234", "CRED-303");

        registrarCliente(cliente1);
        registrarCliente(cliente2);
        registrarCliente(cliente3);

        Escopeta escopeta1 = new Escopeta("Benelli", "M4 Tactical", 650000, 12, 47);
        Rifle rifle1 = new Rifle("Remington", "700 SPS", 780000, true, 5);
        Escopeta escopeta2 = new Escopeta("Beretta", "A400 Xplor", 890000, 20, 71);
        Rifle rifle2 = new Rifle("Tikka", "T3x Lite", 920000, true, 10);

        guardar(new Venta("E-0001", escopeta1, cliente1, EstadoVenta.EN_TRAMITE));
        guardar(new Venta("R-0001", rifle1, cliente2, EstadoVenta.AUTORIZADA));
        guardar(new Venta("E-0002", escopeta2, cliente3, EstadoVenta.ENTREGADA));
        guardar(new Venta("R-0002", rifle2, cliente1, EstadoVenta.EN_TRAMITE));
    }

    @Override
    public void guardar(Venta venta) {
        if (venta == null) {
            throw new DatoInvalidoException("La venta no puede estar vacía.");
        }
        String clave = venta.getCodigo().toUpperCase();
        if (ventas.containsKey(clave)) {
            throw new DatoInvalidoException("Ya existe una venta con el código " + clave);
        }

        Cliente cliente = venta.getCliente();
        clientes.putIfAbsent(cliente.getRut().toUpperCase(), cliente);
        cliente.agregarVenta(venta);
        ventas.put(clave, venta);
    }

    @Override
    public Optional<Venta> buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(ventas.get(codigo.trim().toUpperCase()));
    }

    @Override
    public List<Venta> listarTodas() {
        return new ArrayList<>(ventas.values());
    }

    @Override
    public List<Venta> buscarPorCriterio(String texto, EstadoVenta estado) {
        List<Venta> resultado = new ArrayList<>();
        String filtro = texto == null ? "" : texto.trim().toLowerCase();

        for (Venta venta : ventas.values()) {
            if (estado != null && venta.getEstado() != estado) {
                continue;
            }
            if (filtro.isEmpty() || coincideConTexto(venta, filtro)) {
                resultado.add(venta);
            }
        }
        return resultado;
    }

    private boolean coincideConTexto(Venta venta, String filtro) {
        return venta.getCodigo().toLowerCase().contains(filtro)
                || venta.getCliente().getRut().toLowerCase().contains(filtro)
                || venta.getCliente().getNombreCompleto().toLowerCase().contains(filtro)
                || venta.getArma().getMarca().toLowerCase().contains(filtro)
                || venta.getArma().getModelo().toLowerCase().contains(filtro);
    }

    @Override
    public void actualizar(Venta venta) {
        if (venta == null) {
            throw new DatoInvalidoException("La venta no puede estar vacía.");
        }
        String clave = venta.getCodigo().toUpperCase();
        if (!ventas.containsKey(clave)) {
            throw new DatoInvalidoException("No existe la venta " + clave + " para actualizar.");
        }
        venta.verificarModificable();
        ventas.put(clave, venta);
    }

    @Override
    public EstadoVenta avanzarEstado(String codigo) {
        Venta venta = buscarPorCodigo(codigo)
                .orElseThrow(() -> new DatoInvalidoException("No se encontró la venta con código " + codigo));
        return venta.avanzarEstado();
    }

    @Override
    public void eliminar(String codigo) {
        Venta venta = buscarPorCodigo(codigo)
                .orElseThrow(() -> new DatoInvalidoException("no se encontro la venta con ese codigo en especifico " + codigo));
        venta.getCliente().eliminarVenta(venta.getCodigo());
        ventas.remove(venta.getCodigo().toUpperCase());
    }

    @Override
    public List<Cliente> listarClientes() {
        return new ArrayList<>(clientes.values());
    }

    @Override
    public void registrarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new DatoInvalidoException("El campo de cliente no puede estar vacio.");
        }
        clientes.put(cliente.getRut().toUpperCase(), cliente);
    }
}