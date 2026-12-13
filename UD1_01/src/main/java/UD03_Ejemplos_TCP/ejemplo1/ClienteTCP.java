package UD03_Ejemplos_TCP.ejemplo1;

import java.io.PrintWriter;
import java.net.Socket;

public class ClienteTCP {

    public static void main(String[] args) {
        try {
            // 1. Conectar con el servidor TCP en localhost:5000
            Socket socket = new Socket("localhost", 5000);

            // 2. Crear el flujo de salida con autoFlush=true para enviar texto
            PrintWriter salida = new PrintWriter(
                    socket.getOutputStream(),
                    true
            );

            // 3. Enviar el mensaje y cerrar la conexión
            salida.println("Hola servidor");
            socket.close();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
