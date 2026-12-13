package UD03_Actividades_UDP.Act2;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public class Cliente {

    public static void main(String[] args) {
        try {
            // 1. Crear el socket UDP y resolver la dirección del servidor
            DatagramSocket socket = new DatagramSocket();
            InetAddress ip = InetAddress.getByName("localhost");

            // 2. Registrarse en el servidor enviando el comando JOIN
            String mensaje = "JOIN";
            byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
            DatagramPacket paquete = new DatagramPacket(datos, datos.length, ip, Servidor.PUERTO);

            socket.send(paquete);
            System.out.println("JOIN enviado al servidor. Esperando frames...");

            // 3. Bucle continuo de recepción de frames en el mismo socket
            while (true) {
                byte[] buffer = new byte[1024];
                DatagramPacket paqueteFrame = new DatagramPacket(buffer, buffer.length);

                socket.receive(paqueteFrame);

                // Mostrar cada fragmento recibido por consola
                String frame = new String(
                        paqueteFrame.getData(),
                        0,
                        paqueteFrame.getLength(),
                        StandardCharsets.UTF_8
                );
                System.out.println("Frame recibido: " + frame);
            }

        } catch (SocketException ex) {
            System.err.println(ex.getMessage());
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
        }
    }
}
