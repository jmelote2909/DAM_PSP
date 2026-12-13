package UD03_Actividades_TCP.act2;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.net.Socket;

public class ManejadorCliente implements Runnable {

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
            // 1. Bucle persistente para atender múltiples comandos en la misma conexión
            while (true) {
                String comando = entrada.readUTF().trim();

                if (comando.equalsIgnoreCase("SALIR")) {
                    salida.writeUTF("FIN");
                    salida.flush();
                    break;
                } else if (comando.equalsIgnoreCase("LIST")) {
                    salida.writeUTF(listarFicheros());
                    salida.flush();
                } else if (comando.toUpperCase().startsWith("GET#")) {
                    // Extraer solo el nombre del fichero evitando rutas relativas maliciosas
                    String[] partes = comando.split("#", 2);
                    String nombre = partes.length == 2 ? new File(partes[1].trim()).getName() : "";
                    enviarFichero(nombre, salida);
                } else {
                    salida.writeUTF("ERROR#COMANDO_NO_VALIDO");
                    salida.flush();
                }
            }
        } catch (IOException e) {
            System.err.println("Conexión finalizada con el cliente: " + e.getMessage());
        }
    }

    private String listarFicheros() {
        // 1. Obtener los ficheros de la carpeta compartida
        File[] archivos = Servidor.CARPETA_FICHEROS.listFiles();
        if (archivos == null || archivos.length == 0) {
            return "FILES#VACIO";
        }

        // 2. Construir la respuesta con el formato FILES#fichero1#fichero2...
        StringBuilder sb = new StringBuilder("FILES");
        for (File f : archivos) {
            if (f.isFile()) {
                sb.append("#").append(f.getName());
            }
        }
        return sb.toString();
    }

    private void enviarFichero(String nombre, DataOutputStream salida) throws IOException {
        // 1. Comprobar que el fichero existe antes de iniciar la transferencia
        if (nombre.isEmpty()) {
            salida.writeUTF("NOT_FOUND");
            salida.flush();
            return;
        }

        File fichero = new File(Servidor.CARPETA_FICHEROS, nombre);
        if (!fichero.exists() || !fichero.isFile()) {
            salida.writeUTF("NOT_FOUND");
            salida.flush();
            return;
        }

        // 2. Enviar cabecera FILE#nombre#tamaño para que el cliente sepa cuántos bytes leer
        salida.writeUTF("FILE#" + fichero.getName() + "#" + fichero.length());
        salida.flush();

        // 3. Enviar el contenido del fichero por bloques de 4096 bytes
        try (FileInputStream fis = new FileInputStream(fichero)) {
            byte[] buffer = new byte[4096];
            int leidos;
            while ((leidos = fis.read(buffer)) != -1) {
                salida.write(buffer, 0, leidos);
            }
            salida.flush();
        }
    }
}
