package UD01_EJERCICIOS;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class ej03 {
    public static void main(String[] args) {

        try {
            Charset charset = Charset.forName("Cp850");

            // 1. Ejecutar el comando nslookup para resolver el dominio web
            ProcessBuilder pb1 = new ProcessBuilder("nslookup", "www.google.com");
            Process p1 = pb1.start();
            InputStream is1 = p1.getInputStream();
            InputStreamReader isr1 = new InputStreamReader(is1, charset);
            BufferedReader br1 = new BufferedReader(isr1);

            String line;
            String ip = "";
            boolean esRespuesta = false;

            // Procesar la salida de nslookup
            while ((line = br1.readLine()) != null) {
                // nslookup primero muestra el servidor DNS local; esperamos a la sección con el Nombre del host
                if (line.toLowerCase().contains("nombre:") || line.toLowerCase().contains("name:")) {
                    esRespuesta = true;
                    continue;
                }

                // Una vez pasada la cabecera, buscamos la dirección IP (IPv4) del servidor
                if (esRespuesta) {
                    if (line.contains("Address:") || line.contains("Addresses:")) {
                        String[] partes = line.split(":");
                        String posibleIp = partes[1].trim();
                        // Verificamos que sea IPv4 (contiene puntos y no contiene dos puntos de IPv6)
                        if (posibleIp.contains(".") && !posibleIp.contains(":")) {
                            ip = posibleIp;
                            break;
                        }
                    } else if (line.contains(".") && !line.contains(":")) {
                        // En algunas versiones de Windows las IPs adicionales aparecen directamente tabuladas
                        ip = line.trim();
                        break;
                    }
                }
            }

            p1.waitFor();
            System.out.println("IP encontrada: " + ip);

            // 2. Ejecutar el comando ping hacia la IP encontrada enviando 4 paquetes (-n 4)
            ProcessBuilder pb2 = new ProcessBuilder("ping", "-n", "4", ip);
            Process p2 = pb2.start();
            InputStream is2 = p2.getInputStream();
            InputStreamReader isr2 = new InputStreamReader(is2, charset);
            BufferedReader br2 = new BufferedReader(isr2);

            // 3. Procesar la salida del ping para comprobar si fue satisfactorio y obtener el tiempo medio
            while ((line = br2.readLine()) != null) {
                // Comprobar si no hubo pérdida de paquetes
                if (line.contains("(0% perdidos)")) {
                    System.out.println("Ping satisfactorio: Sí (0% paquetes perdidos)");
                }

                // Capturar la línea del tiempo promedio calculada por ping
                if (line.contains("Media =")) {
                    String[] partes = line.split("Media =");
                    System.out.println("Tiempo promedio: " + partes[1].trim());
                }
            }

            p2.waitFor();

        } catch (IOException | InterruptedException e) {
            System.err.println("Error al ejecutar los procesos: " + e.getMessage());
        }

    }
}
