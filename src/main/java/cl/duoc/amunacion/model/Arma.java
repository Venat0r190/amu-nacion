package cl.duoc.amunacion.model;

public abstract class Arma {

    public static final int MARCA_MIN = 2;
    public static final int MARCA_MAX = 20;
    public static final int MODELO_MIN = 2;
    public static final int MODELO_MAX = 30;
    public static final int PRECIO_MIN = 50_000;
    public static final int PRECIO_MAX = 1_000_000;

    private int id;
    private String marca;
    private String modelo;
    private int precio;

    protected Arma(String marca, String modelo, int precio) {
        setMarca(marca);
        setModelo(modelo);
        setPrecio(precio);
    }


    public int getId() {
        return id;
    }


    public void setId(int id) {
        if (id < 0) {
            throw new DatoInvalidoException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        this.marca = Validador.validarTexto(marca, "marca", MARCA_MIN, MARCA_MAX);
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        this.modelo = Validador.validarTexto(modelo, "modelo", MODELO_MIN, MODELO_MAX);
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        this.precio = Validador.validarRango(precio, "precio", PRECIO_MIN, PRECIO_MAX);
    }

//RETURN ESCOPETA O RIFLE
    public abstract String getTipo();

//LETRA CON LA QUE EMPIEZA CODIGO DE VENTA: R O E
    public abstract char getPrefijoCodigo();

//COSTO REVISION TECNICA
    public abstract int calcularCostoRevision();

    @Override
    public String toString() {
        return getTipo() + " " + marca + " " + modelo;
    }
}
