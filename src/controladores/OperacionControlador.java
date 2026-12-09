package controladores;

import dao.CuentaDAO;
import dao.OperacionDAO;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import Modelo.Cuenta;
import modelo.ResultadosOperacion;


public class OperacionControlador {

    private final OperacionDAO operacionDAO = new OperacionDAO();
    private final CuentaDAO cuentaDAO = new CuentaDAO();

    public List<Cuenta> listarCuentas() throws Exception {
        try {
            return cuentaDAO.listarTodas();
        } catch (SQLException e) {
            throw new Exception("Error en la base de datos: " + e.getMessage());
        }
    }

    public BigDecimal leerMonto(String texto) throws Exception {
        if (texto == null) {
            throw new Exception("Ingrese el monto.");
        }
        String limpio = texto.trim().replace("₡", "").replace(" ", "").replace(",", ".");
        if (limpio.isEmpty()) {
            throw new Exception("Ingrese el monto.");
        }
        try {
            return new BigDecimal(limpio);
        } catch (NumberFormatException e) {
            throw new Exception("El monto ingresado no es válido.");
        }
    }

    public void validar(String tipo, Cuenta origen, Cuenta destino, BigDecimal monto)
            throws Exception {
        if (tipo == null || tipo.isBlank()) {
            throw new Exception("Seleccione un tipo de operación.");
        }
        if (monto == null) {
            throw new Exception("Ingrese el monto.");
        }
        if (monto.signum() <= 0) {
            throw new Exception("El monto debe ser mayor que cero.");
        }
        if (monto.stripTrailingZeros().scale() > 2) {
            throw new Exception("El monto admite como máximo dos decimales.");
        }
        if (monto.compareTo(OperacionDAO.SALDO_MAXIMO) > 0) {
            throw new Exception("El monto supera la capacidad permitida.");
        }
        if (!"DEPOSITO".equals(tipo) && origen == null) {
            throw new Exception("Seleccione la cuenta de origen.");
        }
        if (!"RETIRO".equals(tipo) && destino == null) {
            throw new Exception("Seleccione la cuenta de destino.");
        }
        if ("TRANSFERENCIA".equals(tipo) && origen.getIdCuenta() == destino.getIdCuenta()) {
            throw new Exception("La cuenta de origen y la de destino deben ser diferentes.");
        }
    }

    public ResultadosOperacion ejecutar(String tipo, Cuenta origen, Cuenta destino,
            BigDecimal monto, boolean simularError) throws Exception {
        validar(tipo, origen, destino, monto);
        try {
            switch (tipo) {
                case "DEPOSITO":
                    return operacionDAO.depositar(destino.getIdCuenta(), monto);
                case "RETIRO":
                    return operacionDAO.retirar(origen.getIdCuenta(), monto);
                default:
                    return operacionDAO.transferir(origen.getIdCuenta(),
                            destino.getIdCuenta(), monto, simularError);
            }
        } catch (SQLException e) {
            throw new Exception("Error en la base de datos: " + e.getMessage());
        }
    }
}
