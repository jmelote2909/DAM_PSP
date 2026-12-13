package UD03_Actividades_TCP.act3;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ManejadorCliente implements Runnable {

    private final Socket socket;
    private PrintWriter salida;
    private String nombre = "Servidor"; // Nombre por defecto hasta que el cliente se identifique

    public ManejadorCliente(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            // CREAMOS LOS FLUJOS DE ENTRADA Y SALIDA CON EL CLIENTE
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream())
            );

            salida = new PrintWriter(socket.getOutputStream(), true);

            String mensaje;

            // LEEMOS LOS MENSAJES QUE ENVÍA EL CLIENTE
            while ((mensaje = entrada.readLine()) != null) {

                // COMANDO SALIR: FINALIZA LA CONEXIÓN DEL CLIENTE
                if (mensaje.equalsIgnoreCase("SALIR")) {
                    System.out.println(nombre + " ha enviado SALIR");
                    salida.println("Desconectado con éxito.");
                    break;
                }

                // PROCESAMOS EL PROTOCOLO (SEPARADO POR #)
                String[] partes = mensaje.split("#", 2);
                String comando = partes[0].toUpperCase();

                switch (comando) {
                    case "LOGIN":
                        if (partes.length > 1 && !partes[1].trim().isEmpty()) {
                            nombre = partes[1].trim();
                        }
                        System.out.println("Usuario identificado en el chat: " + nombre);
                        // Avisamos al resto de clientes conectados
                        Servidor.reenviarMensaje("[SISTEMA]: " + nombre + " se ha conectado al chat.", this);
                        salida.println("[SISTEMA]: Bienvenido al chat, " + nombre + "!");
                        break;

                    case "MSG":
                        if (partes.length > 1) {
                            String texto = partes[1];
                            System.out.println("[" + nombre + "]: " + texto);
                            // Reenviamos el mensaje al resto de clientes conectados
                            Servidor.reenviarMensaje(nombre + ": " + texto, this);
                        }
                        break;

                    default:
                        salida.println("[ERROR]: Comando no reconocido. Usa LOGIN#nombre, MSG#texto o SALIR.");
                        break;
                }
            }

        } catch (Exception e) {
            System.err.println("Conexión perdida con " + nombre + ": " + e.getMessage());
        } finally {
            // AL TERMINAR EL BUCLE O SI HAY ERROR, ELIMINAMOS AL CLIENTE Y AVISAMOS AL RESTO
            Servidor.eliminarCliente(this);
            Servidor.reenviarMensaje("[SISTEMA]: " + nombre + " ha salido del chat.", this);

            // CERRAMOS EL SOCKET
            try {
                if (socket != null && !socket.isClosed()) {
                    socket.close();
                }
            } catch (Exception e) {
                System.err.println("Error al cerrar el socket de " + nombre + ": " + e.getMessage());
            }
        }
    }

    // MÉTODO PARA ENVIARLE UN MENSAJE A ESTE CLIENTE CONCRETO
    public void enviarMensaje(String mensaje) {
        if (salida != null) {
            salida.println(mensaje);
        }
    }

    public String getNombre() {
        return nombre;
    }

}
