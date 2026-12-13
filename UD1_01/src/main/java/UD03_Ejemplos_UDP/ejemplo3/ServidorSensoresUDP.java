package UD03_Ejemplos_UDP.ejemplo3;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.nio.charset.StandardCharsets;

public class ServidorSensoresUDP {

    public static void main(String[] args) throws Exception {
        // 1. Abrir el socket UDP en el puerto 5000 para escuchar a todos los sensores
        DatagramSocket socket = new DatagramSocket(5000);
        System.out.println("Servidor de sensores escuchando en el puerto 5000...");

        // 2. Bucle permanente para procesar medidas de distintos sensores
        while (true) {
            byte[] buffer = new byte[1024];
            DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);
            socket.receive(paquete);

            // 3. Decodificar el mensaje y separar los campos del protocolo TEMP#ID#VALOR
            String mensaje = new String(
                    paquete.getData(),
                    0,
                    paquete.getLength(),
                    StandardCharsets.UTF_8
            );
            String[] partes = mensaje.split("#");

            // 4. Validar el protocolo, mostrar la temperatura y responder OK al sensor
            if (partes.length == 3 && partes[0].equals("TEMP")) {
                String id = partes[1];
                double temperatura = Double.parseDouble(partes[2]);

                System.out.printf("%s -> %.1f ºC%n", id, temperatura);

                byte[] datos = "OK".getBytes(StandardCharsets.UTF_8);
                DatagramPacket respuesta = new DatagramPacket(
                        datos,
                        datos.length,
                        paquete.getAddress(),
                        paquete.getPort()
                );

                socket.send(respuesta);
            } else {
                System.out.println("Mensaje no válido: " + mensaje);
            }
        }
    }
}
