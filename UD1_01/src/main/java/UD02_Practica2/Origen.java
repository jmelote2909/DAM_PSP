package UD02_Practica2;

/**
 * Simula el servidor u origen del vídeo en Internet.
 * Proporciona los fragmentos de forma secuencial y numerada.
 *
 * Utiliza exclusivamente exclusión mutua mediante 'synchronized' para asegurar
 * que dos hilos descargadores no reciban el mismo fragmento.
 * NO utiliza wait() ni notifyAll() porque no requiere coordinación condicional.
 */
public class Origen {

    private int siguiente = 1;
    private final int totalFrames;

    /**
     * Constructor del origen del vídeo.
     * @param totalFrames Total de fragmentos que componen el vídeo
     */
    public Origen(int totalFrames) {
        this.totalFrames = totalFrames;
    }

    /**
     * Entrega el siguiente frame disponible de forma atómica y sincronizada.
     * @param nombreDescargador Nombre del hilo que solicita el frame
     * @return El siguiente objeto Frame, o null si ya se han entregado todos los frames
     */
    public synchronized Frame siguienteFrame(String nombreDescargador) {
        if (siguiente > totalFrames) {
            return null; // Vídeo completado, no quedan más fragmentos en el servidor
        }

        // Creamos el frame con el número actual y avanzamos el contador correlativo
        Frame frame = new Frame(siguiente, nombreDescargador);
        siguiente++;

        return frame;
    }

    /**
     * Devuelve el total de frames configurados en el vídeo.
     */
    public int getTotalFrames() {
        return totalFrames;
    }

}

