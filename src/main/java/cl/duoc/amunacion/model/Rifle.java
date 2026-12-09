package cl.duoc.amunacion.model;

public class Rifle extends Arma implements Entregable {

    public static final String TIPO = "Rifle";
    public static final char PREFIJO = 'R';
    public static final int CARGADOR_MIN = 1;
    public static final int CARGADOR_MAX = 10;

    private static final int COSTO_BASE = 50_000;
    private static final int RECARGO_MIRA = 15_000;
    private static final int DIAS_ENTREGA_NORMAL = 3;
    private static final int DIAS_ENTREGA_CARGADOR_LLENO = 7;

    private boolean mira;
    private int capacidadCargador;

    public Rifle(String marca, String modelo, int precio, boolean mira, int capacidadCargador) {
        super(marca, modelo, precio);
        this.mira =mira;
        setCapacidadCargador(capacidadCargador);
    }

    public boolean isMira() { return mira;}
    public void setMira(boolean mira) { this.mira = mira; }
    public int getCapacidadCargador() { return capacidadCargador; }

    public void setCapacidadCargador(int capacidadCargador) {
        this.capacidadCargador = Validador.validarRango(capacidadCargador, "capacidad del cargador",
                CARGADOR_MIN, CARGADOR_MAX);
    }

    @Override
    public String getTipo(){return TIPO;}
    @Override
    public char getPrefijoCodigo(){return PREFIJO;}
    @Override
    public int calcularCostoRevision() {
        int costo = COSTO_BASE;
        if (mira) {
            costo += RECARGO_MIRA;
        }
        return costo;
    }

    @Override
    public int diasEntrega() {
        if (capacidadCargador == CARGADOR_MAX) {
            return DIAS_ENTREGA_CARGADOR_LLENO;
        }
        return DIAS_ENTREGA_NORMAL;
    }














}
