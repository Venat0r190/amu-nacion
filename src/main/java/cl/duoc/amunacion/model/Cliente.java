package cl.duoc.amunacion.model;

import cl.duoc.amunacion.dao.DatoInvalidoException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

public class Cliente {

    private final String rut;
    private String nombre;
    private String apellido;
    private String telefono;
    private String idCredencial;
    private final List<Venta> ventas = new ArrayList<>();

    public Cliente(String rut, String nombre, String apellido, String telefono, String idCredencial) {
        this.rut = Validador.validarFormato(rut, "RUT", "\\d{7,8}-[\\dkK]", "12345678-9");
        setNombre(nombre);
        setApellido(apellido);
        setTelefono(telefono);
        setIdCredencial(idCredencial);
    }



    public String getRut() {
        return rut;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = Validador.validarTexto(nombre, "nombre", 2, 30);
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = Validador.validarTexto(apellido, "apellido", 2, 30);
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = Validador.validarFormato(telefono, "teléfono", "\\d{9}", "912345678");
    }

    public String getIdCredencial() {
        return idCredencial;
    }

    public void setIdCredencial(String idCredencial) {
        this.idCredencial = Validador.validarTexto(idCredencial, "ID de credencial", 3, 15);
    }

    public List<Venta> getVentas() {
        return Collections.unmodifiableList(ventas);
    }


    public void agregarVenta(Venta venta) {
        if (venta == null) {
            throw new DatoInvalidoException("No es posible agregar una venta vacía.");
        }
        if (venta.getCliente() != this) {
            throw new DatoInvalidoException("La venta " + venta.getCodigo() + " pertenece a otro cliente.");
        }
        for (Venta existente : ventas) {
            if (existente.getCodigo().equals(venta.getCodigo())) {
                throw new DatoInvalidoException("Ya existe una venta con el código " + venta.getCodigo());
            }
        }
        ventas.add(venta);
    }


    public boolean eliminarVenta(String codigo) {
        Iterator<Venta> iterador = ventas.iterator();
        while (iterador.hasNext()) {
            Venta venta = iterador.next();
            if (venta.getCodigo().equals(codigo)) {
                if (!venta.puedeEliminarse()) {
                    throw new IllegalStateException("La venta " + codigo + " ya está entregada y no puede eliminarse.");
                }
                iterador.remove();
                return true;
            }
        }
        return false;
    }

    public int contarVentas() {
        return ventas.size();
    }

    public int contarVentas(EstadoVenta estado) {
        int total = 0;
        for (Venta venta : ventas) {
            if (venta.getEstado() == estado) {
                total++;
            }
        }
        return total;
    }

    @Override
    public String toString() {
        return getNombreCompleto() + " (" + rut + ")";
    }

}
