package UD02_Practica1;

public class Fondo {

    private final String nombre;
    private int saldo;

    public Fondo(String nombre, int saldo) {
        this.nombre = nombre;
        this.saldo = saldo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getSaldo() {
        return saldo;
    }

    // Fase 1: Metodos sin sincronizar
    /*
     * public void ingresar(int cantidad) {
     * saldo += cantidad;
     * }
     * 
     * public void retirar(int cantidad) {
     * saldo -= cantidad;
     * }
     */

    // Fase 5: Metodos con synchronized
    public synchronized void ingresar(int cantidad) {
        saldo += cantidad;
    }

    public synchronized void retirar(int cantidad) {
        saldo -= cantidad;
    }

}
