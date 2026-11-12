package UDP;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;

public class ClienteUDP {

    public static void main(String[] args) {

        try {

            DatagramSocket socket = new DatagramSocket();
            String mensaje = "Un mensaje secreto";
            byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);
            InetAddress ip = InetAddress.getByName("localhost");
            DatagramPacket paquete = new DatagramPacket(datos, datos.length, ip, 5001);

            socket.send(paquete);
            System.out.println("Mensaje enviado");

            System.out.println("Mensaje enviado: " + mensaje);

            byte[] buffer = new byte[1024];
            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);

            socket.receive(respuesta);
            String texto = new String(respuesta.getData(), 0, respuesta.getLength(), StandardCharsets.UTF_8);

            System.out.println("Respuesta del servidor: " + texto);

            socket.close();

        }catch (Exception ex){
            System.err.println(ex.getMessage());
        }

    }

}