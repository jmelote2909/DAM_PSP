package UD02_Practica2;

import java.util.Random;

/**
 * Hilo productor que simula la descarga de fragmentos de vídeo desde la red.
 * Obtiene los frames de 'Origen' y los deposita en el 'BufferVideo'.
 *
 * IMPORTANTE: Esta clase NO contiene synchronized, wait() ni notifyAll().
 * Toda la sincronización queda encapsulada en los recursos compartidos (Origen y BufferVideo).
 */
public class Descargador implements Runnable {

    private final String nombre;
    private final Origen origen;
    private final BufferVideo buffer;
    private final Random random;

    /**
     * Constructor del descargador.
     * @param nombre Nombre identificativo del descargador (ej. Descargador-1)
     * @param origen Servidor compartido de donde se obtienen los frames
     * @param buffer Recurso compartido donde se depositan los frames
     */
    public Descargador(String nombre, Origen origen, BufferVideo buffer) {
        this.nombre = nombre;
        this.origen = origen;
        this.buffer = buffer;
        this.random = new Random();
    }

    @Override
    public void run() {
        while (true) {
            try {
                // 1. Simular tiempo variable de red fuera de la sección crítica (150 - 450 ms)
                int tiempoDescarga = 150 + random.nextInt(301);
                Thread.sleep(tiempoDescarga);

                // 2. Solicitar de forma atómica a Origen el siguiente fragmento
                Frame frame = origen.siguienteFrame(nombre);

                // 3. Si no quedan más fragmentos en el origen, finalizamos el hilo
                if (frame == null) {
                    System.out.println(">>> " + nombre + " ha finalizado sus descargas.");
                    break;
                }

                // 4. Informar de la obtención del fragmento
                System.out.println(nombre + " obtiene Frame " + frame.getNumero());

                // 5. Depositar el frame en el buffer (si está lleno, quedará en wait dentro de depositar)
                buffer.depositar(frame);

            } catch (InterruptedException e) {
                System.err.println(nombre + " fue interrumpido: " + e.getMessage());
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

}

