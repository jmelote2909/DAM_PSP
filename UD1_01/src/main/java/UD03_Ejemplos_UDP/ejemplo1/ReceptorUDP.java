package UD03_Ejemplos_UDP.ejemplo1;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

public class ReceptorUDP {

    public static void main(String[] args) throws Exception {
        // 1. Abrir el socket UDP escuchando en el puerto 5000
        DatagramSocket socket = new DatagramSocket(5000);
        System.out.println("Receptor esperando en el puerto 5000...");

        // 2. Preparar el buffer y el datagrama para recibir los datos
        byte[] buffer = new byte[1024];
        DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

        // 3. Esperar de forma bloqueante la llegada de un datagrama
        socket.receive(paquete);

        // 4. Convertir solo los bytes recibidos (getLength) a texto UTF-8
        String mensaje = new String(
                paquete.getData(),
                0,
                paquete.getLength(),
                StandardCharsets.UTF_8
        );

        // 5. Mostrar el mensaje junto con la IP y el puerto del emisor
        System.out.println("Mensaje recibido: " + mensaje);
        System.out.println("IP del emisor: " + paquete.getAddress().getHostAddress());
        System.out.println("Puerto del emisor: " + paquete.getPort());

        // 6. Cerrar el socket al finalizar
        socket.close();
    }
}
