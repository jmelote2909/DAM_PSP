package ExamenT1T2_Jesus_Melendez_Oteros_.ej02;

public class Main {



    public static void main(String[] args) {
        String[] fragmentos = new String[]{"ACTACGAC","CATTACTG","ATGATGCT","CATGACAT"};
        System.out.println("  INICIANDO SIMULACIÓN DE Analisis de ADN");
        System.out.println("==================================================");

        

        final int TOTAL_FRAMES = 30;
        final int CAPACIDAD_BUFFER = 5;

        Origen origen = new Origen(TOTAL_FRAMES);
        BandejaADN buffer = new BandejaADN(fragmentos);

        Thread generador = new Thread(new GeneradorADN("Descargador-1", buffer, origen), "Hilo-Descargador-1");
        Thread analizador = new Thread(new AnalizadorADN(buffer, TOTAL_FRAMES, "Analizador"), "Hilo-Reproductor");

        generador.start();
        analizador.start();

        try {
            generador.join();
            analizador.join();
        } catch (InterruptedException e) {
            System.err.println("Hilo principal interrumpido: " + e.getMessage());
            Thread.currentThread().interrupt();
        }

    }
}
