package UD03_Actividades_TCP.act4;

import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    private static final int PUERTO = 5001;

    public static void main(String[] args) {
        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor 'Adivina el número' escuchando en el puerto " + PUERTO + "...");

            // 1. Aceptar conexiones indefinidamente y crear una partida independiente por cliente
            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Nueva partida iniciada para " + cliente.getInetAddress());
                new Thread(new ManejadorCliente(cliente)).start();
            }
        } catch (Exception e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }
}
