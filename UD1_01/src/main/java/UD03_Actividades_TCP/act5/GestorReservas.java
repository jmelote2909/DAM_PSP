package UD03_Actividades_TCP.act5;

import java.util.ArrayList;

public class GestorReservas {

    // Lista compartida con los identificadores de las plazas actualmente ocupadas
    private final ArrayList<String> plazasReservadas;

    public GestorReservas() {
        this.plazasReservadas = new ArrayList<>();
    }

    // Comprueba si el identificador corresponde a una plaza válida (A1..A10)
    public boolean existePlaza(String plaza) {
        for (int i = 1; i <= 10; i++) {
            if (("A" + i).equalsIgnoreCase(plaza)) {
                return true;
            }
        }
        return false;
    }

    // Operación atómica synchronized: comprueba si está libre y la reserva evitando condiciones de carrera
    public synchronized boolean reservar(String plaza) {
        String normalizada = plaza.trim().toUpperCase();
        if (!existePlaza(normalizada) || plazasReservadas.contains(normalizada)) {
            return false;
        }
        plazasReservadas.add(normalizada);
        return true;
    }

    // Elimina la reserva de una plaza de forma sincronizada
    public synchronized boolean cancelar(String plaza) {
        String normalizada = plaza.trim().toUpperCase();
        return plazasReservadas.remove(normalizada);
    }

    // Devuelve en una sola línea el estado (Libre/Ocupada) de las 10 plazas A1..A10
    public synchronized String listar() {
        StringBuilder cadena = new StringBuilder();
        for (int i = 1; i <= 10; i++) {
            String plaza = "A" + i;
            if (i > 1) {
                cadena.append(" | ");
            }
            if (plazasReservadas.contains(plaza)) {
                cadena.append(plaza).append(":Ocupada");
            } else {
                cadena.append(plaza).append(":Libre");
            }
        }
        return cadena.toString();
    }
}
