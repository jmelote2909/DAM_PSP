package ExamenT1T2_Jesus_Melendez_Oteros_.ej02;

import java.util.LinkedList;
import java.util.Queue;

public class BandejaADN {

    String[] fragmento;
    private final Queue<String> cola;

    public BandejaADN(String[] fragmento){
        this.fragmento = fragmento;
        this.cola = new LinkedList<>();
    }

    public synchronized void depositar(String f) {

        while (isFull()) {
            try {
                System.out.println(f + " espera: buffer lleno");
                wait(); // Libera el cerrojo del buffer y se bloquea
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }

        // Añadimos el frame a la cola FIFO
        cola.offer(f);

        // Notificamos a todos los hilos en espera (especialmente al reproductor si estaba en BUFFERING)
        notifyAll();
    }

    public synchronized String retirar() {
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
        String f = cola.poll();

        // Notificamos a todos los hilos (especialmente a los descargadores si estaban bloqueados por buffer lleno)
        notifyAll();

        return f;
    }

    public synchronized boolean isEmpty() {
        return cola.isEmpty();
    }

    public synchronized boolean isFull() {
        return cola.size() >= fragmento.length;
    }



}
