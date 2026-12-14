package ExamenT1T2_Jesus_Melendez_Oteros_.ej02;

public class AnalizadorADN implements Runnable {

    private final BandejaADN bandejaADN;
    private final int totalFragmentos;
    private final int tiempoReproduccionMs;
    private final String nombre;

    public AnalizadorADN(BandejaADN bandejaADN, int totalFrames, String nombre) {
        this(bandejaADN, totalFrames, 350, nombre); // 350 ms por defecto para equilibrar con las descargas
    }
    public AnalizadorADN(BandejaADN bandejaADN, int totalFrames, int tiempoReproduccionMs, String nombre) {
        this.bandejaADN = bandejaADN;
        this.totalFragmentos = totalFrames;
        this.tiempoReproduccionMs = tiempoReproduccionMs;
        this.nombre = nombre;
    }

    @Override
    public void run() {
        for (int i = 0; i < totalFragmentos; i++) {
            // 1. Retirar el siguiente frame del buffer (bloqueante si está vacío)
            String f = bandejaADN.retirar();

            if (f != null) {
                String numeracion = "";
                int a=0;
                int c=0;
                int g=0;
                int t=0;
                for (i = 0; i<f.length(); i++){
                    if (f.charAt(i) == 'A'){
                        a++;
                    }
                    if (f.charAt(i) == 'C'){
                        c++;
                    }
                    if (f.charAt(i) == 'G'){
                        g++;
                    }
                    if (f.charAt(i) == 'T'){
                        t++;
                    }
                }
                // 2. Mostrar la reproducción del frame
                System.out.println("[" + nombre + "] Fragmento recibido: " + f + " A: " + a + ", C: " + c + ", G: "+ g + ", T: " + t);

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
    }

}
