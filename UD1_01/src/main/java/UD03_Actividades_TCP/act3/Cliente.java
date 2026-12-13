package UD03_Actividades_TCP.act3;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {

    private static final String HOST = "localhost";
    private static final int PUERTO = 5001;

    public static void main(String[] args) {
        try {
            // 1. Conectar con el servidor de chat y abrir flujos de entrada/salida
            Socket socket = new Socket(HOST, PUERTO);

            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );
            PrintWriter salida = new PrintWriter(
                    socket.getOutputStream(),
                    true
            );
            Scanner sc = new Scanner(System.in);

            // 2. Identificar al usuario en el servidor mediante LOGIN#<nombre>
            System.out.print("Introduce tu nombre para el chat: ");
            String nombre = sc.nextLine().trim();
            salida.println("LOGIN#" + nombre);

            // 3. Hilo receptor: muestra los mensajes del servidor sin bloquear la escritura
            Thread hiloReceptor = new Thread(() -> {
                try {
                    String mensajeServidor;
                    while ((mensajeServidor = entrada.readLine()) != null) {
                        System.out.println(mensajeServidor);
                    }
                } catch (Exception e) {
                    if (!socket.isClosed()) {
                        System.err.println("Conexión cerrada: " + e.getMessage());
                    }
                }
            });
            hiloReceptor.setDaemon(true);
            hiloReceptor.start();

            // 4. Hilo principal: lee lo que escribe el usuario y lo envía como MSG#<texto>
            System.out.println("Escribe tus mensajes (escribe SALIR para desconectar):");
            while (true) {
                String texto = sc.nextLine();
                if (texto.equalsIgnoreCase("SALIR")) {
                    salida.println("SALIR");
                    break;
                }
                salida.println("MSG#" + texto);
            }

            // 5. Cerrar recursos al salir del chat
            socket.close();
            sc.close();
        } catch (Exception e) {
            System.err.println("Error en el cliente de chat: " + e.getMessage());
        }
    }
}
