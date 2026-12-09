package cl.duoc.amunacion.model;

import cl.duoc.amunacion.dao.DatoInvalidoException;

import java.util.List;

public final class Validador {
    private Validador() {
    }

    public static String validarTexto(String valor, String campo, int min, int max) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatoInvalidoException("El campo '" + campo + "' es obligatorio y no puede estar vacío.");
        }
        String limpio = valor.trim();
        if (limpio.length() < min || limpio.length() > max) {
            throw new DatoInvalidoException("El campo '" + campo + "' debe tener entre " + min + " y " + max + " carácteres.");
        }
        return limpio;
    }

    public static int validarRango(int valor, String campo, int min, int max) {
        if (valor < min || valor > max) {
            throw new DatoInvalidoException("El campo '" + campo + "' debe estar entre " + min + " y " + max + ".");
        }
        return valor;
    }

    public static int validarOpcion(int valor, String campo, List<Integer> permitidos) {
        if (!permitidos.contains(valor)) {
            throw new DatoInvalidoException("El campo '" + campo + "' debe ser una de las siguientes opciones: " + permitidos);
        }
        return valor;
    }

    public static String validarFormato(String valor, String campo, String regex, String ejemplo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new DatoInvalidoException("El campo '" + campo + "' es obligatorio y no puede quedar vacío.");
        }
        String limpio = valor.trim();
        if (!limpio.matches(regex)) {
            throw new DatoInvalidoException("El campo '" + campo + "' no tiene el formato correcto. Un ejemplo válido es: " + ejemplo);
        }
        return limpio;
    }
}