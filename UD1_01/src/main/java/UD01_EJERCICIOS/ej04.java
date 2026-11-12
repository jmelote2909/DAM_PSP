package UD01_EJERCICIOS;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class ej04 {

    public static void main(String[] args) {

        String dominio = "www.google.com";

        try {
            Charset charset = Charset.forName("Cp850");

            // 1. Ejecutar nslookup para resolver el dominio
            ProcessBuilder pb1 = new ProcessBuilder("nslookup", dominio);
            Process p1 = pb1.start();
            InputStream is1 = p1.getInputStream();
            InputStreamReader isr1 = new InputStreamReader(is1, charset);
            BufferedReader br1 = new BufferedReader(isr1);

            String line;
            String ip = "";
            boolean esRespuesta = false;

            // Procesar la salida y extraer la IP de respuesta
            while ((line = br1.readLine()) != null) {
                if (line.toLowerCase().contains("nombre:") || line.toLowerCase().contains("name:")) {
                    esRespuesta = true;
                    continue;
                }

                if (esRespuesta) {
                    if (line.contains("Address:") || line.contains("Addresses:")) {
                        String[] partes = line.split(":");
                        String posibleIp = partes[1].trim();
                        if (posibleIp.contains(".") && !posibleIp.contains(":")) {
                            ip = posibleIp;
                            break;
                        }
                    } else if (line.contains(".") && !line.contains(":")) {
                        ip = line.trim();
                        break;
                    }
                }
            }

            int exitCodeNslookup = p1.waitFor();

            // GESTIÓN DE ERROR 1: Controlar si el dominio no existe o falla la resolución DNS
            if (exitCodeNslookup != 0 || ip.isEmpty()) {
                System.err.println("Error de red: No se pudo resolver el dominio '" + dominio + "'. Comprueba el nombre o la conexión DNS.");
                return; // Finalizamos el programa para no intentar hacer ping a una IP inexistente
            }

            System.out.println("IP encontrada: " + ip);

            // 2. Ejecutar ping enviando 4 paquetes
            ProcessBuilder pb2 = new ProcessBuilder("ping", "-n", "4", ip);
            Process p2 = pb2.start();
            InputStream is2 = p2.getInputStream();
            InputStreamReader isr2 = new InputStreamReader(is2, charset);
            BufferedReader br2 = new BufferedReader(isr2);

            boolean pingSatisfactorio = false;
            String tiempoPromedio = "";

            // Analizar la salida del ping
            while ((line = br2.readLine()) != null) {
                if (line.contains("(0% perdidos)")) {
                    pingSatisfactorio = true;
                }

                if (line.contains("Media =")) {
                    String[] partes = line.split("Media =");
                    tiempoPromedio = partes[1].trim();
                }
            }

            int exitCodePing = p2.waitFor();

            // GESTIÓN DE ERROR 2: Controlar si el servidor no responde o el ping falla
            if (exitCodePing == 0 && pingSatisfactorio) {
                System.out.println("Ping satisfactorio: Sí (0% paquetes perdidos)");
                if (!tiempoPromedio.isEmpty()) {
                    System.out.println("Tiempo promedio: " + tiempoPromedio);
                }
            } else {
                System.err.println("Error de red: El servidor con IP " + ip + " no responde al ping o hubo pérdida de paquetes.");
            }

        } catch (IOException | InterruptedException e) {
            // GESTIÓN DE ERROR 3: Controlar excepciones del sistema en la ejecución de procesos
            System.err.println("Error al ejecutar los comandos: " + e.getMessage());
        }

    }

}
