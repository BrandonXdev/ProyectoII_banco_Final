package dao;

import conexiones.Conexion;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import Modelo.Cuenta;

public class CuentaDAO {

    private static final String SELECT_CUENTAS
            = "SELECT c.id_cuenta, c.id_cliente, cl.nombre, c.numero_cuenta, "
            + "c.saldo, c.fecha_apertura, c.estado "
            + "FROM cuentas c INNER JOIN clientes cl ON c.id_cliente = cl.id_cliente ";

    public int crear(int idCliente) throws SQLException {
        String sql = "{CALL sp_crear_cuenta(?, ?)}";
        try (Connection con = Conexion.obtenerConexion(); CallableStatement cs = con.prepareCall(sql)) {
            cs.setInt(1, idCliente);
            cs.registerOutParameter(2, Types.INTEGER);
            cs.execute();
            return cs.getInt(2);
        }
    }

    public List<Cuenta> listarTodas() throws SQLException {
        List<Cuenta> lista = new ArrayList<>();
        String sql = SELECT_CUENTAS + "ORDER BY c.id_cuenta";
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(armarCuenta(rs));
            }
        }
        return lista;
    }

    public List<Cuenta> listarPorCliente(int idCliente) throws SQLException {
        List<Cuenta> lista = new ArrayList<>();
        String sql = SELECT_CUENTAS + "WHERE c.id_cliente = ? ORDER BY c.id_cuenta";
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(armarCuenta(rs));
                }
            }
        }
        return lista;
    }

    public int cerrar(int idCuenta) throws SQLException {
        String sql = "UPDATE cuentas SET estado = 'CERRADA' "
                + "WHERE id_cuenta = ? AND estado = 'ACTIVA' AND saldo = 0";
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            return ps.executeUpdate();
        }
    }

    private Cuenta armarCuenta(ResultSet rs) throws SQLException {
        Cuenta c = new Cuenta();
        c.setIdCuenta(rs.getInt("id_cuenta"));
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setNombreCliente(rs.getString("nombre"));
        c.setNumeroCuenta(rs.getString("numero_cuenta"));
        c.setSaldo(rs.getBigDecimal("saldo"));
        c.setFechaApertura(rs.getTimestamp("fecha_apertura"));
        c.setEstado(rs.getString("estado"));
        return c;
    }
}
