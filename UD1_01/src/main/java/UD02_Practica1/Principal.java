package UD02_Practica1;

import java.util.Random;

public class Principal {

    public static void main(String[] args) {

        Fondo[] fondos = new Fondo[3];
        fondos[0] = new Fondo("Tecnología", 1000000);
        fondos[1] = new Fondo("Energía", 1000000);
        fondos[2] = new Fondo("Salud", 1000000);

        // Fase 2: Una transferencia de prueba
        /*
         * Thread h1 = new Thread(new Transferencia(fondos[0], fondos[1], 350));
         * h1.start();
         * try {
         * h1.join();
         * } catch (InterruptedException e) {
         * System.out.println("Hilo interrumpido");
         * }
         */

        // Fase 3: Varias transferencias simultaneas (T1 a T6)
        /*
         * Thread t1 = new Thread(new Transferencia(fondos[0], fondos[1], 350));
         * Thread t2 = new Thread(new Transferencia(fondos[2], fondos[0], 500));
         * Thread t3 = new Thread(new Transferencia(fondos[1], fondos[2], 275));
         * Thread t4 = new Thread(new Transferencia(fondos[0], fondos[2], 420));
         * Thread t5 = new Thread(new Transferencia(fondos[2], fondos[1], 190));
         * Thread t6 = new Thread(new Transferencia(fondos[1], fondos[0], 310));
         * 
         * t1.start();
         * t2.start();
         * t3.start();
         * t4.start();
         * t5.start();
         * t6.start();
         * 
         * try {
         * t1.join();
         * t2.join();
         * t3.join();
         * t4.join();
         * t5.join();
         * t6.join();
         * } catch (InterruptedException e) {
         * System.out.println("Hilo interrumpido");
         * }
         */

        // Fase 4: Prueba de carga
        /*
         * Thread[] hilosCarga = new Thread[200];
         * Random rndCarga = new Random();
         * for (int i = 0; i < hilosCarga.length; i++) {
         * int idxOrigen = rndCarga.nextInt(3);
         * int idxDestino = rndCarga.nextInt(3);
         * int cantidad = 100 + rndCarga.nextInt(901);
         * hilosCarga[i] = new Thread(new Transferencia(fondos[idxOrigen],
         * fondos[idxDestino], cantidad));
         * hilosCarga[i].start();
         * }
         * for (int i = 0; i < hilosCarga.length; i++) {
         * try {
         * hilosCarga[i].join();
         * } catch (InterruptedException e) {
         * System.out.println("Hilo interrumpido");
         * }
         * }
         */

        // Fase 7: Provocar un deadlock con transferencias opuestas
        /*
         * Thread dl1 = new Thread(new Transferencia(fondos[0], fondos[1], 500));
         * Thread dl2 = new Thread(new Transferencia(fondos[1], fondos[0], 500));
         * dl1.start();
         * dl2.start();
         * try {
         * dl1.join();
         * dl2.join();
         * } catch (InterruptedException e) {
         * System.out.println("Hilo interrumpido");
         * }
         */

        // Fase 9: Prueba final
        Thread[] hilos = new Thread[200];
        Random rnd = new Random();

        for (int i = 0; i < hilos.length; i++) {
            int idxOrigen = rnd.nextInt(3);
            int idxDestino = rnd.nextInt(3);
            while (idxOrigen == idxDestino) {
                idxDestino = rnd.nextInt(3);
            }
            int cantidad = 100 + rnd.nextInt(901);
            hilos[i] = new Thread(new Transferencia(fondos[idxOrigen], fondos[idxDestino], cantidad));
        }

        for (int i = 0; i < hilos.length; i++) {
            hilos[i].start();
        }

        for (int i = 0; i < hilos.length; i++) {
            try {
                hilos[i].join();
            } catch (InterruptedException e) {
                System.out.println("Hilo interrumpido");
            }
        }

        int total = fondos[0].getSaldo() + fondos[1].getSaldo() + fondos[2].getSaldo();

        System.out.println("--------- RESULTADO FINAL ---------");
        for (int i = 0; i < fondos.length; i++) {
            System.out.println(String.format(java.util.Locale.GERMAN, "%-10s: %,d €", fondos[i].getNombre(),
                    fondos[i].getSaldo()));
        }
        System.out.println("-----------------------------------");
        System.out.println(String.format(java.util.Locale.GERMAN, "TOTAL     : %,d €", total));

    }

}
