package UD03_Actividades_Practicas_Con_UDP.Act2;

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

            DatagramSocket socket = new DatagramSocket();
            Scanner sc = new Scanner(System.in);

            System.out.println("Login: (Nombre, Apellido1, Apellido2)");
            String login = sc.nextLine();

            String mensaje = "LOGIN#" + login;
            byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
            InetAddress ip = InetAddress.getByAddress(new byte[]{(byte)192, (byte)168, 0, (byte)133});
            DatagramPacket paquete = new DatagramPacket(datos, datos.length, ip, 5001);

            socket.send(paquete);
            System.out.println("Login enviado");



            DatagramSocket socket2 = new DatagramSocket(5001);
            while (true){


                byte[] buffer = new byte[1024];
                DatagramPacket paquete2 = new DatagramPacket(buffer, buffer.length);

                System.out.println("Servidor esperando en el puerto 5001...");

                //ESPERAMOS QUE EL CLIENTE NOS ENVIE ALGO
                socket2.receive(paquete2);

                //LLEGA PAQUETE DEL CLIENTE
                String mensaje2 = new String(paquete2.getData(), 0, paquete2.getLength(), StandardCharsets.UTF_8);

                //InetAddress ip = paquete2.getAddress();

                //int puerto = paquete2.getPort();

                System.out.println("Frame recibido: " + mensaje);
            }

        } catch (SocketException ex) {
            System.err.println(ex.getMessage());
        }catch (IOException ex){
            System.err.println(ex.getMessage());
        }
    }

}
