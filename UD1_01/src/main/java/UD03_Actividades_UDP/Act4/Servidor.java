package UD03_Actividades_UDP.Act4;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.SocketException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class Servidor {

    public static final int PUERTO = 5001;
    // Límite de 43.200 medidas por sensor (24 horas tomando una medida cada 2 segundos)
    private static final int MAX_MEDIDAS = 43200;
    // Mapa concurrente que asocia cada ID de sensor con su histórico de temperaturas
    private static final Map<String, Deque<Double>> medidasPorSensor = new ConcurrentHashMap<>();

    public static void main(String[] args) {
        try {
            // 1. Abrir el socket UDP en el puerto 5001
            DatagramSocket socket = new DatagramSocket(PUERTO);
            System.out.println("Servidor IoT de sensores escuchando en el puerto " + PUERTO + "...");

            // 2. Bucle permanente para recibir medidas y consultas
            while (true) {
                byte[] buffer = new byte[1024];
                DatagramPacket paquete = new DatagramPacket(buffer, buffer.length);

                socket.receive(paquete);

                // 3. Procesar cada petición en un hilo independiente para no bloquear nuevas medidas
                new Thread(() -> procesarPeticion(socket, paquete)).start();
            }

        } catch (SocketException ex) {
            System.err.println(ex.getMessage());
        } catch (IOException ex) {
            System.err.println(ex.getMessage());
        }
    }

    private static void procesarPeticion(DatagramSocket socket, DatagramPacket paquete) {
        // 1. Decodificar el mensaje y separar sus campos
        String mensaje = new String(paquete.getData(), 0, paquete.getLength(), StandardCharsets.UTF_8).trim();
        String[] partes = mensaje.split("#");
        String respuesta = "ERROR";

        // 2. Distinguir entre envío de medida (TEMP#ID#VALOR) y consulta estadística
        if (partes.length == 3 && partes[0].equals("TEMP")) {
            String id = partes[1].trim();
            try {
                double valor = Double.parseDouble(partes[2].trim());
                guardarMedida(id, valor);
                System.out.printf(Locale.US, "Medida guardada -> %s: %.1f ºC%n", id, valor);
                respuesta = "OK";
            } catch (NumberFormatException ex) {
                respuesta = "ERROR_FORMATO";
            }
        } else if (partes.length == 2) {
            String comando = partes[0].trim();
            String id = partes[1].trim();
            respuesta = calcularRespuestaConsulta(comando, id);
        }

        // 3. Enviar la respuesta al cliente que realizó la petición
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

    private static void guardarMedida(String id, double valor) {
        Deque<Double> cola = medidasPorSensor.computeIfAbsent(id, k -> new ArrayDeque<>());
        // Sincronizar sobre la cola del sensor para evitar condiciones de carrera al añadir/descartar
        synchronized (cola) {
            if (cola.size() >= MAX_MEDIDAS) {
                cola.pollFirst(); // Descartar la medida más antigua si se alcanza el límite
            }
            cola.addLast(valor);
        }
    }

    private static String calcularRespuestaConsulta(String comando, String id) {
        Deque<Double> cola = medidasPorSensor.get(id);
        if (cola == null) {
            return "NOT_FOUND";
        }

        // Leer de forma segura la colección de medidas del sensor
        synchronized (cola) {
            if (cola.isEmpty()) {
                return "NOT_FOUND";
            }

            switch (comando) {
                case "STATUS":
                    return String.format(Locale.US, "VAL#%.1f", cola.peekLast());
                case "MAX": {
                    double max = Double.NEGATIVE_INFINITY;
                    for (double v : cola) {
                        if (v > max) {
                            max = v;
                        }
                    }
                    return String.format(Locale.US, "MAX#%.1f", max);
                }
                case "MIN": {
                    double min = Double.POSITIVE_INFINITY;
                    for (double v : cola) {
                        if (v < min) {
                            min = v;
                        }
                    }
                    return String.format(Locale.US, "MIN#%.1f", min);
                }
                case "MED": {
                    double suma = 0;
                    for (double v : cola) {
                        suma += v;
                    }
                    double media = suma / cola.size();
                    return String.format(Locale.US, "MED#%.1f", media);
                }
                default:
                    return "COMANDO_NO_VALIDO";
            }
        }
    }
}
