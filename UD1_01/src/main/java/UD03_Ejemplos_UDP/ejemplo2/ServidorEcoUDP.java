package UD03_Ejemplos_UDP.ejemplo2;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

public class ServidorEcoUDP {

    public static void main(String[] args) throws Exception {
        // 1. Abrir el socket UDP en el puerto 5000
        DatagramSocket socket = new DatagramSocket(5000);
        System.out.println("Servidor ECO UDP escuchando en el puerto 5000...");

        // 2. Preparar el datagrama y esperar la petición del cliente
        byte[] buffer = new byte[1024];
        DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
        socket.receive(paquete);

        // 3. Decodificar el mensaje recibido
        String mensaje = new String(
                paquete.getData(),
                0,
                paquete.getLength(),
                StandardCharsets.UTF_8
        );
        System.out.println("Recibido: " + mensaje);

        // 4. Construir la respuesta ECO y enviarla a la IP y puerto del remitente
        String respuesta = "ECO: " + mensaje;
        byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);

        DatagramPacket paqueteRespuesta = new DatagramPacket(
                datos,
                datos.length,
                paquete.getAddress(),
                paquete.getPort()
        );

        // 5. Enviar la respuesta y cerrar el socket
        socket.send(paqueteRespuesta);
        socket.close();
    }
}
