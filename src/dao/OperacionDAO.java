package dao;

import conexiones.Conexion;
import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import Modelo.Cuenta;
import modelo.ResultadosOperacion;

public class OperacionDAO {

    public static final BigDecimal SALDO_MAXIMO = new BigDecimal("9999999999999.99");

    public ResultadosOperacion depositar(int idDestino, BigDecimal monto) throws SQLException {
        try (Connection con = Conexion.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                Cuenta destino = bloquear(con, idDestino);

                if (!"ACTIVA".equals(destino.getEstado())) {
                    return rechazar(con, null, idDestino, "DEPOSITO", monto,
                            "La cuenta de destino está cerrada.");
                }
                BigDecimal nuevoSaldo = destino.getSaldo().add(monto);
                if (nuevoSaldo.compareTo(SALDO_MAXIMO) > 0) {
                    return rechazar(con, null, idDestino, "DEPOSITO", monto,
                            "El depósito supera la capacidad máxima del saldo.");
                }

                actualizarSaldo(con, idDestino, nuevoSaldo);
                registrarMovimiento(con, null, idDestino, "DEPOSITO", monto,
                        "APLICADO", "Depósito aplicado correctamente.");
                con.commit();
                return new ResultadosOperacion(true, "Depósito aplicado correctamente.");
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public ResultadosOperacion retirar(int idOrigen, BigDecimal monto) throws SQLException {
        try (Connection con = Conexion.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                Cuenta origen = bloquear(con, idOrigen);

                if (!"ACTIVA".equals(origen.getEstado())) {
                    return rechazar(con, idOrigen, null, "RETIRO", monto,
                            "La cuenta de origen está cerrada.");
                }
                if (origen.getSaldo().compareTo(monto) < 0) {
                    return rechazar(con, idOrigen, null, "RETIRO", monto,
                            "Fondos insuficientes.");
                }

                actualizarSaldo(con, idOrigen, origen.getSaldo().subtract(monto));
                registrarMovimiento(con, idOrigen, null, "RETIRO", monto,
                        "APLICADO", "Retiro aplicado correctamente.");
                con.commit();
                return new ResultadosOperacion(true, "Retiro aplicado correctamente.");
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    public ResultadosOperacion transferir(int idOrigen, int idDestino, BigDecimal monto,
            boolean simularError) throws SQLException {
        if (idOrigen == idDestino) {
            throw new IllegalArgumentException("La cuenta de origen y la de destino deben ser diferentes.");
        }
        try (Connection con = Conexion.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                Cuenta origen;
                Cuenta destino;
                if (idOrigen < idDestino) {
                    origen = bloquear(con, idOrigen);
                    destino = bloquear(con, idDestino);
                } else {
                    destino = bloquear(con, idDestino);
                    origen = bloquear(con, idOrigen);
                }

                if (!"ACTIVA".equals(origen.getEstado())) {
                    return rechazar(con, idOrigen, idDestino, "TRANSFERENCIA", monto,
                            "La cuenta de origen está cerrada.");
                }
                if (!"ACTIVA".equals(destino.getEstado())) {
                    return rechazar(con, idOrigen, idDestino, "TRANSFERENCIA", monto,
                            "La cuenta de destino está cerrada.");
                }
                if (origen.getSaldo().compareTo(monto) < 0) {
                    return rechazar(con, idOrigen, idDestino, "TRANSFERENCIA", monto,
                            "Fondos insuficientes.");
                }
                BigDecimal saldoDestino = destino.getSaldo().add(monto);
                if (saldoDestino.compareTo(SALDO_MAXIMO) > 0) {
                    return rechazar(con, idOrigen, idDestino, "TRANSFERENCIA", monto,
                            "La transferencia supera la capacidad máxima del saldo de destino.");
                }

                actualizarSaldo(con, idOrigen, origen.getSaldo().subtract(monto));
                if (simularError) {
                    throw new SQLException("Error simulado en la transferencia");
                }
                actualizarSaldo(con, idDestino, saldoDestino);

                registrarMovimiento(con, idOrigen, idDestino, "TRANSFERENCIA", monto,
                        "APLICADO", "Transferencia aplicada correctamente.");
                con.commit();
                return new ResultadosOperacion(true, "Transferencia aplicada correctamente.");
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private Cuenta bloquear(Connection con, int idCuenta) throws SQLException {
        String sql = "SELECT saldo, estado FROM cuentas WHERE id_cuenta = ? FOR UPDATE";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCuenta);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new IllegalArgumentException("La cuenta seleccionada no existe.");
                }
                Cuenta c = new Cuenta();
                c.setIdCuenta(idCuenta);
                c.setSaldo(rs.getBigDecimal("saldo"));
                c.setEstado(rs.getString("estado"));
                return c;
            }
        }
    }

    private void actualizarSaldo(Connection con, int idCuenta, BigDecimal nuevoSaldo)
            throws SQLException {
        String sql = "UPDATE cuentas SET saldo = ? WHERE id_cuenta = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, nuevoSaldo);
            ps.setInt(2, idCuenta);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("La actualización del saldo no afectó exactamente un registro.");
            }
        }
    }

    private void registrarMovimiento(Connection con, Integer idOrigen, Integer idDestino,
            String tipo, BigDecimal monto, String estado,
            String detalle) throws SQLException {
        String sql = "{CALL sp_registrar_movimiento(?, ?, ?, ?, ?, ?)}";
        try (CallableStatement cs = con.prepareCall(sql)) {
            if (idOrigen == null) {
                cs.setNull(1, Types.INTEGER);
            } else {
                cs.setInt(1, idOrigen);
            }
            if (idDestino == null) {
                cs.setNull(2, Types.INTEGER);
            } else {
                cs.setInt(2, idDestino);
            }
            cs.setString(3, tipo);
            cs.setBigDecimal(4, monto);
            cs.setString(5, estado);
            cs.setString(6, detalle);
            cs.execute();
        }
    }

    private ResultadosOperacion rechazar(Connection con, Integer idOrigen, Integer idDestino,
            String tipo, BigDecimal monto, String motivo)
            throws SQLException {
        registrarMovimiento(con, idOrigen, idDestino, tipo, monto, "RECHAZADO", motivo);
        con.commit();
        return new ResultadosOperacion(false, motivo);
    }
}
