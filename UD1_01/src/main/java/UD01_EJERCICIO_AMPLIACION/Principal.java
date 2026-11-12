package UD01_EJERCICIO_AMPLIACION;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.util.Scanner;

// java -cp target/classes UD01_EJERCICIO_AMPLIACION.CalculaHash "OpenAI"

public class Principal {

    public static void main(String[] args) {

        // Ampliación: Comprobar si se ha recibido la opción -f <nombre_fichero>
        File ficheroSalida = null;
        if (args.length >= 2 && args[0].equalsIgnoreCase("-f")) {
            ficheroSalida = new File(args[1]);
        }

        // 1. Pedir al usuario que introduzca un texto por teclado
        Scanner sc = new Scanner(System.in);
        System.out.print("Introduce un texto: ");
        String texto = sc.nextLine();

        try {
            // Obtenemos el classpath actual para que funcione en cualquier entorno (IDE,
            // terminal, etc.)
            String classpath = System.getProperty("java.class.path");
            if (classpath == null || classpath.isEmpty() || classpath.equals(".")) {
                classpath = "target/classes";
            }

            // 2. Crear ProcessBuilder para ejecutar la clase CalculaHash con el texto como
            // argumento
            ProcessBuilder pb = new ProcessBuilder(
                    "java",
                    "-cp",
                    classpath,
                    "UD01_EJERCICIO_AMPLIACION.CalculaHash",
                    texto);

            // Redirigir errores para capturarlos en el mismo flujo en caso de fallo
            pb.redirectErrorStream(true);

            // Ampliación: Si se indicó la opción -f, redirigir la salida directamente al
            // fichero con redirectOutput
            if (ficheroSalida != null) {
                pb.redirectOutput(ficheroSalida);
            }

            // 3. Iniciar el proceso independiente
            Process p = pb.start();

            // 4. Si no hay fichero de salida, leer la salida estándar y mostrarla en la
            // consola de Principal
            if (ficheroSalida == null) {
                Charset charset = Charset.forName("Cp850");
                InputStream is = p.getInputStream();
                InputStreamReader isr = new InputStreamReader(is, charset);
                BufferedReader br = new BufferedReader(isr);

                String line;
                while ((line = br.readLine()) != null) {
                    System.out.println(line);
                }
                br.close();
            } else {
                System.out.println("Salida guardada directamente en el fichero: " + ficheroSalida.getName());
            }

            // 5. Esperar a que el proceso termine y comprobar su código de salida
            int exitCode = p.waitFor();
            System.out.println("El proceso finalizó con código: " + exitCode);

        } catch (IOException | InterruptedException e) {
            System.err.println("Error al ejecutar el proceso: " + e.getMessage());
        }

        sc.close();

    }

}
