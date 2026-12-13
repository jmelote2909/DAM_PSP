package UD03_Actividades_TCP.act2;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class Cliente {

    private static final String HOST = "localhost";
    private static final int PUERTO = 5001;
    // Carpeta local donde se guardarán los ficheros descargados
    private static final File CARPETA_DESCARGAS = new File("descargas");

    public static void main(String[] args) {
        // 1. Crear la carpeta de descargas si no existe
        if (!CARPETA_DESCARGAS.exists()) {
            CARPETA_DESCARGAS.mkdirs();
        }

        try (
                Socket socket = new Socket(HOST, PUERTO);
                DataInputStream entrada = new DataInputStream(socket.getInputStream());
                DataOutputStream salida = new DataOutputStream(socket.getOutputStream());
                Scanner sc = new Scanner(System.in)
        ) {
            System.out.println("Conectado al servidor de descargas.");
            System.out.println("Comandos: LIST, GET#<nombre_fichero>, SALIR");

            // 2. Bucle de comandos sobre la misma conexión TCP
            while (true) {
                System.out.print("\nComando: ");
                String comando = sc.nextLine().trim();

                if (comando.isEmpty()) {
                    continue;
                }

                // Enviar el comando al servidor
                salida.writeUTF(comando);
                salida.flush();

                // Leer la respuesta o cabecera del servidor
                String respuesta = entrada.readUTF();

                if (respuesta.equals("FIN")) {
                    System.out.println("Servidor: " + respuesta);
                    break;
                } else if (respuesta.startsWith("FILE#")) {
                    // Si comienza transferencia, leer exactamente los bytes indicados
                    recibirFichero(respuesta, entrada);
                } else {
                    System.out.println("Servidor: " + respuesta);
                }
            }
        } catch (IOException e) {
            System.err.println("Error en el cliente: " + e.getMessage());
        }
    }

    private static void recibirFichero(String cabecera, DataInputStream entrada) throws IOException {
        // 1. Extraer nombre y tamaño total de la cabecera FILE#nombre#tamaño
        String[] partes = cabecera.split("#");
        String nombre = new File(partes[1]).getName();
        long tamano = Long.parseLong(partes[2]);
        long recibidos = 0;

        // 2. Recibir bloques hasta completar el tamaño exacto del fichero
        File destino = new File(CARPETA_DESCARGAS, nombre);
        try (FileOutputStream fos = new FileOutputStream(destino)) {
            byte[] buffer = new byte[4096];
            while (recibidos < tamano) {
                int leidos = entrada.read(buffer, 0, (int) Math.min(buffer.length, tamano - recibidos));
                if (leidos == -1) {
                    break;
                }
                fos.write(buffer, 0, leidos);
                recibidos += leidos;
            }
        }

        System.out.println("Fichero descargado en " + destino.getPath() + " (" + recibidos + " bytes)");
    }
}
