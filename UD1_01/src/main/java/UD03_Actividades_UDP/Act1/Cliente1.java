package UD03_Actividades_UDP.Act1;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicInteger;

public class Cliente1 {

    public static void main(String[] args) {
        // Iniciar este cliente con el identificador jugador1
        iniciarJugador("jugador1");
    }

    public static void iniciarJugador(String id) {
        // Posición compartida de forma segura entre el hilo de teclado y el hilo emisor
        AtomicInteger x = new AtomicInteger(0);
        AtomicInteger y = new AtomicInteger(0);

        try {
            // 1. Crear el socket UDP y resolver la dirección del servidor
            DatagramSocket socket = new DatagramSocket();
            InetAddress ip = InetAddress.getByName("localhost");

            // 2. Hilo receptor: escucha las posiciones de los demás jugadores retransmitidas por el servidor
            Thread hiloReceptor = new Thread(() -> {
                try {
                    while (!socket.isClosed()) {
                        byte[] buffer = new byte[1024];
                        DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                        socket.receive(paquete);

                        String mensajeRecibido = new String(
                                paquete.getData(),
                                0,
                                paquete.getLength(),
                                StandardCharsets.UTF_8
                        );
                        System.out.println("[OTRO JUGADOR] " + mensajeRecibido);
                    }
                } catch (Exception ex) {
                    if (!socket.isClosed()) {
                        System.err.println(ex.getMessage());
                    }
                }
            });
            hiloReceptor.setDaemon(true);
            hiloReceptor.start();

            // 3. Hilo emisor: envía periódicamente cada 100 ms la posición actual PLAYER#<ID>#<x>#<y>
            Thread hiloEmisor = new Thread(() -> {
                try {
                    while (!socket.isClosed()) {
                        String mensaje = "PLAYER#" + id + "#" + x.get() + "#" + y.get();
                        byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
                        DatagramPacket paquete = new DatagramPacket(datos, datos.length, ip, Servidor.PUERTO);
                        socket.send(paquete);

                        Thread.sleep(100);
                    }
                } catch (Exception ex) {
                    if (!socket.isClosed()) {
                        System.err.println(ex.getMessage());
                    }
                }
            });
            hiloEmisor.setDaemon(true);
            hiloEmisor.start();

            // 4. Hilo principal: lee las teclas de movimiento del usuario y actualiza (x, y)
            Scanner sc = new Scanner(System.in);
            System.out.println("Jugador '" + id + "' iniciado. Usa w/a/s/d (o 'salir' para terminar):");

            while (true) {
                String movimiento = sc.nextLine().trim().toLowerCase();

                if (movimiento.equals("salir")) {
                    break;
                } else if (movimiento.equals("w")) {
                    y.incrementAndGet();
                } else if (movimiento.equals("s")) {
                    y.decrementAndGet();
                } else if (movimiento.equals("a")) {
                    x.decrementAndGet();
                } else if (movimiento.equals("d")) {
                    x.incrementAndGet();
                } else {
                    System.out.println("Movimiento no válido. Usa w, a, s o d.");
                    continue;
                }

                System.out.println("Tu posición actual: (" + x.get() + ", " + y.get() + ")");
            }

            // 5. Cerrar recursos al finalizar
            socket.close();
            sc.close();

        } catch (Exception ex) {
            System.err.println(ex.getMessage());
        }
    }
}
