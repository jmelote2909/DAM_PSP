package UD03_Actividades_TCP.act3;

import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

public class Servidor {

    // PUERTO EN EL QUE ESCUCHARÁ EL SERVIDOR
    private static final int PUERTO = 5001;

    // COLECCIÓN COMPARTIDA CON LOS CLIENTES ACTIVOS
    // Varios hilos acceden a esta lista, por lo que se protege con métodos synchronized
    private static final List<ManejadorCliente> clientes = new ArrayList<>();

    public static void main(String[] args) {
        try {
            // CREAMOS EL SERVIDOR EN EL PUERTO 5001
            ServerSocket servidor = new ServerSocket(PUERTO);
            System.out.println("Servidor de chat multicliente iniciado en el puerto " + PUERTO);

            // BUCLE INFINITO PARA ACEPTAR CONEXIONES DE CLIENTES
            while (true) {
                // ACEPTAMOS LA CONEXIÓN DEL CLIENTE
                Socket cliente = servidor.accept();
                System.out.println("Nueva conexión recibida desde " + cliente.getInetAddress());

                // CREAMOS EL MANEJADOR PARA ESTE CLIENTE
                ManejadorCliente manejador = new ManejadorCliente(cliente);

                // AÑADIMOS EL CLIENTE A LA COLECCIÓN COMPARTIDA
                agregarCliente(manejador);

                // CREAMOS Y LANZAMOS UN HILO POR CADA CONEXIÓN
                Thread hilo = new Thread(manejador);
                hilo.start();
            }

        } catch (Exception e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }

    // MÉTODO SINCRONIZADO PARA AÑADIR UN CLIENTE DE FORMA SEGURA
    public static synchronized void agregarCliente(ManejadorCliente cliente) {
        clientes.add(cliente);
        System.out.println("Cliente conectado. Total conectados: " + clientes.size());
    }

    // MÉTODO SINCRONIZADO PARA ELIMINAR UN CLIENTE DE LA LISTA AL SALIR
    public static synchronized void eliminarCliente(ManejadorCliente cliente) {
        clientes.remove(cliente);
        System.out.println("Cliente desconectado. Total conectados: " + clientes.size());
    }

    // MÉTODO SINCRONIZADO PARA REENVIAR UN MENSAJE AL RESTO DE CLIENTES CONECTADOS
    public static synchronized void reenviarMensaje(String mensaje, ManejadorCliente emisor) {
        for (ManejadorCliente c : clientes) {
            // Reenviamos a todos los clientes excepto al que lo envió
            if (c != emisor) {
                c.enviarMensaje(mensaje);
            }
        }
    }
}