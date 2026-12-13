package UD03_Actividades_UDP.Act5;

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

            // 2. Menú interactivo para votar o consultar resultados
            while (true) {
                System.out.println("\n--- VOTACIÓN EUROVISIÓN UDP ---");
                System.out.println("1. Votar por un país");
                System.out.println("2. Consultar resultados");
                System.out.println("3. Salir");
                System.out.print("Elige una opción: ");
                String opcion = sc.nextLine().trim();

                String mensaje;
                if (opcion.equals("1")) {
                    System.out.print("Introduce el nombre del país: ");
                    String pais = sc.nextLine().trim();
                    mensaje = "VOTE#" + pais;
                } else if (opcion.equals("2")) {
                    mensaje = "RESULTS";
                } else if (opcion.equals("3")) {
                    break;
                } else {
                    System.out.println("Opción no válida.");
                    continue;
                }

                // 3. Enviar la petición al servidor
                byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
                DatagramPacket paquete = new DatagramPacket(datos, datos.length, ip, Servidor.PUERTO);
                socket.send(paquete);

                // 4. Esperar y mostrar la respuesta del servidor
                byte[] buffer = new byte[1024];
                DatagramPacket paqueteRespuesta = new DatagramPacket(buffer, buffer.length);
                socket.receive(paqueteRespuesta);

                String respuesta = new String(
                        paqueteRespuesta.getData(),
                        0,
                        paqueteRespuesta.getLength(),
                        StandardCharsets.UTF_8
                );
                System.out.println("Respuesta del servidor: " + respuesta);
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
