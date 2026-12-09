package cl.duoc.amunacion.model;

import cl.duoc.amunacion.dao.DatoInvalidoException;

public class Venta {
    private final String codigo;
    private final Cliente cliente;
    private Arma arma;
    private EstadoVenta estado;
    public Venta(String codigo, Arma arma, Cliente cliente) {
        this(codigo, arma, cliente, EstadoVenta.EN_TRAMITE);
    }

    public Venta(String codigo, Arma arma, Cliente cliente, EstadoVenta estado) {
        if (arma == null) {
            throw new DatoInvalidoException("La venta debe incluir un arma.");
        }
        if (cliente == null) {
            throw new DatoInvalidoException("La venta debe estar asociada a un cliente.");
        }
        if (estado == null) {
            throw new DatoInvalidoException("La venta debe tener un estado.");
        }
        char prefijo = arma.getPrefijoCodigo();
        this.codigo = Validador.validarFormato(codigo, "código de venta", prefijo + "-\\d{4}", prefijo + "-0001");
        this.arma = arma;
        this.cliente = cliente;
        this.estado = estado;
    }

    public String getTipo() {
        return arma.getTipo();
    }

    public int getCostoRevision() {
        return arma.calcularCostoRevision();
    }

    public int getDiasEntrega() {
        if (arma instanceof Entregable entregable) {
            return entregable.diasEntrega();
        }
        return 0;
    }


    public EstadoVenta avanzarEstado() {
        EstadoVenta siguiente = estado.siguiente();
        if (siguiente == null) {
            throw new IllegalStateException("La venta " + codigo + " ya está " + estado
                    + " (estado final) y no puede avanzar.");
        }
        estado = siguiente;
        return estado;
    }


    public EstadoVenta avanzarEstado(EstadoVenta destino) {
        EstadoVenta siguiente = estado.siguiente();
        if (destino != siguiente) {
            String permitido = (siguiente == null) ? "ninguno (estado final)" : siguiente.getEtiqueta();
            throw new IllegalStateException("La venta " + codigo + " está " + estado
                    + " y no puede pasar a " + destino + ". Estado permitido: " + permitido);
        }
        return avanzarEstado();
    }

    public boolean puedeModificarse() {
        return !estado.esFinal();
    }

    public boolean puedeEliminarse() {
        return !estado.esFinal();
    }

    public void verificarModificable() {
        if (!puedeModificarse()) {
            throw new IllegalStateException("La venta " + codigo + " está " + estado
                    + " y ya no puede editarse.");
        }
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Arma getArma() {
        return arma;
    }

    public void setArma(Arma arma) {
        verificarModificable();
        if (arma == null) {
            throw new DatoInvalidoException("La venta debe incluir un arma.");
        }
        if (arma.getPrefijoCodigo() != this.arma.getPrefijoCodigo()) {
            throw new DatoInvalidoException("No se puede cambiar el tipo de arma de la venta " + codigo
                    + ": su código empieza con " + this.arma.getPrefijoCodigo());
        }
        this.arma = arma;
    }

    public EstadoVenta getEstado() {
        return estado;
    }

    @Override
    public String toString() {
        return codigo + " | " + arma + " | " + cliente.getNombreCompleto() + " | " + estado;
    }
}
