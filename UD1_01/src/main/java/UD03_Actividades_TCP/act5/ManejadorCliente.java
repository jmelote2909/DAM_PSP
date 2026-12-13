package UD03_Actividades_TCP.act5;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ManejadorCliente implements Runnable {

    private final Socket socket;
    // Referencia al recurso compartido protegido con synchronized
    private final GestorReservas gestor;

    public ManejadorCliente(Socket socket, GestorReservas gestor) {
        this.socket = socket;
        this.gestor = gestor;
    }

    @Override
    public void run() {
        try (
                Socket s = this.socket;
                BufferedReader entrada = new BufferedReader(new InputStreamReader(s.getInputStream()));
                PrintWriter salida = new PrintWriter(s.getOutputStream(), true)
        ) {
            String mensaje;
            // 1. Mantener la conexión abierta atendiendo comandos hasta recibir SALIR
            while ((mensaje = entrada.readLine()) != null) {
                mensaje = mensaje.trim();

                if (mensaje.equalsIgnoreCase("SALIR")) {
                    salida.println("FIN");
                    break;
                } else if (mensaje.equalsIgnoreCase("LISTAR")) {
                    // Consultar el estado actual de todas las plazas
                    salida.println(gestor.listar());
                } else {
                    // 2. Separar comandos con parámetro: RESERVAR#<plaza> o CANCELAR#<plaza>
                    String[] partes = mensaje.split("#", 2);
                    String comando = partes[0].toUpperCase();
                    String plaza = partes.length == 2 ? partes[1].trim().toUpperCase() : "";

                    if (comando.equals("RESERVAR") && !plaza.isEmpty()) {
                        if (!gestor.existePlaza(plaza)) {
                            salida.println("PLAZA_NO_VALIDA");
                        } else if (gestor.reservar(plaza)) {
                            salida.println("OK");
                        } else {
                            salida.println("OCUPADA");
                        }
                    } else if (comando.equals("CANCELAR") && !plaza.isEmpty()) {
                        if (!gestor.existePlaza(plaza)) {
                            salida.println("PLAZA_NO_VALIDA");
                        } else if (gestor.cancelar(plaza)) {
                            salida.println("OK");
                        } else {
                            salida.println("NO_RESERVADA");
                        }
                    } else {
                        salida.println("COMANDO_NO_VALIDO");
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error con el cliente de reservas: " + e.getMessage());
        }
    }
}
