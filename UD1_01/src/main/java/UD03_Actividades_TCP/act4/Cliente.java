package UD03_Actividades_TCP.act4;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {

    // CONFIGURACIÓN DE LA CONEXIÓN AL SERVIDOR
    private static final String HOST = "localhost"; // o "192.168.0.111" para pruebas en red
    private static final int PUERTO = 5001;

    public static void main(String[] args) {

        System.out.println("JUEGO: ADIVINA EL NÚMERO (1 - 100)");
        System.out.println("Conectando con el servidor " + HOST + ":" + PUERTO + "...");

        try {
            // CREAMOS LA CONEXIÓN CON EL SERVIDOR
            Socket socket = new Socket(HOST, PUERTO);

            // CREAMOS LOS FLUJOS DE ENTRADA Y SALIDA CON EL SERVIDOR
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );
            PrintWriter salida = new PrintWriter(
                    socket.getOutputStream(),
                    true
            );
            Scanner sc = new Scanner(System.in);

            System.out.println("¡Conectado! La partida ha comenzado.\n");

            int intentos = 0;
            boolean acertado = false;

            // BUCLE DE LA PARTIDA: PERMANECE ABIERTO HASTA ACERTAR
            while (!acertado) {
                System.out.print("Introduce un número (1-100): ");

                // VALIDAMOS QUE LA ENTRADA SEA UN NÚMERO ENTERO
                if (!sc.hasNextInt()) {
                    System.out.println("Entrada no válida. Debe ser un número entero.");
                    sc.next(); // Limpiamos la entrada inválida
                    continue;
                }

                int numero = sc.nextInt();
                intentos++;


                // ENVIAMOS EL INTENTO AL SERVIDOR SIGUIENDO EL PROTOCOLO: INTENTO#<numero>
                salida.println("INTENTO#" + numero);

                // RECIBIMOS LA RESPUESTA DEL SERVIDOR
                String respuesta = entrada.readLine();

                if (respuesta == null) {
                    System.out.println("El servidor ha cerrado la conexión.");
                    break;
                }

                // PROCESAMOS LA PISTA DEL SERVIDOR (MAYOR, MENOR O CORRECTO)
                switch (respuesta.toUpperCase()) {
                    case "MAYOR":
                        System.out.println(">> El número secreto es MAYOR.\n");
                        break;

                    case "MENOR":
                        System.out.println(">> El número secreto es MENOR.\n");
                        break;

                    case "CORRECTO":
                        System.out.println("\n>> ¡ENHORABUENA! Has acertado el número.");
                        System.out.println(">> Total de intentos realizados: " + intentos);
                        acertado = true; // Termina la partida
                        break;

                    default:
                        System.out.println(">> Respuesta del servidor: " + respuesta + "\n");
                        break;
                }
            }

            System.out.println("\nFin de la partida. Desconectado del servidor.");

        } catch (Exception e) {
            System.err.println("Error en la conexión con el servidor: " + e.getMessage());
        }

    }

}
