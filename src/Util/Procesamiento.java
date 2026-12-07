package util;

public class Procesamiento {

    private static volatile boolean activo = false;

    public static boolean isActivo() {
        return activo;
    }

    public static void setActivo(boolean valor) {
        activo = valor;
    }

    public static void verificarLibre() throws Exception {
        if (activo) {
            throw new Exception("Hay un procesamiento de solicitudes en curso. Espere a que finalice.");
        }
    }
}
