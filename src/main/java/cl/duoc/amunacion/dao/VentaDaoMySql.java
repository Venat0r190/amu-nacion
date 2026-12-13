package cl.duoc.amunacion.dao;

import cl.duoc.amunacion.conexion.ConexionBD;
import cl.duoc.amunacion.model.*;

import javax.swing.table.TableRowSorter;
import java.sql.*;
import java.util.*;

public class VentaDaoMySql implements VentaDao {


//CONSULTA BASE
    private static final int TIPO_ESCOPETA = 1;
    private static final int TIPO_RIFLE = 2;

    private static final String AYUDA = "Verifica que MySQL esté encendido y la BD esté creada ";

    private static final String SQL_SELECT_VENTAS = """
            SELECT v.codigo, v.rut_cliente, v.id_estado,
                   a.id AS id_arma, a.id_tipo, a.marca, a.modelo, a.precio,
                   a.calibre, a.largo_canon, a.mira, a.capacidad_cargador,
                   c.nombre, c.apellido, c.telefono, c.id_credencial
              FROM venta v
              JOIN arma a ON a.id = v.id_arma
              JOIN cliente c ON c.rut = v.rut_cliente
            """;


    private static final String SQL_OBTENER_CLIENTES =
            "SELECT rut, nombre, apellido, telefono, id_credencial FROM cliente ORDER BY apellido, nombre";

    private static final String SQL_EXISTE_CLIENTE = "SELECT COUNT(*) FROM cliente WHERE rut = ?";
    private static final String SQL_EXISTE_VENTA = "SELECT COUNT(*) FROM venta WHERE codigo = ?";

