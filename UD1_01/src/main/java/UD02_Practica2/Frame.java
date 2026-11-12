package UD02_Practica2;

/**
 * Representa un fragmento del vídeo transmitido por la red.
 * Almacena el número correlativo del frame y el hilo que lo descargó.
 */
public class Frame {

    private final int numero;
    private final String descargador;

    /**
     * Constructor del Frame.
     * @param numero Número secuencial del fragmento (1, 2, 3...)
     * @param descargador Nombre del hilo descargador que obtuvo este fragmento
     */
    public Frame(int numero, String descargador) {
        this.numero = numero;
        this.descargador = descargador;
    }

    public int getNumero() {
        return numero;
    }

    public String getDescargador() {
        return descargador;
    }

    @Override
    public String toString() {
        return "Frame " + numero + " [" + descargador + "]";
    }

}

