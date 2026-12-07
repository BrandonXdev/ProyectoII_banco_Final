package modelo;

import Modelo.Cuenta;
import java.math.BigDecimal;

public class Solicitud {

    private final int id;
    private final String tipo;
    private final Cuenta origen;
    private final Cuenta destino;
    private final BigDecimal monto;
    private String estado = "PENDIENTE";
    private String resultado = "";
    private String hilo = "—";

    public Solicitud(int id, String tipo, Cuenta origen, Cuenta destino, BigDecimal monto) {
        this.id = id;
        this.tipo = tipo;
        this.origen = origen;
        this.destino = destino;
        this.monto = monto;
    }

    public int getId() {
        return id;
    }

    public String getTipo() {
        return tipo;
    }

    public Cuenta getOrigen() {
        return origen;
    }

    public Cuenta getDestino() {
        return destino;
    }

    public BigDecimal getMonto() {
        return monto;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getResultado() {
        return resultado;
    }

    public void setResultado(String resultado) {
        this.resultado = resultado;
    }

    public String getHilo() {
        return hilo;
    }

    public void setHilo(String hilo) {
        this.hilo = hilo;
    }
}
