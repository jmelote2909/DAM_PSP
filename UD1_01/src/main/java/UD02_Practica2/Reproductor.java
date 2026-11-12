package UD02_Practica2;

/**
 * Hilo consumidor que retira los fragmentos del 'BufferVideo' y los reproduce.
 *
 * IMPORTANTE: No contiene synchronized, wait() ni notifyAll().
 * La sincronización y la espera por 'buffer vacío' pertenecen a BufferVideo.
 */
public class Reproductor implements Runnable {

    private final BufferVideo buffer;
    private final int totalFrames;
    private final int tiempoReproduccionMs;

    /**
     * Constructor del reproductor.
     * @param buffer Buffer de donde se consumen los frames
     * @param totalFrames Número total de frames que componen el vídeo completo
     */
    public Reproductor(BufferVideo buffer, int totalFrames) {
        this(buffer, totalFrames, 350); // 350 ms por defecto para equilibrar con las descargas
    }

    /**
     * Constructor con tiempo de reproducción configurable.
     * @param buffer Buffer compartido
     * @param totalFrames Total de fragmentos
     * @param tiempoReproduccionMs Tiempo en milisegundos que dura la reproducción de cada frame
     */
    public Reproductor(BufferVideo buffer, int totalFrames, int tiempoReproduccionMs) {
        this.buffer = buffer;
        this.totalFrames = totalFrames;
        this.tiempoReproduccionMs = tiempoReproduccionMs;
    }

    @Override
    public void run() {
        for (int i = 0; i < totalFrames; i++) {
            // 1. Retirar el siguiente frame del buffer (bloqueante si está vacío)
            Frame frame = buffer.retirar();

            if (frame != null) {
                // 2. Mostrar la reproducción del frame
                System.out.println("Reproduciendo Frame " + frame.getNumero() + " (obtenido por " + frame.getDescargador() + ")");

                // 3. Simular el tiempo de reproducción fuera de la sección crítica
                try {
                    Thread.sleep(tiempoReproduccionMs);
                } catch (InterruptedException e) {
                    System.err.println("Reproductor interrumpido: " + e.getMessage());
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }

        System.out.println(">>> Reproductor ha terminado de reproducir todos los fragmentos.");
    }

}

