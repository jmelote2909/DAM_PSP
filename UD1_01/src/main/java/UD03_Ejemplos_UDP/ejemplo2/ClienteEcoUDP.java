package UD03_Ejemplos_UDP.ejemplo2;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class ClienteEcoUDP {

    public static void main(String[] args) throws Exception {
        // 1. Crear el socket UDP y resolver la dirección del servidor
        DatagramSocket socket = new DatagramSocket();
        InetAddress servidor = InetAddress.getByName("localhost");

        // 2. Preparar y enviar el mensaje de petición al puerto 5000
        String mensaje = "Hola servidor";
        byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);

        DatagramPacket paquete = new DatagramPacket(
                datos,
                datos.length,
                servidor,
                5000
        );

        socket.send(paquete);
        System.out.println("Enviado: " + mensaje);

        // 3. Esperar la respuesta ECO en el mismo socket
        byte[] buffer = new byte[1024];
        DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
        socket.receive(respuesta);

        // 4. Mostrar la respuesta recibida y cerrar el socket
        String texto = new String(
                respuesta.getData(),
                0,
                respuesta.getLength(),
                StandardCharsets.UTF_8
        );
        System.out.println("Respuesta: " + texto);

        socket.close();
    }
}
