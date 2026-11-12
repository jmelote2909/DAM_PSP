package UD02_Practica2;

import java.util.LinkedList;
import java.util.Queue;

/**
 * Recurso compartido que actúa como buffer acotado (Bounded Buffer)
 * entre los descargadores (productores) y el reproductor (consumidor).
 *
 * Utiliza 'synchronized' para exclusión mutua, y wait()/notifyAll() para la
 * coordinación condicional sin espera activa (evitando bucles de sondeo o sleep).
 */
public class BufferVideo {

    private final int capacidad;
    private final Queue<Frame> cola;

    /**
     * Constructor del buffer con capacidad limitada.
     * @param capacidad Número máximo de frames que puede contener simultáneamente
     */
    public BufferVideo(int capacidad) {
        this.capacidad = capacidad;
        this.cola = new LinkedList<>();
    }

    /**
     * Deposita un frame en el buffer.
     * Si el buffer está lleno, el hilo descargador queda bloqueado en espera con wait().
     * @param frame Fragmento descargado a depositar
     */
    public synchronized void depositar(Frame frame) {
        // OBLIGATORIO: Comprobar la condición con 'while', no con 'if',
        // para prevenir despertares espurios (spurious wakeups) y reevaluar la condición al despertar.
        while (isFull()) {
            try {
                System.out.println(frame.getDescargador() + " espera: buffer lleno");
                wait(); // Libera el cerrojo del buffer y se bloquea
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        // Añadimos el frame a la cola FIFO
        cola.offer(frame);
        System.out.println("BUFFER -> " + estadoBuffer());

        // Notificamos a todos los hilos en espera (especialmente al reproductor si estaba en BUFFERING)
        notifyAll();
    }

    /**
     * Retira y devuelve el siguiente frame del buffer para ser reproducido.
     * Si el buffer está vacío, el reproductor muestra 'BUFFERING...' y espera con wait().
     * @return El siguiente Frame a reproducir
     */
    public synchronized Frame retirar() {
        // Comprobar con 'while' si el buffer no tiene datos disponibles
        while (isEmpty()) {
            try {
                System.out.println("\n*** BUFFERING: esperando datos... ***\n");
                wait(); // Libera el cerrojo del buffer y espera a que los descargadores depositen datos
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        }

        // Retiramos el frame más antiguo de la cola (FIFO)
        Frame frame = cola.poll();
        System.out.println("BUFFER -> " + estadoBuffer());

        // Notificamos a todos los hilos (especialmente a los descargadores si estaban bloqueados por buffer lleno)
        notifyAll();

        return frame;
    }

    /**
     * Comprueba si el buffer ha alcanzado su capacidad máxima.
     * @return true si el buffer está lleno, false en caso contrario
     */
    public synchronized boolean isFull() {
        return cola.size() >= capacidad;
    }

    /**
     * Comprueba si el buffer no contiene ningún elemento.
     * @return true si el buffer está vacío, false en caso contrario
     */
    public synchronized boolean isEmpty() {
        return cola.isEmpty();
    }

    /**
     * Genera una cadena formateada que representa el contenido actual del buffer.
     * Ejemplo: [2, 3] (2/5)
     */
    private String estadoBuffer() {
        StringBuilder sb = new StringBuilder("[");
        int count = 0;
        for (Frame f : cola) {
            if (count > 0) {
                sb.append(", ");
            }
            sb.append(f.getNumero());
            count++;
        }
        sb.append("] (").append(cola.size()).append("/").append(capacidad).append(")");
        return sb.toString();
    }

}

