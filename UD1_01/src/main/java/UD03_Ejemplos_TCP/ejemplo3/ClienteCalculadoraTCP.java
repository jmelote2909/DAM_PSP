package UD03_Ejemplos_TCP.ejemplo3;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class ClienteCalculadoraTCP {

    public static void main(String[] args) {
        try {
            // 1. Conectar con el servidor calculadora en localhost:5000
            Socket socket = new Socket("localhost", 5000);

            // 2. Abrir flujos de comunicación y lectura por teclado
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );
            PrintWriter salida = new PrintWriter(
                    socket.getOutputStream(),
                    true
            );
            Scanner teclado = new Scanner(System.in);

            // 3. Bucle persistente para enviar varias operaciones antes de SALIR
            while (true) {
                System.out.print("Operación: ");
                String mensaje = teclado.nextLine();

                salida.println(mensaje);

                String respuesta = entrada.readLine();
                System.out.println("Servidor: " + respuesta);

                if (mensaje.equalsIgnoreCase("SALIR")) {
                    break;
                }
            }

            // 4. Cerrar socket y teclado
            socket.close();
            teclado.close();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
