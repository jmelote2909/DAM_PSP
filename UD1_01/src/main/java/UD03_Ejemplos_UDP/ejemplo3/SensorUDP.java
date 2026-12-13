package UD03_Ejemplos_UDP.ejemplo3;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Random;

public class SensorUDP {

    public static void main(String[] args) throws Exception {
        // 1. Comprobar que se ha pasado el identificador del sensor por argumento
        if (args.length != 1) {
            System.out.println("Uso: java SensorUDP <ID_SENSOR>");
            return;
        }

        String id = args[0];
        Random random = new Random();

        // 2. Crear el socket UDP y resolver la dirección del servidor
        DatagramSocket socket = new DatagramSocket();
        InetAddress servidor = InetAddress.getByName("localhost");

        // 3. Enviar 10 medidas periódicas de temperatura cada 2 segundos
        for (int i = 0; i < 10; i++) {
            // Generar temperatura aleatoria entre 15.0 y 30.0 ºC
            double temperatura = 15 + random.nextDouble() * 15;

            // Formatear con Locale.US para usar punto decimal en el protocolo TEMP#ID#VALOR
            String mensaje = String.format(
                    Locale.US,
                    "TEMP#%s#%.1f",
                    id,
                    temperatura
            );
            byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);

            // Enviar el datagrama al servidor
            DatagramPacket paquete = new DatagramPacket(
                    datos,
                    datos.length,
                    servidor,
                    5000
            );
            socket.send(paquete);
            System.out.println("Enviado: " + mensaje);

            // Esperar la confirmación OK del servidor en el mismo socket
            byte[] buffer = new byte[100];
            DatagramPacket respuesta = new DatagramPacket(buffer, buffer.length);
            socket.receive(respuesta);

            String texto = new String(
                    respuesta.getData(),
                    0,
                    respuesta.getLength(),
                    StandardCharsets.UTF_8
            );
            System.out.println("Servidor: " + texto);

            // Pausa de 2 segundos entre medidas
            Thread.sleep(2000);
        }

        // 4. Cerrar el socket al terminar las 10 medidas
        socket.close();
    }
}
