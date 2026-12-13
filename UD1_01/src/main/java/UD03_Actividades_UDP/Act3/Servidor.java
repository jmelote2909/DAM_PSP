package UD03_Actividades_UDP.Act3;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Servidor {

    public static final int PUERTO = 5001;
    // Zona de nombres simplificada en memoria (dominio -> dirección IP)
    private static final Map<String, String> zonaNombres = new HashMap<>();

    static {
        zonaNombres.put("midominio.com", "192.168.1.10");
        zonaNombres.put("tudominio.com", "192.168.1.20");
        zonaNombres.put("dominiodenadie.com", "192.168.1.30");
        zonaNombres.put("localhost", "127.0.0.1");
    }

    public static void main(String[] args) {
        try {
            // 1. Abrir el socket UDP en el puerto 5001
            DatagramSocket socket = new DatagramSocket(PUERTO);
            System.out.println("Servidor DNS UDP escuchando en el puerto " + PUERTO + "...");

            // 2. Bucle permanente para recibir consultas DNS
            while (true) {
                byte[] buffer = new byte[1024];
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

                socket.receive(paquete);

                // 3. Delegar cada consulta en un hilo independiente para atender peticiones concurrentemente
                new Thread(() -> procesarConsulta(socket, paquete)).start();
            }

        } catch (SocketException ex) {
            System.err.println(ex.getMessage());
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
        }
    }

    private static void procesarConsulta(DatagramSocket socket, DatagramPacket paquete) {
        // 1. Leer la consulta enviada por el cliente
        String mensaje = new String(paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8).trim();
        System.out.println("Consulta recibida: " + mensaje);

        // 2. Buscar el dominio en el HashMap siguiendo el protocolo RESOLVE#<dominio>
        String respuesta = "NOT_FOUND";
        String[] partes = mensaje.split("#");

        if (partes.length == 2 && partes[0].equals("RESOLVE")) {
            String dominio = partes[1].trim();
            String ipResuelta = zonaNombres.get(dominio);
            if (ipResuelta != null) {
                respuesta = "IP#" + ipResuelta;
            }
        }

        // 3. Enviar la respuesta (IP#... o NOT_FOUND) a la IP y puerto del cliente
        try {
            byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);
            DatagramPacket paqueteRespuesta = new DatagramPacket(
                    datos,
                    datos.length,
                    paquete.getAddress(),
                    paquete.getPort()
            );
            socket.send(paqueteRespuesta);
        } catch (IOException ex) {
            System.err.println("Error enviando respuesta DNS: " + ex.getMessage());
        }
    }
}
