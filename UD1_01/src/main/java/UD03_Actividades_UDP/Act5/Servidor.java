package UD03_Actividades_UDP.Act5;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class Servidor {

    public static final int PUERTO = 5001;
    // Mapa concurrente para acumular los votos por país
    private static final Map<String, Integer> votos = new ConcurrentHashMap<>();
    // Registro de IPs que ya han votado (ampliación opcional anti-duplicados)
    private static final Set<String> ipsQueVotaron = ConcurrentHashMap.newKeySet();

    public static void main(String[] args) {
        try {
            // 1. Abrir el socket UDP en el puerto 5001
            DatagramSocket socket = new DatagramSocket(PUERTO);
            System.out.println("Servidor de votación Eurovisión UDP escuchando en el puerto " + PUERTO + "...");

            // 2. Bucle permanente para recibir votos y consultas de resultados
            while (true) {
                byte[] buffer = new byte[1024];
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

                socket.receive(paquete);

                // 3. Delegar cada petición en un hilo independiente
                new Thread(() -> procesarPeticion(socket, paquete)).start();
            }

        } catch (SocketException ex) {
            System.err.println(ex.getMessage());
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
        }
    }

    private static void procesarPeticion(DatagramSocket socket, DatagramPacket paquete) {
        // 1. Leer el mensaje enviado por el cliente
        String mensaje = new String(paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8).trim();
        String respuesta = "COMANDO_NO_VALIDO";

        // 2. Procesar voto (VOTE#<pais>) o consulta de resultados (RESULTS)
        if (mensaje.startsWith("VOTE#")) {
            String[] partes = mensaje.split("#", 2);
            String pais = partes.length == 2 ? partes[1].trim() : "";

            if (!pais.isEmpty()) {
                String ipCliente = paquete.getAddress().getHostAddress();
                // Comprobar que esta IP no haya votado previamente
                if (ipsQueVotaron.add(ipCliente)) {
                    votos.merge(pais, 1, Integer::sum);
                    System.out.println("Voto registrado para " + pais + " desde " + ipCliente);
                    respuesta = "OK";
                } else {
                    System.out.println("Voto duplicado rechazado desde " + ipCliente);
                    respuesta = "ALREADY_VOTED";
                }
            }
        } else if (mensaje.equals("RESULTS")) {
            // Construir el recuento global con el formato RESULTS#Pais=Votos#...
            if (votos.isEmpty()) {
                respuesta = "RESULTS#SIN_VOTOS";
            } else {
                StringBuilder sb = new StringBuilder("RESULTS");
                for (Map.Entry<String, Integer> entry : votos.entrySet()) {
                    sb.append("#").append(entry.getKey()).append("=").append(entry.getValue());
                }
                respuesta = sb.toString();
            }
        }

        // 3. Enviar la respuesta al cliente
        try {
            byte[] datos = respuesta.getBytes(StandardCharsets.UTF_8);
            DatagramPacket paqueteRespuesta = new DatagramPacket(
                    datos,
                    datos.length,
                    paquete.getAddress(),
                    paquete.getPort()
            );
            socket.send(paqueteRespuesta);
        } catch (IOException ex) {
            System.err.println("Error enviando respuesta: " + ex.getMessage());
        }
    }
}
