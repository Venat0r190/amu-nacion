package cl.duoc.amunacion.dao;

import cl.duoc.amunacion.conexion.ConexionBD;
import cl.duoc.amunacion.model.EstadoVenta;
import cl.duoc.amunacion.model.Venta;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Optional;

public class VentaDaoMySql implements VentaDao {


//CONSULTA BASE
    private static final int TIPO_ESCOPETA = 1;
    private static final int TIPO_RIFLE = 2;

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

















}
