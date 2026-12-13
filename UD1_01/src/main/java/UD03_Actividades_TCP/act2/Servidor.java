package UD03_Actividades_TCP.act2;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    private static final int PUERTO = 5001;
    // Carpeta donde se almacenan los ficheros disponibles para descarga
    public static final File CARPETA_FICHEROS = new File("compartidos");

    public static void main(String[] args) {
        // 1. Preparar la carpeta compartida con ficheros de ejemplo si está vacía
        inicializarCarpeta();

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor de descargas TCP escuchando en el puerto " + PUERTO + "...");

            // 2. Bucle permanente para aceptar clientes y atenderlos en hilos independientes
            while (true) {
                Socket cliente = servidor.accept();
                System.out.println("Cliente conectado: " + cliente.getInetAddress());
                new Thread(new ManejadorCliente(cliente)).start();
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }

    private static void inicializarCarpeta() {
        if (!CARPETA_FICHEROS.exists()) {
            CARPETA_FICHEROS.mkdirs();
        }
        File[] archivos = CARPETA_FICHEROS.listFiles();
        // Si no hay ningún fichero, creamos dos archivos de prueba para poder probar LIST y GET
        if (archivos == null || archivos.length == 0) {
            crearFicheroEjemplo("tema1.txt", "Contenido de ejemplo del tema 1 de PSP.\n");
            crearFicheroEjemplo("datos.txt", "id,nombre,valor\n1,sensor1,22.5\n");
        }
    }

    private static void crearFicheroEjemplo(String nombre, String contenido) {
        try (FileWriter fw = new FileWriter(new File(CARPETA_FICHEROS, nombre))) {
            fw.write(contenido);
        } catch (IOException e) {
            System.err.println("No se pudo crear el fichero de ejemplo " + nombre + ": " + e.getMessage());
        }
    }
}
