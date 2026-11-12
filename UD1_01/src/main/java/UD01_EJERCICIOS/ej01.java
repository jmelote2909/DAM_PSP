package UD01_EJERCICIOS;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class ej01 {

    public static void main(String[] args) {

        try {
            // 1. Ejecutar el comando del sistema 'systeminfo'
            ProcessBuilder pb = new ProcessBuilder("systeminfo");
            Process p = pb.start();

            // 2. Configurar la lectura con la codificación de Windows (Cp850) para acentos y caracteres especiales
            Charset charset = Charset.forName("Cp850");
            InputStream is = p.getInputStream();
            InputStreamReader isr = new InputStreamReader(is, charset);
            BufferedReader br = new BufferedReader(isr);

            String line;
            // 3. Procesar la salida línea por línea y filtrar únicamente los 3 datos requeridos
            while ((line = br.readLine()) != null) {

                // Filtrar el nombre del sistema operativo
                if (line.contains("Nombre del sistema operativo")) {
                    System.out.println("Sistema operativo: " + line.split(":")[1].trim());
                }

                // Filtrar el tipo de arquitectura del sistema
                if (line.contains("Tipo de sistema")) {
                    String[] partes = line.split(":");
                    System.out.println("Tipo de sistema: " + partes[1].trim());
                }

                // Filtrar la memoria física total instalada
                if (line.contains("Memoria") && line.contains("total")) {
                    String[] partes = line.split(":");
                    System.out.println("Memoria física total: " + partes[1].trim());
                }
            }

            // 4. Esperar a que el proceso termine su ejecución
            p.waitFor();

        } catch (IOException | InterruptedException e) {
            System.err.println("Error al ejecutar el comando: " + e.getMessage());
        }

    }

}
