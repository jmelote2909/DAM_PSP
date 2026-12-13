package UD03_Actividades_UDP.Act4;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

public class ClienteConsultas {

    public static void main(String[] args) {
        try {
            // 1. Crear el socket UDP, resolver localhost y preparar lectura por teclado
            DatagramSocket socket = new DatagramSocket();
            InetAddress ip = InetAddress.getByName("localhost");
            Scanner sc = new Scanner(System.in);

            System.out.println("Comandos disponibles: STATUS#<ID>, MAX#<ID>, MIN#<ID>, MED#<ID> (o 'salir')");

            // 2. Bucle interactivo para consultar los datos almacenados en el servidor
            while (true) {
                System.out.println("Introduce consulta: ");
                String consulta = sc.nextLine().trim();

                if (consulta.equalsIgnoreCase("salir")) {
                    break;
                }

                // 3. Enviar el comando de consulta al servidor
                byte[] datos = consulta.getBytes(StandardCharsets.UTF_8);
                DatagramPacket paquete = new DatagramPacket(datos, datos.length, ip, Servidor.PUERTO);
                socket.send(paquete);

                // 4. Esperar y mostrar la respuesta estadística
                byte[] buffer = new byte[1024];
                DatagramPacket paqueteRespuesta = new DatagramPacket(buffer, buffer.length);
                socket.receive(paqueteRespuesta);

                String respuesta = new String(
                        paqueteRespuesta.getData(),
                        0,
                        paqueteRespuesta.getLength(),
                        StandardCharsets.UTF_8
                );
                System.out.println("Respuesta: " + respuesta);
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
