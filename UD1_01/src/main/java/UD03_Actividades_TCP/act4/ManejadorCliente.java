package UD03_Actividades_TCP.act4;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Random;

public class ManejadorCliente implements Runnable {

    private final Socket socket;
    // Cada hilo/sesión mantiene su propio número secreto entre 1 y 100
    private final int numeroSecreto;

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
        this.numeroSecreto = new Random().nextInt(100) + 1;
    }

    @Override
    public void run() {
        try (
                Socket s = this.socket;
                BufferedReader entrada = new BufferedReader(new InputStreamReader(s.getInputStream()));
                PrintWriter salida = new PrintWriter(s.getOutputStream(), true)
        ) {
            String mensaje;
            // 1. Leer intentos del jugador hasta que acierte o cierre la conexión
            while ((mensaje = entrada.readLine()) != null) {
                String[] partes = mensaje.split("#");
                if (partes.length != 2 || !partes[0].equalsIgnoreCase("INTENTO")) {
                    salida.println("ERROR#FORMATO_INCORRECTO");
                    continue;
                }

                // 2. Comparar el intento recibido con el número secreto y responder MAYOR, MENOR o CORRECTO
                try {
                    int intento = Integer.parseInt(partes[1].trim());
                    if (intento < numeroSecreto) {
                        salida.println("MAYOR");
                    } else if (intento > numeroSecreto) {
                        salida.println("MENOR");
                    } else {
                        salida.println("CORRECTO");
                        break;
                    }
                } catch (NumberFormatException e) {
                    salida.println("ERROR#NUMERO_NO_VALIDO");
                }
            }
        } catch (Exception e) {
            System.err.println("Error en partida con cliente: " + e.getMessage());
        }
    }
}
