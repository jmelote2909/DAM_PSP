package UD03_Actividades_TCP.act5;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {

    private static final String HOST = "localhost"; // o "192.168.0.111" para pruebas en red
    private static final int PUERTO = 5001;

    public static void main(String[] args) {
        try (
                // 1. Conectar con el servidor de reservas y abrir flujos de comunicación
                Socket socket = new Socket(HOST, PUERTO);
                BufferedReader entrada = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter salida = new PrintWriter(socket.getOutputStream(), true);
                Scanner sc = new Scanner(System.in)
        ) {
            System.out.println("Conectado al sistema de reservas.");
            System.out.println("Comandos: LISTAR, RESERVAR#<plaza>, CANCELAR#<plaza>, SALIR (plazas A1..A10)");

            // 2. Bucle para enviar comandos y mostrar la respuesta del servidor
            while (true) {
                System.out.print("\nComando: ");
                String comando = sc.nextLine().trim();

                if (comando.isEmpty()) {
                    continue;
                }

                // Enviar comando y leer respuesta
                salida.println(comando);
                String respuesta = entrada.readLine();

                if (respuesta == null) {
                    System.out.println("El servidor ha cerrado la conexión.");
                    break;
                }

                System.out.println("Servidor: " + respuesta);

                // 3. Terminar si el cliente envió SALIR
                if (comando.equalsIgnoreCase("SALIR")) {
                    break;
                }
            }
        } catch (Exception e) {
            System.err.println("Error en el cliente de reservas: " + e.getMessage());
        }
    }
}
