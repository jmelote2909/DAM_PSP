package UD01_EJERCICIOS;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;

public class ej05 {

    public static void main(String[] args) {

        try {
            Charset charset = Charset.forName("Cp850");

            // 1. Ejecutar el comando 'tasklist' para listar todos los procesos del sistema
            ProcessBuilder pb = new ProcessBuilder("tasklist");
            Process p = pb.start();
            InputStream is = p.getInputStream();
            InputStreamReader isr = new InputStreamReader(is, charset);
            BufferedReader br = new BufferedReader(isr);

            int count = 0;
            String line;
            // 2 y 3. Procesar la salida y detectar si hay procesos 'chrome.exe' (ignorando mayúsculas/minúsculas)
            while ((line = br.readLine()) != null) {
                if (line.toLowerCase().contains("chrome.exe")) {
                    count++;
                }
            }
            p.waitFor();

            // 6. Indicar si se han encontrado procesos de Chrome
            if (count > 0) {
                System.out.println("Se han encontrado " + count + " proceso(s) de Chrome en ejecución.");

                // 4. Si hay procesos, ejecutar 'taskkill /IM chrome.exe /F' para cerrarlos de forma forzada
                ProcessBuilder pb2 = new ProcessBuilder("taskkill", "/IM", "chrome.exe", "/F");

                // 5. Capturar posibles errores unificando el flujo de error con el de salida
                pb2.redirectErrorStream(true);
                Process p2 = pb2.start();

                InputStream is2 = p2.getInputStream();
                InputStreamReader isr2 = new InputStreamReader(is2, charset);
                BufferedReader br2 = new BufferedReader(isr2);

                String line2;
                while ((line2 = br2.readLine()) != null) {
                    // Consumimos la salida generada por taskkill
                }

                int exitCode = p2.waitFor();

                // 6. Mostrar si se han cerrado correctamente o si ha ocurrido algún error
                if (exitCode == 0) {
                    System.out.println("Los procesos de Chrome se han cerrado correctamente.");
                } else {
                    System.err.println("Ha ocurrido un error al intentar cerrar los procesos (código de salida: " + exitCode + ").");
                }

            } else {
                System.out.println("No se han encontrado procesos de Chrome en ejecución.");
            }

        } catch (IOException | InterruptedException e) {
            System.err.println("Error en la ejecución del comando: " + e.getMessage());
        }

    }

}
