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
            default:
                return estado;
        }
    }

    public static String cuenta(String numeroCuenta) {
        return numeroCuenta == null ? "—" : numeroCuenta;
    }
}