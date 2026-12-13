package UD03_Ejemplos_TCP.ejemplo2;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorEcoTCP {

    public static void main(String[] args) {
        try {
            // 1. Iniciar el servidor ECO TCP en el puerto 5000
            ServerSocket servidor = new ServerSocket(5000);
            System.out.println("Servidor ECO esperando conexión...");

            // 2. Aceptar la conexión del cliente
            Socket cliente = servidor.accept();

            // 3. Abrir flujos de entrada y salida sobre el mismo socket bidireccional
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(cliente.getInputStream())
            );
            PrintWriter salida = new PrintWriter(
                    cliente.getOutputStream(),
                    true
            );

            // 4. Leer el mensaje del cliente y devolverlo con el prefijo ECO:
            String mensaje = entrada.readLine();
            System.out.println("Recibido: " + mensaje);
            salida.println("ECO: " + mensaje);

            // 5. Cerrar los sockets
            cliente.close();
            servidor.close();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
