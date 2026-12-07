package modelo;

public class ResultadosOperacion {

    private final boolean aplicada;
    private final String mensaje;

    public ResultadosOperacion(boolean aplicada, String mensaje) {
        this.aplicada = aplicada;
        this.mensaje = mensaje;
    }

    public boolean isAplicada() {
        return aplicada;
    }

    public String getMensaje() {
        return mensaje;
    }
}
