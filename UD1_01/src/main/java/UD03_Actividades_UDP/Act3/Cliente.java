package UD03_Actividades_UDP.Act3;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class Cliente {

    public static void main(String[] args) {
        try {
            // 1. Crear el socket UDP, resolver localhost y preparar lectura por consola
            DatagramSocket socket = new DatagramSocket();
            InetAddress ip = InetAddress.getByName("localhost");
            Scanner sc = new Scanner(System.in);

            // 2. Bucle para consultar dominios hasta que el usuario escriba 'salir'
            while (true) {
                System.out.println("Introduce el dominio a resolver (o 'salir'): ");
                String dominio = sc.nextLine().trim();

                if (dominio.equalsIgnoreCase("salir")) {
                    break;
                }

                // 3. Enviar consulta con formato RESOLVE#<dominio>
                String mensaje = "RESOLVE#" + dominio;
                byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
                DatagramPacket paquete = new DatagramPacket(datos, datos.length, ip, Servidor.PUERTO);
                socket.send(paquete);

                // 4. Esperar y mostrar la respuesta del servidor DNS
                byte[] buffer = new byte[1024];
                DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
                socket.receive(respuesta);

                String textoRespuesta = new String(
                        respuesta.getData(),
                        0,
                        respuesta.getLength(),
                        StandardCharsets.UTF_8
                );
                System.out.println("Respuesta del servidor: " + textoRespuesta);
            }

            // 5. Cerrar recursos
            socket.close();
            sc.close();

        } catch (SocketException ex) {
            System.err.println(ex.getMessage());
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
        }
    }
}
