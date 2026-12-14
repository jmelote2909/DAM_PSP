package ExamenT1T2_Jesus_Melendez_Oteros_.ej02;

import java.util.Random;

public class GeneradorADN implements Runnable{

    private final String[] cadenas = new String[]{"ATCGTTGA", "CGGATATA", "ACTGAAGC", "CAGTCAGT"};
    private String nombre;
    private final Random random;
    private final Origen origen;
    private final BandejaADN buffer;

    public GeneradorADN(String nombre, BandejaADN buffer, Origen origen) {
        this.nombre = nombre;
        this.origen = origen;
        this.buffer = buffer;
        this.random = new Random();
    }

    @Override
    public void run() {
        while (true) {
            try {
                String cadenita = cadenas[random.nextInt(4)];
                // 1. Simular tiempo variable de red fuera de la sección crítica (150 - 450 ms)
                int tiempoDescarga = 150 + random.nextInt(301);
                Thread.sleep(tiempoDescarga);

                // 2. Solicitar de forma atómica a Origen el siguiente fragmento
                String f = origen.siguienteFrame(cadenita);

                // 3. Si no quedan más fragmentos en el origen, finalizamos el hilo
                if (f == null) {
                    System.out.println(">>> " + nombre + " ha finalizado sus descargas.");
                    break;
                }

                // 4. Informar de la obtención del fragmento
                System.out.println("[" + nombre + "] fraqgmento generado: " + cadenita);

                // 5. Depositar el frame en el buffer (si está lleno, quedará en wait dentro de depositar)
                buffer.depositar(f);

            } catch (InterruptedException e) {
                System.err.println(nombre + " fue interrumpido: " + e.getMessage());
                Thread.currentThread().interrupt();
                break;
            }
        }
    }

}
