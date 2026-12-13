package UD03_Actividades_TCP.act5;

import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    private static final int PUERTO = 5001;

    public static void main(String[] args) {
        // 1. Crear una única instancia de GestorReservas compartida entre todos los clientes
        GestorReservas gestor = new GestorReservas();

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor de reservas TCP escuchando en el puerto " + PUERTO + "...");

            // 2. Aceptar conexiones y pasar a cada hilo la misma referencia al gestor compartido
            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getInetAddress());
                new Thread(new ManejadorCliente(cliente, gestor)).start();
            }
        } catch (Exception e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }
}
