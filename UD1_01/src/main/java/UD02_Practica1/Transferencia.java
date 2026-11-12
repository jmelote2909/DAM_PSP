package UD02_Practica1;

public class Transferencia implements Runnable {
    private final Fondo origen;
    private final Fondo destino;
    private final int cantidad;

    public Transferencia(Fondo origen, Fondo destino, int cantidad) {

        this.origen = origen;
        this.destino = destino;
        this.cantidad = cantidad;

    }

    @Override
    public void run() {

        // Fase 2 y 4: Sin sincronizacion
        /*
         * if (origen.getSaldo() >= cantidad) {
         * origen.retirar(cantidad);
         * destino.ingresar(cantidad);
         * }
         */

        // Fase 6: Bloquear ambos fondos en orden de la transferencia
        /*
         * synchronized (origen) {
         * synchronized (destino) {
         * if (origen.getSaldo() >= cantidad) {
         * origen.retirar(cantidad);
         * destino.ingresar(cantidad);
         * }
         * }
         * }
         */

        // Fase 7: Provocar deadlock con pausa tras el primer bloqueo
        /*
         * synchronized (origen) {
         * try {
         * Thread.sleep(50);
         * } catch (InterruptedException e) {
         * System.out.println("Hilo interrumpido");
         * }
         * synchronized (destino) {
         * if (origen.getSaldo() >= cantidad) {
         * origen.retirar(cantidad);
         * destino.ingresar(cantidad);
         * }
         * }
         * }
         */

        // Fase 8: Evitar deadlock adquiriendo los bloqueos en orden alfabetico
        if (origen == destino) {
            return;
        }

        Fondo primero;
        Fondo segundo;

        if (origen.getNombre().compareTo(destino.getNombre()) < 0) {
            primero = origen;
            segundo = destino;
        } else {
            primero = destino;
            segundo = origen;
        }

        synchronized (primero) {
            synchronized (segundo) {
                if (origen.getSaldo() >= cantidad) {
                    origen.retirar(cantidad);
                    destino.ingresar(cantidad);
                }
            }
        }

    }

}