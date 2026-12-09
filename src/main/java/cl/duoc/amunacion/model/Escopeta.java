package cl.duoc.amunacion.model;

import java.util.List;

public class Escopeta extends Arma implements Entregable {

    public static final String TIPO = "Escopeta";
    public static final char PREFIJO = 'E';
    public static final List<Integer> CALIBRES_VALIDOS = List.of(12, 16, 20);
    public static final int LARGO_CANON_MIN = 40;
    public static final int LARGO_CANON_MAX = 80;

    private static final int COSTO_BASE = 40_000;
    private static final int RECARGO_CALIBRE_20 = 25_000;
    private static final int DESCUENTO_CANON_CORTO = 10_000;
    private static final int LARGO_CANON_CORTO = 50;
    private static final int DIAS_ENTREGA = 3;

    private int calibre;
    private int largoCanon;   // en centímetros

    public Escopeta(String marca, String modelo, int precio, int calibre, int largoCanon) {
        super(marca, modelo, precio);
        setCalibre(calibre);
        setLargoCanon(largoCanon);
    }

    /** Sobrecarga: reconstruye una escopeta ya almacenada, con su identificador. */
    public Escopeta(int id, String marca, String modelo, int precio, int calibre, int largoCanon) {
        this(marca, modelo, precio, calibre, largoCanon);
        setId(id);
    }

    public int getCalibre() {
        return calibre;
    }

    public void setCalibre(int calibre) {
        this.calibre = Validador.validarOpcion(calibre, "calibre", CALIBRES_VALIDOS);
    }

    public int getLargoCanon() {
        return largoCanon;
    }

    public void setLargoCanon(int largoCanon) {
        this.largoCanon = Validador.validarRango(largoCanon, "largo del cañón (cm)",
                LARGO_CANON_MIN, LARGO_CANON_MAX);
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public char getPrefijoCodigo() {
        return PREFIJO;
    }

    @Override
    public int calcularCostoRevision() {
        int costo = COSTO_BASE;
        if (calibre == 20) {
            costo += RECARGO_CALIBRE_20;
        }
        if (largoCanon < LARGO_CANON_CORTO) {
            costo -= DESCUENTO_CANON_CORTO;
        }
        return costo;
    }

    @Override
    public int diasEntrega() {
        return DIAS_ENTREGA;
    }

}
