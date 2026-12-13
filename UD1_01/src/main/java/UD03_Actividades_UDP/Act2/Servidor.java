package UD03_Actividades_UDP.Act2;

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
    // Conjunto concurrente de clientes registrados que recibirán el streaming
    private static final Set<InetSocketAddress> clientes = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        try {
            // 1. Abrir el socket UDP en el puerto 5001
            DatagramSocket socket = new DatagramSocket(PUERTO);
            System.out.println("Servidor de streaming UDP escuchando en el puerto " + PUERTO + "...");

            // 2. Hilo de emisión continua: envía un nuevo frame cada 50 ms a todos los clientes
            Thread hiloStreaming = new Thread(() -> {
                int numeroFrame = 1;
                try {
                    while (true) {
                        if (!clientes.isEmpty()) {
                            String mensaje = "FRAME#" + numeroFrame;
                            byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);

                            // Enviar el frame actual a cada cliente registrado
                            for (InetSocketAddress cliente : clientes) {
                                try {
                                    DatagramPacket paquete = new DatagramPacket(
                                            datos,
                                            datos.length,
                                            cliente.getAddress(),
                                            cliente.getPort()
                                    );
                                    socket.send(paquete);
                                } catch (IOException ex) {
                                    System.err.println("Error enviando frame a " + cliente + ": " + ex.getMessage());
                                }
                            }
                            numeroFrame++;
                        }
                        // Pausa de 50 ms para simular tráfico continuo en tiempo real
                        Thread.sleep(50);
                    }
                } catch (InterruptedException ex) {
                    System.err.println(ex.getMessage());
                }
            });
            hiloStreaming.setDaemon(true);
            hiloStreaming.start();

            // 3. Hilo principal: escucha peticiones JOIN para registrar nuevos clientes
            while (true) {
                byte[] buffer = new byte[1024];
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
                socket.receive(paquete);

                String mensaje = new String(paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8).trim();
                if (mensaje.equals("JOIN")) {
                    InetSocketAddress cliente = new InetSocketAddress(paquete.getAddress(), paquete.getPort());
                    if (clientes.add(cliente)) {
                        System.out.println("Nuevo cliente registrado: " + cliente);
                    }
                } else {
                    System.out.println("Mensaje no válido recibido: " + mensaje);
                }
            }

        } catch (SocketException ex) {
            System.err.println(ex.getMessage());
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
        }
    }
}
