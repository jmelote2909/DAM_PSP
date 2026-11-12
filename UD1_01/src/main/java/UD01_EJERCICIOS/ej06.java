package UD01_EJERCICIOS;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ej06 {

    public static void main(String[] args) {
        // 1. Crear una lista con varios dominios
        List<String> dominios = List.of(
                "www.google.com",
                "www.wikipedia.org",
                "www.github.com"
        );

        boolean isWindows = System.getProperty("os.name").toLowerCase().contains("win");
        Charset charset = isWindows ? Charset.forName("Cp850") : StandardCharsets.UTF_8;

        int servidoresAccesibles = 0;

        System.out.println("Comprobando el estado de los servidores con ping...\n");

        for (String dominio : dominios) {
            boolean accesible = false;

            try {
                // 2. Ejecutar un ping para cada dominio utilizando ProcessBuilder
                // En Windows se usa '-n 1', en Linux/Unix se usa '-c 1'
                ProcessBuilder pb = isWindows
                        ? new ProcessBuilder("ping", "-n", "1", dominio)
                        : new ProcessBuilder("ping", "-c", "1", dominio);

                pb.redirectErrorStream(true);
                Process process = pb.start();

                // 3. Leer y procesar la salida del comando para determinar si responde
                try (BufferedReader br = new BufferedReader(new InputStreamReader(process.getInputStream(), charset))) {
                    String linea;
                    while ((linea = br.readLine()) != null) {
                        String lineaLower = linea.toLowerCase();
                        // Comprobar indicadores típicos de respuesta válida (TTL o tiempo de respuesta)
                        // descartando líneas de error o host inaccesible
                        if ((lineaLower.contains("tiempo=") || lineaLower.contains("time=") || lineaLower.contains("ttl="))
                                && !lineaLower.contains("inaccesible")
                                && !lineaLower.contains("unreachable")
                                && !lineaLower.contains("agotado")) {
                            accesible = true;
                        }
                    }
                }

                int exitCode = process.waitFor();
                if (exitCode != 0) {
                    accesible = false;
                }

            } catch (IOException | InterruptedException e) {
                System.err.println("Error comprobando " + dominio + ": " + e.getMessage());
                accesible = false;
            }

            // 4. Mostrar para cada dominio si está accesible o no
            if (accesible) {
                System.out.println(dominio + " -> ACCESIBLE");
                servidoresAccesibles++;
            } else {
                System.out.println(dominio + " -> NO ACCESIBLE");
            }
        }

        // 5. Al finalizar, mostrar cuántos servidores han respondido correctamente del total comprobado
        System.out.println("\nResumen: " + servidoresAccesibles + " de " + dominios.size() + " servidores respondieron correctamente.");
    }
}
