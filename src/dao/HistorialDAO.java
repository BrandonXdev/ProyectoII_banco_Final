package dao;

import conexiones.Conexion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import Modelo.Movimiento;

public class HistorialDAO {

    public List<Movimiento> consultar(String filtroCuenta) throws SQLException {
        List<Movimiento> lista = new ArrayList<>();
        boolean hayFiltro = !filtroCuenta.isEmpty();

        String sql = "SELECT m.id_movimiento, m.fecha, m.tipo, "
                + "o.numero_cuenta AS origen, d.numero_cuenta AS destino, "
                + "m.monto, m.estado, m.detalle "
                + "FROM movimientos m "
                + "LEFT JOIN cuentas o ON m.cuenta_origen = o.id_cuenta "
                + "LEFT JOIN cuentas d ON m.cuenta_destino = d.id_cuenta ";
        if (hayFiltro) {
            sql += "WHERE o.numero_cuenta LIKE ? OR d.numero_cuenta LIKE ? ";
        }
        sql += "ORDER BY m.fecha DESC, m.id_movimiento DESC";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (hayFiltro) {
                ps.setString(1, "%" + filtroCuenta + "%");
                ps.setString(2, "%" + filtroCuenta + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Movimiento m = new Movimiento();
                    m.setIdMovimiento(rs.getInt("id_movimiento"));
                    m.setFecha(rs.getTimestamp("fecha"));
                    m.setTipo(rs.getString("tipo"));
                    m.setCuentaOrigen(rs.getString("origen"));
                    m.setCuentaDestino(rs.getString("destino"));
                    m.setMonto(rs.getBigDecimal("monto"));
                    m.setEstado(rs.getString("estado"));
                    m.setDetalle(rs.getString("detalle"));
                    lista.add(m);
                }
            }
        }
        return lista;
    }
}
