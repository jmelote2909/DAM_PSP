package UD03_Actividades_UDP.Act4;

import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Random;

public class Cliente {

    public static void main(String[] args) {
        // 1. Usar el ID pasado por argumento o SENSOR1 por defecto
        String id = args.length >= 1 ? args[0] : "SENSOR1";

        try {
            Random r = new Random();
            // 2. Crear el socket UDP y resolver la dirección del servidor
            DatagramSocket socket = new DatagramSocket();
            InetAddress ip = InetAddress.getByName("localhost");

            // 3. Enviar 20 medidas periódicas cada 2 segundos
            for (int i = 0; i < 20; i++) {
                double temperatura = 15 + r.nextDouble() * 15;
                String mensaje = String.format(Locale.US, "TEMP#%s#%.1f", id, temperatura);
                byte[] datos = mensaje.getBytes(StandardCharsets.UTF_8);

                DatagramPacket paquete = new DatagramPacket(datos, datos.length, ip, Servidor.PUERTO);
                socket.send(paquete);
                System.out.println("Enviado: " + mensaje);

                // 4. Recibir la confirmación OK del servidor en el mismo socket
                byte[] buffer = new byte[1024];
                DatagramPacket paqueteRespuesta = new DatagramPacket(buffer, buffer.length);
                socket.receive(paqueteRespuesta);

                String respuesta = new String(
                        paqueteRespuesta.getData(),
                        0,
                        paqueteRespuesta.getLength(),
                        StandardCharsets.UTF_8
                );
                System.out.println("Servidor: " + respuesta);

                // Pausa de 2 segundos entre envíos
                Thread.sleep(2000);
            }

            // 5. Cerrar el socket al finalizar
            socket.close();

        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
