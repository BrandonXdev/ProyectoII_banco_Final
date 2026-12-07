package hilos;

import controladores.OperacionControlador;
import java.util.List;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.swing.SwingUtilities;
import modelo.ResultadosOperacion;
import modelo.Solicitud;
import util.Procesamiento;

public class ProcesadorSolicitudes {

    private final OperacionControlador controlador = new OperacionControlador();
    private ConcurrentLinkedQueue<Solicitud> cola;
    private CountDownLatch inicio;
    private Runnable alActualizar;
    private Runnable alTerminar;
    private int hilosTerminados;

    public void iniciar(List<Solicitud> pendientes, Runnable alActualizar,
            Runnable alTerminar) throws Exception {
        Procesamiento.verificarLibre();
        Procesamiento.setActivo(true);

        this.cola = new ConcurrentLinkedQueue<>(pendientes);
        this.inicio = esPruebaDeDosRetiros(pendientes) ? new CountDownLatch(2) : null;
        this.alActualizar = alActualizar;
        this.alTerminar = alTerminar;
        this.hilosTerminados = 0;

        new Thread(() -> trabajar(), "Hilo 1").start();
        new Thread(() -> trabajar(), "Hilo 2").start();
    }

    private void trabajar() {
        String nombreHilo = Thread.currentThread().getName();
        boolean primera = true;

        Solicitud s = cola.poll();
        while (s != null) {
            actualizar(s, "PROCESANDO", "", nombreHilo);

            String estadoFinal;
            String resultado;
            try {
                if (primera && inicio != null) {
                    coordinarInicio();
                }
                primera = false;
                ResultadosOperacion r = controlador.ejecutar(s.getTipo(), s.getOrigen(),
                        s.getDestino(), s.getMonto(), false);
                estadoFinal = r.isAplicada() ? "APLICADA" : "RECHAZADA";
                resultado = r.getMensaje();
            } catch (Exception ex) {
                primera = false;
                estadoFinal = "ERROR";
                resultado = ex.getMessage() == null ? ex.toString() : ex.getMessage();
            }
            actualizar(s, estadoFinal, resultado, nombreHilo);

            s = cola.poll();
        }

        SwingUtilities.invokeLater(() -> {
            hilosTerminados++;
            if (hilosTerminados == 2) {
                Procesamiento.setActivo(false);
                alTerminar.run();
            }
        });
    }

    private void coordinarInicio() {
        inicio.countDown();
        try {
            if (!inicio.await(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException("No fue posible coordinar los hilos");
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("El hilo fue interrumpido");
        }
    }

    private void actualizar(Solicitud s, String estado, String resultado, String hilo) {
        SwingUtilities.invokeLater(() -> {
            s.setEstado(estado);
            s.setResultado(resultado);
            s.setHilo(hilo);
            alActualizar.run();
        });
    }

    private boolean esPruebaDeDosRetiros(List<Solicitud> pendientes) {
        if (pendientes.size() != 2) {
            return false;
        }
        for (Solicitud s : pendientes) {
            if (!"RETIRO".equals(s.getTipo())) {
                return false;
            }
        }
        return true;
    }
}
