package UD01_EJERCICIOS;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class ej02 {
    public static void main(String[] args) {

        try {
            // 1. Ejecutar el comando interno 'dir' a través de 'cmd /c' sobre la unidad C:\
            ProcessBuilder pb = new ProcessBuilder("cmd", "/c", "dir", "C:\\");
            Process p = pb.start();

            // 2. Capturar la salida estándar usando la codificación Cp850 de la consola de Windows
            Charset charset = Charset.forName("Cp850");
            InputStream is = p.getInputStream();
            InputStreamReader isr = new InputStreamReader(is, charset);
            BufferedReader br = new BufferedReader(isr);

            String line;
            // 3. Buscar en la salida la línea con la información de espacio libre
            while ((line = br.readLine()) != null) {
                if (line.contains("bytes libres")) {
                    // Extraer el fragmento después de 'dirs'
                    String[] partes = line.split("dirs");
                    System.out.println(partes[1].trim());

                    // Aislar el número de bytes antes del texto 'bytes libres'
                    String[] partes2 = partes[1].trim().split("bytes libres");
                    String bytesLibres = partes2[0].trim();

                    // Eliminar los puntos de separación de miles para obtener el número limpio
                    String[] partes3 = bytesLibres.split("\\.");
                    String numero = "";
                    for (String parte : partes3) {
                        numero += parte;
                    }

                    // Mostrar los bytes libres y convertir a Gigabytes (dividiendo entre 1024^3)
                    System.out.println("Bytes libres: " + numero + " bytes");
                    double gb = Double.parseDouble(numero) / 1024 / 1024 / 1024;
                    System.out.println("Bytes libres en GB: " + gb + " GB");
                }
            }

            // 4. Esperar a que el proceso cmd termine
            p.waitFor();

        } catch (IOException | InterruptedException e) {
            System.err.println("Error al ejecutar el comando: " + e.getMessage());
        }

    }
}
