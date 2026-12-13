package UD03_Ejemplos_TCP.ejemplo2;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClienteEcoTCP {

    public static void main(String[] args) {
        try {
            // 1. Conectar con el servidor ECO en localhost:5000
            Socket socket = new Socket("localhost", 5000);

            // 2. Abrir flujos de entrada y salida en la misma conexión TCP
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );
            PrintWriter salida = new PrintWriter(
                    socket.getOutputStream(),
                    true
            );

            // 3. Enviar el mensaje y esperar la respuesta del servidor
            salida.println("Hola servidor");
            String respuesta = entrada.readLine();
            System.out.println("Respuesta: " + respuesta);

            // 4. Cerrar el socket
            socket.close();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
