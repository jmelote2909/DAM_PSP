package UD03_Actividades_Practicas_Con_UDP.Act1;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Random;
import java.util.Scanner;

public class Cliente1 {

    public static void main(String[] args) {

        String id = "Jugador1";
        int x = 0;
        int y = 0;

        try {

            DatagramSocket socket = new DatagramSocket();
            Scanner sc = new Scanner(System.in);

            while (true) {

                System.out.println("Introduce TU MOVIMIENTO (w, a, s, d): ");
                String movimiento = sc.nextLine();

                if (movimiento.trim().toLowerCase().equals("w")) {
                    y++;
                } else if (movimiento.trim().toLowerCase().equals("a")) {
                    x--;
                } else if (movimiento.trim().toLowerCase().equals("s")) {
                    y--;
                } else if (movimiento.trim().toLowerCase().equals("d")) {
                    x++;
                }

                String mensaje = "PLAYER#" + id + "POS#" + x + "#" + y;
                byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
                InetAddress ip = InetAddress.getByName("localhost");
                DatagramPacket paquete = new DatagramPacket(datos, datos.length, ip, 5001);

                socket.send(paquete);
                System.out.println("Mensaje enviado");

                System.out.println("Mensaje enviado: " + mensaje);

                Thread.sleep(1000);

            }




        }catch (Exception ex){
            System.err.println(ex.getMessage());
        }

    }

}
