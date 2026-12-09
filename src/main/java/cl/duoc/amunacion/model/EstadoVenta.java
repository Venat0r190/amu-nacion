package cl.duoc.amunacion.model;

import cl.duoc.amunacion.dao.DatoInvalidoException;

public enum EstadoVenta {
    EN_TRAMITE("En trámite"),
    AUTORIZADA("Autorizada"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoVenta(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoVenta siguiente() {
        EstadoVenta[] todos = values();
        if (ordinal() < todos.length - 1) {
            return todos[ordinal() + 1];
        }
        return null;
    }

    public boolean esFinal() {
        return siguiente() == null;
    }

    public static EstadoVenta desdeEtiqueta(String etiqueta) {
        for (EstadoVenta estado : values()) {
            if (estado.etiqueta.equalsIgnoreCase(etiqueta)) {
                return estado;
            }
        }
        throw new DatoInvalidoException("El estado '" + etiqueta + "' no existe. Las opciones son; En trámite, autorizada o entregada.");
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
