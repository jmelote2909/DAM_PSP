package UD03_Actividades_TCP.act1;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("¿Qué nombre tiene el archivo (sin extensión)? ");
        String nombre = sc.nextLine().trim();

        File fichero = new File("src/main/java/UD03_Actividades_TCP/act1/" + nombre + ".pdf");
        if (!fichero.exists()) {
            System.err.println("Error: El fichero " + fichero.getName() + " no existe.");
            return;
        }

        System.out.println("Fichero encontrado (" + fichero.length() + " bytes). Conectando con el servidor...");

        try (
                //Socket socket = new Socket("192.168.0.132", 5001);
                Socket socket = new Socket("localhost", 5001);
                FileInputStream fis = new FileInputStream(fichero);
                DataOutputStream os = new DataOutputStream(socket.getOutputStream());
                DataInputStream is = new DataInputStream(socket.getInputStream())
        ) {
            System.out.println("Conexión establecida. Enviando archivo...");

            // 1. Enviar la cabecera exacta que espera el servidor: FILE#nombre#tamaño
            os.writeUTF("FILE#" + fichero.getName() + "#" + fichero.length());

            // 2. Enviar los bytes puros del archivo (sin convertir a String ni usar writeUTF)
            byte[] buffer = new byte[4096];
            int bytesLeidos;

            while ((bytesLeidos = fis.read(buffer)) != -1) {
                os.write(buffer, 0, bytesLeidos);
            }
            os.flush();

            // 3. Leer la confirmación del servidor ("OK" o "ERROR")
            String respuesta = is.readUTF();
            System.out.println("Respuesta del servidor: " + respuesta);

        } catch (Exception e) {
            System.err.println("Error en la conexión o envío: " + e.getMessage());
        }
    }
}