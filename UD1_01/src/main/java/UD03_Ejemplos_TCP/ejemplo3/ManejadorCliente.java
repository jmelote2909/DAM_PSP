package UD03_Ejemplos_TCP.ejemplo3;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ManejadorCliente implements Runnable {

    private final Socket socket;

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            // 1. Crear flujos de entrada y salida para comunicarse con este cliente
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );
            PrintWriter salida = new PrintWriter(
                    socket.getOutputStream(),
                    true
            );

            // 2. Mantener la conexión abierta leyendo operaciones hasta recibir SALIR
            String mensaje;
            while ((mensaje = entrada.readLine()) != null) {
                if (mensaje.equalsIgnoreCase("SALIR")) {
                    salida.println("FIN");
                    break;
                }

                // Procesar el comando y enviar el resultado al cliente
                String respuesta = procesar(mensaje);
                salida.println(respuesta);
            }

            // 3. Cerrar el socket al finalizar la sesión del cliente
            socket.close();
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }

    private String procesar(String mensaje) {
        try {
            // 1. Separar el protocolo OPERACION#NUM1#NUM2
            String[] partes = mensaje.split("#");
            String operacion = partes[0].toUpperCase();
            double numero1 = Double.parseDouble(partes[1]);
            double numero2 = Double.parseDouble(partes[2]);

            double resultado;

            // 2. Ejecutar la operación solicitada controlando división por cero y comandos inválidos
            switch (operacion) {
                case "SUMA":
                    resultado = numero1 + numero2;
                    break;

                case "RESTA":
                    resultado = numero1 - numero2;
                    break;

                case "MULT":
                    resultado = numero1 * numero2;
                    break;

                case "DIV":
                    if (numero2 == 0) {
                        return "ERROR#DIVISION_POR_CERO";
                    }
                    resultado = numero1 / numero2;
                    break;

                default:
                    return "ERROR#OPERACION_NO_VALIDA";
            }

            return "RESULTADO#" + resultado;
        } catch (Exception e) {
            return "ERROR#FORMATO_INCORRECTO";
        }
    }
}
