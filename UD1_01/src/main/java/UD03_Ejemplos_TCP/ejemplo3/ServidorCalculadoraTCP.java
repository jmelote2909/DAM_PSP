package UD03_Ejemplos_TCP.ejemplo3;

import java.net.ServerSocket;
import java.net.Socket;

public class ServidorCalculadoraTCP {

    public static void main(String[] args) {
        try {
            // 1. Iniciar el servidor multihilo en el puerto 5000
            ServerSocket servidor = new ServerSocket(5000);
            System.out.println("Servidor calculadora iniciado");

            // 2. Bucle permanente: aceptar clientes y delegar cada uno en un hilo independiente
            while (true) {
                Socket cliente = servidor.accept();

                Thread hilo = new Thread(
                        new ManejadorCliente(cliente)
                );
                hilo.start();
            }
        } catch (Exception e) {
            System.err.println(e.getMessage());
        }
    }
}