    private static final String SQL_INSERTAR_CLIENTE =
            "INSERT INTO cliente (rut, nombre, apellido, telefono, id_credencial) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_INSERTAR_ARMA = """
            INSERT INTO arma (id_tipo, marca, modelo, precio, calibre, largo_canon, mira, capacidad_cargador)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)
            """;
    private static final String SQL_INSERTAR_VENTA =
            "INSERT INTO venta (codigo, rut_cliente, id_arma, id_estado) VALUES (?, ?, ?, ?)";

    private static final String SQL_DATOS_VENTA = "SELECT id_arma, id_estado FROM venta WHERE codigo = ?";

    private static final String SQL_ACTUALIZAR_ARMA = """
            UPDATE arma
               SET marca = ?, modelo = ?, precio = ?,
                   calibre = ?, largo_canon = ?, mira = ?, capacidad_cargador = ?
             WHERE id = ?
            """;

    private static final String SQL_ACTUALIZAR_ESTADO = "UPDATE venta SET id_estado = ? WHERE codigo = ?";
    private static final String SQL_ELIMINAR_VENTA = "DELETE FROM venta WHERE codigo = ?";
    private static final String SQL_ELIMINAR_ARMA = "DELETE FROM arma WHERE id = ?";



//ASIGNAR VALORES
    @FunctionalInterface
    private interface Parametros {
        void asignar(PreparedStatement sentencia) throws SQLException;

    }

//DATOS GUARDADOS DE VENTAS. PARA MODIF. O ELIMIAR
    private record DatosVenta(int idArma, EstadoVenta estado) {
}

//CONSULTAS

    @Override
    public List<Venta> listarTodas() {
        try (Connection conexion = ConexionBD.conectar()) {
            return consultarVentas(conexion, SQL_SELECT_VENTAS + "ORDER BY v.codigo",
                    sentencia -> { }, new LinkedHashMap<>());
        } catch (SQLException e) {
            throw error("No se pudieron cargar ventas.", e);
        }
    }

    @Override
    public Optional<Venta> buscarPorCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            return Optional.empty();
        }
        try (Connection conexion = ConexionBD.conectar()) {
            List<Venta> encontradas = consultarVentas(conexion, SQL_SELECT_VENTAS + "WHERE v.codigo = ?",
                    sentencia -> sentencia.setString(1, codigo.trim()), new LinkedHashMap<>());
            return encontradas.isEmpty() ? Optional.empty() : Optional.of(encontradas.get(0));
        } catch (SQLException e) {
            throw error("No se encontró la venta " + codigo, e);
        }
    }


    @Override
    public List<Venta> buscarPorCriterio(String texto, EstadoVenta estado) {
        String filtro = (texto == null) ? "" : texto.trim();

        StringBuilder sql = new StringBuilder(SQL_SELECT_VENTAS).append("WHERE 1=1");
        if(estado != null) {
            sql.append("AND v.id_estado = ?");
        }
        if (!filtro.isEmpty()) {
            sql.append(" AND (v.codigo LIKE ? OR c.rut LIKE ? OR CONCAT(c.nombre, ' ', c.apellido) LIKE ?")
                    .append("OR a.marca LIKE ? OR a.modelo LIKE ?)");
        }
        sql.append("ORDER BY v.codigo");

        try (Connection conexion = ConexionBD.conectar()) {
            return consultarVentas(conexion, sql.toString(), sentencia -> {
                int indice = 1;
                if (estado != null) {
                    sentencia.setInt(indice++, idEstado(estado));
                }
                if (!filtro.isEmpty()) {
                    String patron = "%" + escaparComodines(filtro) + "%";
                    for (int i = 0; i < 5; i++) {
                        sentencia.setString(indice++, patron);
                    }
                }
            }, new LinkedHashMap<>());
        }catch (SQLException e) {
            throw error("No se pudo filtrar las ventas.", e);
        }
    }

    @Override
    public List<Cliente> listarClientes() {
        try (Connection conexion = ConexionBD.conectar()) {
            Map<String, Cliente> clientes = new LinkedHashMap<>();
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_OBTENER_CLIENTES);
                ResultSet resultados = sentencia.executeQuery()) {
                while (resultados.next()) {
                    String rut = resultados.getString("rut");
                    clientes.put(rut, construirCliente(resultados, rut));
                }
            }
            //ASOCIAR CADA CLIENTE CON LAS VENTAS QUE TENGA
            consultarVentas(conexion, SQL_SELECT_VENTAS + "ORDER BY v.codigo", sentencia -> { }, clientes);
            return new ArrayList<>(clientes.values());
        } catch (SQLException e) {
            throw error("No fue posible cargar los clientes.", e);
        }
    }


//ESCRITURA DE LOS DATOS

    @Override
    public void registrarCliente(Cliente cliente) {
        if (cliente == null) {
            throw new DatoInvalidoException("El cliente no puede quedar vacio.");
        }
        try (Connection conexion = ConexionBD.conectar()) {
            if (existe(conexion, SQL_EXISTE_CLIENTE, cliente.getRut())) {
                throw new DatoInvalidoException("Ya existe un cliente con ese rut" + cliente.getRut()
                    + "seleccionalo desde la lista de clientes.");
            }
            insertarCliente(conexion, cliente);
        }catch (SQLException e) {
            throw new DatoInvalidoException("No fue posible registrar al cliente" + cliente.getRut() + e);
        }
    }

//GUARDA LA VENTA CON ARMA CORRESPONDIENTE

    @Override
    public void guardar(Venta venta) {
        if (venta == null) {
            throw new DatoInvalidoException("La venta no puede estar vacia.");
        }
        Connection conexion = null;
        try {
            conexion = ConexionBD.conectar();
            conexion.setAutoCommit(false);

            if (existe(conexion, SQL_EXISTE_VENTA, venta.getCodigo())) {
                throw new DatoInvalidoException("Ya existe una venta con ese codigo " + venta.getCodigo());
            }
            Cliente cliente = venta.getCliente();
            if (!existe(conexion, SQL_EXISTE_CLIENTE, cliente.getRut())) {
                insertarCliente(conexion, cliente);
            }
            int idArma = insertarArma(conexion, venta.getArma());
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_VENTA)) {
                sentencia.setString(1,venta.getCodigo());
                sentencia.setString(2, cliente.getRut());
                sentencia.setInt(3, idArma);
                sentencia.setInt(4, idEstado(venta.getEstado()));
                exigirUnaFila(sentencia.executeUpdate(), "No fue posible guardar la venta" + venta.getCodigo());
            }
            conexion.commit();

            //SE ACTUALIZA OBJETO CON ID de la base de datos
            venta.getArma().setId(idArma);
            if(!cliente.getVentas().contains(venta)) {
                cliente.agregarVenta(venta);
            }
        } catch (SQLException e) {
            deshacer(conexion);
            throw error("No se pudo guardar la venta" + venta.getCodigo(), e);
        }catch (RuntimeException e) {
            deshacer(conexion);
            throw e;
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

//SE ACTUALIZAN DATOS DEL ARMA EN VENTA
    @Override
    public void actualizar(Venta venta) {
        if (venta == null) {
            throw new DatoInvalidoException("La venta no puede estar vacía.");
        }
        Connection conexion = null;
        try {
            conexion = ConexionBD.conectar();
            conexion.setAutoCommit(false);

            DatosVenta guardada = leerDatosVenta(conexion, venta.getCodigo());
            if (guardada == null) {
                throw new DatoInvalidoException("No existe la venta " + venta.getCodigo() + " para actualizar.");
            }
            // R1: también se controla aquí, por si la ventana tenía datos desactualizados
            if (guardada.estado().esFinal()) {
                throw new IllegalStateException("La venta " + venta.getCodigo() + " está "
                        + guardada.estado() + " y ya no puede editarse.");
            }

            Arma arma = venta.getArma();
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_ARMA)) {
                sentencia.setString(1, arma.getMarca());
                sentencia.setString(2, arma.getModelo());
                sentencia.setInt(3, arma.getPrecio());
                asignarDatosPropios(sentencia, 4, arma);
                sentencia.setInt(8, guardada.idArma());
                exigirUnaFila(sentencia.executeUpdate(),
                        "No se pudo actualizar la venta " + venta.getCodigo());
            }
            conexion.commit();
            arma.setId(guardada.idArma());
        } catch (SQLException e) {
            deshacer(conexion);
            throw error("No se pudo actualizar la venta " + venta.getCodigo(), e);
        } catch (RuntimeException e) {
            deshacer(conexion);
            throw e;
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }

//SE VALIDA QUE SOLO SE AVANCE AL SIGUIENTE ESTADO DISPON.
    @Override
    public EstadoVenta avanzarEstado(String codigo) {
        Venta venta = buscarPorCodigo(codigo)
                .orElseThrow(() -> new DatoInvalidoException("No se encontró la venta con código " + codigo));
        EstadoVenta nuevoEstado = venta.avanzarEstado();

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement sentencia = conexion.prepareStatement(SQL_ACTUALIZAR_ESTADO)) {
            sentencia.setInt(1, idEstado(nuevoEstado));
            sentencia.setString(2, venta.getCodigo());
            exigirUnaFila(sentencia.executeUpdate(),
                    "No se pudo cambiar el estado de la venta " + venta.getCodigo());
        } catch (SQLException e) {
            throw error("No se pudo cambiar el estado de la venta " + codigo, e);
        }
        return nuevoEstado;
    }

//ELIMINA LA VENTA CON EL ARMA
    @Override
    public void eliminar(String codigo) {
        Connection conexion = null;
        try {
            conexion = ConexionBD.conectar();
            conexion.setAutoCommit(false);

            DatosVenta guardada = leerDatosVenta(conexion, codigo);
            if (guardada == null) {
                throw new DatoInvalidoException("No se encontró la venta con código " + codigo);
            }
            if (guardada.estado().esFinal()) {
                throw new IllegalStateException("La venta " + codigo + " está "
                        + guardada.estado() + " y no puede eliminarse.");
            }

            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR_VENTA)) {
                sentencia.setString(1, codigo);
                exigirUnaFila(sentencia.executeUpdate(), "No se pudo eliminar la venta " + codigo);
            }
            try (PreparedStatement sentencia = conexion.prepareStatement(SQL_ELIMINAR_ARMA)) {
                sentencia.setInt(1, guardada.idArma());
                exigirUnaFila(sentencia.executeUpdate(), "No se pudo eliminar el arma de la venta " + codigo);
            }
            conexion.commit();
        } catch (SQLException e) {
            deshacer(conexion);
            throw error("No se pudo eliminar la venta " + codigo, e);
        } catch (RuntimeException e) {
            deshacer(conexion);
            throw e;
        } finally {
            ConexionBD.cerrar(conexion);
        }
    }


//EJECUTA UNA CONSULTA Y CONVIERTE CADA FILA EN VENTA.
// LOS CLIENTES SE REUTILIZAN POR RUT PARA TENER TODAS LAS VENTAS EN UN MISMO OBJ.

    private List<Venta> consultarVentas(Connection conexion, String sql, Parametros parametros,
                                        Map<String, Cliente> clientes) throws SQLException {
        List<Venta> ventas = new ArrayList<>();
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            parametros.asignar(sentencia);
            try (ResultSet resultados = sentencia.executeQuery()) {
                while (resultados.next()) {
                    ventas.add(construirVenta(resultados, clientes));
                }
            }
        }
        return ventas;
    }

    private Venta construirVenta(ResultSet fila, Map<String, Cliente> clientes) throws SQLException {
        String codigo = fila.getString("Codigo");
        try {
            String rut = fila.getString("rut_cliente");
            Cliente cliente = clientes.get(rut);
            if (cliente == null) {
                cliente = construirCliente(fila, rut);
                clientes.put(rut, cliente);
            }
            Venta venta = new Venta(codigo, construirArma(fila), cliente, estadoDesdeId(fila.getInt("id_estado")));
            cliente.agregarVenta(venta);
            return venta;
        } catch (DatoInvalidoException e) {
            throw new PersistenciaException("Los datos guardados de la venta" + codigo
                + "no son validos: " + e.getMessage(), e);
        }
    }

    private Cliente construirCliente(ResultSet fila, String rut) throws SQLException {
        return new Cliente(rut, fila.getString("nombre"), fila.getString("apellido"),
                fila.getString("telefono"), fila.getString("id_credencial"));

    }

//RECONSTRUYE ESC. O RIFLE SEGUN TIPO, CON EL ID
    private Arma construirArma(ResultSet fila) throws SQLException {
        int id = fila.getInt("id_arma");
        int tipo = fila.getInt("id_tipo");
        String marca = fila.getString("marca");
        String modelo = fila.getString("modelo");
        int precio = fila.getInt("precio");

        Arma arma;
        if (tipo == TIPO_ESCOPETA) {
            arma = new Escopeta(marca, modelo, precio, fila.getInt("calibre"), fila.getInt("largo_canon"));
        }else if (tipo == TIPO_RIFLE) {
            arma = new Rifle(marca, modelo, precio, fila.getBoolean("mira"), fila.getInt("capacidad_cargador"));
        }else {
            throw new DatoInvalidoException("Tipo de arma desconocido (" + tipo + ")");
        }
        arma.setId(id);
        return arma;
    }

    private DatosVenta leerDatosVenta(Connection conexion, String codigo) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_DATOS_VENTA)) {
            sentencia.setString(1, codigo);
            try (ResultSet resultados = sentencia.executeQuery()) {
                if (!resultados.next()) {
                    return null;
                }
                return new DatosVenta(resultados.getInt("id_arma"), estadoDesdeId(resultados.getInt("id_estado")));
            }
        }
    }





    private boolean existe(Connection conexion, String sql, String valor) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(sql)) {
            sentencia.setString(1, valor);
            try (ResultSet resultados = sentencia.executeQuery()) {
                resultados.next();
                return resultados.getInt(1) > 0;
            }
        }

    }

    private void insertarCliente(Connection conexion, Cliente cliente) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_CLIENTE)) {
            sentencia.setString(1, cliente.getRut());
            sentencia.setString(2, cliente.getNombre());
            sentencia.setString(3, cliente.getApellido());
            sentencia.setString(4, cliente.getTelefono());
            sentencia.setString(5, cliente.getIdCredencial());
            exigirUnaFila(sentencia.executeUpdate(),"No se pudo registrar al cliente" + cliente.getRut());
        }
    }

//INSERTA ARMA Y REGRESA ID QUE GENERA BD
    private int insertarArma(Connection conexion, Arma arma) throws SQLException {
        try (PreparedStatement sentencia = conexion.prepareStatement(SQL_INSERTAR_ARMA, Statement.RETURN_GENERATED_KEYS)) {
            sentencia.setInt(1, (arma instanceof Escopeta) ? TIPO_ESCOPETA : TIPO_RIFLE);
            sentencia.setString(2, arma.getMarca());
            sentencia.setString(3, arma.getModelo());
            sentencia.setInt(4, arma.getPrecio());
            asignarDatosPropios(sentencia, 5, arma);
            exigirUnaFila(sentencia.executeUpdate(), "No se pudo guardar el arma.");

            try (ResultSet claves = sentencia.getGeneratedKeys()) {
                if (!claves.next()) {
                    throw new PersistenciaException("No se pudo obtener el identificador del arma guardada.");
                }
                return claves.getInt(1);
            }
        }
    }

//ASIGNA 4 PARAM. CALIBRE,LARGO DE CAÑON, MIRA Y CAPACIDAD CARGADOR. SI NO CORRESPONDE QUEDA NULL
    private void asignarDatosPropios(PreparedStatement sentencia, int desde, Arma arma) throws SQLException {
        if (arma instanceof Escopeta escopeta) {
            sentencia.setInt(desde, escopeta.getCalibre());
            sentencia.setInt(desde + 1, escopeta.getLargoCanon());
            sentencia.setNull(desde + 2, Types.BOOLEAN);
            sentencia.setNull(desde + 3, Types.INTEGER);
        } else if (arma instanceof Rifle rifle) {
            sentencia.setNull(desde, Types.INTEGER);
            sentencia.setNull(desde + 1, Types.INTEGER);
            sentencia.setBoolean(desde + 2, rifle.isMira());
            sentencia.setInt(desde + 3, rifle.getCapacidadCargador());
        } else {
            throw new DatoInvalidoException("Tipo de arma no soportado: " + arma.getTipo() + ".");
        }
    }

//VERIFICA LAS FILAS AFECTADAS
    private void exigirUnaFila(int filasAfectadas, String mensaje) {
        if (filasAfectadas != 1) {
            throw new PersistenciaException(mensaje + " No se modificó ningún registro.");
        }
    }

    private void deshacer(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.rollback();
        } catch (SQLException e) {
            System.err.println("[BD] No se pudo deshacer la transacción: " + e.getMessage());
        }
    }

//CONVERSIONES Y MSJES
    private static int idEstado(EstadoVenta estado) { return estado.ordinal() + 1; }

    private static EstadoVenta estadoDesdeId(int id) {
        EstadoVenta[] estados = EstadoVenta.values();
        if (id < 1 || id > estados.length) {
            throw new DatoInvalidoException("Estado desconocido (" + id + ")");
        }
        return estados [id - 1];
    }

//QUE SE BUSQUE COMO TEXTO NORMAL EN UN "LIKE"
    private static String escaparComodines(String texto) {
        return texto.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
    }
//MENSAJE PARA LA PANTALLA
    private PersistenciaException error(String mensaje, SQLException causa) {
        System.err.println("[BD]" + mensaje + "detalle: " + causa.getMessage());
        return new PersistenciaException(mensaje + AYUDA, causa);
    }










}