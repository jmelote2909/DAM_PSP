package UD02_Practica2;

public class Principal {

  public static void main(String[] args) {

    System.out.println("  INICIANDO SIMULACIÓN DE STREAMING DE VÍDEO");
    System.out.println("==================================================");

    // 1. Configuración de la simulación
    // Usamos 30 frames para una ejecución didáctica visible en consola en pocos
    // segundos.
    // Si se desean los 3000 frames teóricos del enunciado, basta con cambiar esta
    // constante a 3000.
    final int TOTAL_FRAMES = 30;
    final int CAPACIDAD_BUFFER = 5;

    // 2. Crear los recursos compartidos
    Origen origen = new Origen(TOTAL_FRAMES);
    BufferVideo buffer = new BufferVideo(CAPACIDAD_BUFFER);

    // 3. Crear los hilos productores (2 descargadores) y consumidor (1 reproductor)
    Thread descargador1 = new Thread(new Descargador("Descargador-1", origen, buffer), "Hilo-Descargador-1");
    Thread descargador2 = new Thread(new Descargador("Descargador-2", origen, buffer), "Hilo-Descargador-2");
    Thread reproductor = new Thread(new Reproductor(buffer, TOTAL_FRAMES), "Hilo-Reproductor");

    // 4. Iniciar todos los hilos
    descargador1.start();
    descargador2.start();
    reproductor.start();

    // 5. Esperar a que los tres hilos finalicen su ejecución con join()
    try {
      descargador1.join();
      descargador2.join();
      reproductor.join();
    } catch (InterruptedException e) {
      System.err.println("Hilo principal interrumpido: " + e.getMessage());
      Thread.currentThread().interrupt();
    }

    // 6. Mensaje final una vez concluida la reproducción completa
    System.out.println();
    System.out.println("       VÍDEO FINALIZADO     ");
    System.out.println("============================");

  }

}