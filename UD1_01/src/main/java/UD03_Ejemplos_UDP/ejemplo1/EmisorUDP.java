package UD03_Ejemplos_UDP.ejemplo1;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class EmisorUDP {

    public static void main(String[] args) throws Exception {
        // 1. Crear el socket UDP sin puerto fijo (el sistema asigna uno libre)
        DatagramSocket socket = new DatagramSocket();

        // 2. Codificar el mensaje a bytes en UTF-8
        String mensaje = "Hola desde el cliente UDP";
        byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);

        // 3. Resolver la dirección del receptor y construir el datagrama destino
        InetAddress servidor = InetAddress.getByName("localhost");
        DatagramPacket paquete = new DatagramPacket(
                datos,
                datos.length,
                servidor,
                5000
        );

        // 4. Enviar el datagrama y cerrar el socket
        socket.send(paquete);
        System.out.println("Mensaje enviado.");

        socket.close();
    }
}
