package UDP;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;

public class ServidorUDP {

    public static void main(String[] args) {
        try {

            DatagramSocket socket = new DatagramSocket(5001);
            while (true){


                byte[] buffer = new byte[1024];
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

                System.out.println("Servidor esperando en el puerto 5001...");

                //ESPERAMOS QUE EL CLIENTE NOS ENVIE ALGO
                socket.receive(paquete);

                //LLEGA PAQUETE DEL CLIENTE
                String mensaje = new String(paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8);

                InetAddress ip = paquete.getAddress();

                int puerto = paquete.getPort();

                System.out.println("Mensaje recibido: " + mensaje +
                        "\nDireccion del cliente: " + ip + ":" + puerto);



                //FABRICAR LA RESPUESTA AL CLIENTE
                String respuesta = "ECO: " + mensaje;
                byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);

                DatagramPacket paqueteRespuesta = new DatagramPacket(datos, datos.length, ip, puerto);
                socket.send(paqueteRespuesta);
            }

        } catch (SocketException ex) {
            System.err.println(ex.getMessage());
        }catch (IOException ex){
            System.err.println(ex.getMessage());
        }
    }

}

