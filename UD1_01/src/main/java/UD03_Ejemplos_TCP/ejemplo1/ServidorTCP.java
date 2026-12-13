package UD03_Ejemplos_TCP.ejemplo1;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;

public class ServidorTCP {

    public static void main(String[] args) {
        try {
            // 1. Iniciar el servidor TCP escuchando en el puerto 5000
            ServerSocket servidor = new ServerSocket(5000);
            System.out.println("Servidor esperando conexión...");

            // 2. Aceptar de forma bloqueante la conexión de un cliente
            Socket cliente = servidor.accept();
            System.out.println("Cliente conectado");

            // 3. Crear el flujo de entrada para leer texto enviado por el cliente
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(cliente.getInputStream())
            );

            // 4. Leer una línea de texto y mostrarla por consola
            String mensaje = entrada.readLine();
            System.out.println("Recibido: " + mensaje);

            // 5. Cerrar el socket del cliente y el del servidor
            cliente.close();
            servidor.close();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
