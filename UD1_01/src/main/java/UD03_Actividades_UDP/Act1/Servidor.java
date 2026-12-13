package UD03_Actividades_UDP.Act1;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Servidor {

    public static final int PUERTO = 5001;
    // Conjunto concurrente con la IP y puerto de cada jugador activo
    private static final Set<InetSocketAddress> clientes = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        try {
            // 1. Abrir el socket UDP en el puerto 5001
            DatagramSocket socket = new DatagramSocket(PUERTO);
            System.out.println("Servidor de videojuego UDP escuchando en el puerto " + PUERTO + "...");

            // 2. Bucle permanente de recepción de datagramas
            while (true) {
                byte[] buffer = new byte[1024];
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

                // Esperar a que un jugador envíe su posición
                socket.receive(paquete);

                // 3. Delegar el procesamiento y retransmisión en un hilo para no bloquear nuevas recepciones
                new Thread(() -> procesarYRetransmitir(socket, paquete)).start();
            }

        } catch (SocketException ex) {
            System.err.println(ex.getMessage());
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
        }
    }

    private static void procesarYRetransmitir(DatagramSocket socket, DatagramPacket paquete) {
        // 1. Decodificar el mensaje y registrar al jugador emisor en la lista de activos
        String mensaje = new String(paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8);
        InetSocketAddress emisor = new InetSocketAddress(paquete.getAddress(), paquete.getPort());
        clientes.add(emisor);

        // 2. Validar el protocolo PLAYER#<ID>#<x>#<y>
        String[] partes = mensaje.split("#");
        if (partes.length == 4 && partes[0].equals("PLAYER")) {
            System.out.println("Posición recibida: " + mensaje + " desde " + emisor);

            // 3. Reenviar la posición al resto de jugadores conectados (todos excepto el emisor)
            byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
            for (InetSocketAddress cliente : clientes) {
                if (!cliente.equals(emisor)) {
                    try {
                        DatagramPacket reenvio = new DatagramPacket(
                                datos,
                                datos.length,
                                cliente.getAddress(),
                                cliente.getPort()
                        );
                        socket.send(reenvio);
                    } catch (IOException ex) {
                        System.err.println("Error reenviando a " + cliente + ": " + ex.getMessage());
                    }
                }
            }
        } else {
            System.out.println("Mensaje no válido: " + mensaje);
        }
    }
}
