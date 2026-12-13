package UD03_Actividades_TCP.act1;

import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {
    private static final int PUERTO = 5001;
    private static final File CARPETA_RECEPCION = new File("recibidos");

    public static void main(String[] args) {
        // Creamos la carpeta una sola vez al arrancar el servidor
        if (!CARPETA_RECEPCION.exists()) {
            CARPETA_RECEPCION.mkdirs();
        }

        try (ServerSocket servidor = new ServerSocket(PUERTO)) {
            System.out.println("Servidor escuchando en el puerto " + PUERTO + "...");

            // Bucle infinito para aceptar múltiples clientes
            while (true) {
                Socket socketCliente = servidor.accept();
                System.out.println("Cliente conectado: " + socketCliente.getInetAddress());
                new Thread(new ManejadorCliente(socketCliente)).start();
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }

    private static class ManejadorCliente implements Runnable {
        private final Socket socket;

        public ManejadorCliente(Socket socket) {
            this.socket = socket;
        }

        @Override
        public void run() {
            try (
                    Socket s = this.socket;
                    DataInputStream entrada = new DataInputStream(s.getInputStream());
                    DataOutputStream salida = new DataOutputStream(s.getOutputStream())
            ) {
                // Leer cabecera: FILE#nombre#tamaño
                String mensaje = entrada.readUTF();
                String[] partes = mensaje.split("#");

                if (partes.length != 3 || !partes[0].equals("FILE")) {
                    salida.writeUTF("ERROR");
                    return;
                }

                String nombre = new File(partes[1]).getName();
                long tamano = Long.parseLong(partes[2]);
                long recibidos = 0;

                try (FileOutputStream fichero = new FileOutputStream(new File(CARPETA_RECEPCION, nombre))) {
                    byte[] buffer = new byte[4096];
                    while (recibidos < tamano) {
                        int leidos = entrada.read(buffer, 0, (int) Math.min(buffer.length, tamano - recibidos));
                        if (leidos == -1) {
                            break;
                        }
                        fichero.write(buffer, 0, leidos);
                        recibidos += leidos;
                    }
                }

                if (recibidos == tamano) {
                    salida.writeUTF("OK");
                } else {
                    salida.writeUTF("ERROR");
                }
                salida.flush();

            } catch (IOException | NumberFormatException e) {
                System.err.println("Error con el cliente: " + e.getMessage());
            }
        }
    }
}