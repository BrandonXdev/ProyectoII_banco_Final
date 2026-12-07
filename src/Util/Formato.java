package Util;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;

public class Formato {

    public static String colones(BigDecimal monto) {
        return String.format("₡%,.2f", monto);
    }

    public static String fecha(Timestamp fecha) {
        return new SimpleDateFormat("dd/MM/yyyy HH:mm").format(fecha);
    }

    public static String tipo(String tipo) {
        switch (tipo) {
            case "DEPOSITO":
                return "Depósito";
            case "RETIRO":
                return "Retiro";
            case "TRANSFERENCIA":
                return "Transferencia";
            default:
                return tipo;
        }
    }

    public static String estado(String estado) {
        switch (estado) {
            case "APLICADO":
                return "Aplicado";
            case "RECHAZADO":
                return "Rechazado";
            case "PENDIENTE":
                return "Pendiente";
            case "PROCESANDO":
                return "Procesando";
            case "APLICADA":
                return "Aplicada";
            case "RECHAZADA":
                return "Rechazada";
            case "ERROR":
                return "Error";
            default:
                return estado;
        }
    }

    public static String cuenta(String numeroCuenta) {
        return numeroCuenta == null ? "—" : numeroCuenta;
    }
}
