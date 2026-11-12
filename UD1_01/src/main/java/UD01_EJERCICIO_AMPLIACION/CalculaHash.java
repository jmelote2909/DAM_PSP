package UD01_EJERCICIO_AMPLIACION;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class CalculaHash {

    public static void main(String[] args) {

        // 1. Validar si no se ha recibido argumento o si la cadena está vacía
        if (args.length == 0 || args[0].trim().isEmpty()) {
            System.out.println("Cadena vacía.");
            return;
        }

        String texto = args[0];

        try {
            // 2. Calcular el hash SHA-256 utilizando el método proporcionado
            String hash = sha256(texto);

            // 3. Mostrar el texto original y el hash en el formato solicitado
            System.out.println("Texto: " + texto);
            System.out.println("SHA-256: " + hash);

        } catch (NoSuchAlgorithmException e) {
            System.err.println("Error al calcular el hash: " + e.getMessage());
        }

    }

    /**
     * Función proporcionada que calcula el hash SHA-256 de una cadena dada
     * @param data Texto de entrada
     * @return Representación hexadecimal del hash SHA-256
     * @throws NoSuchAlgorithmException Si el algoritmo SHA-256 no está disponible
     */
    private static String sha256(String data) throws NoSuchAlgorithmException {
        MessageDigest md = MessageDigest.getInstance("SHA-256");
        byte[] digest = md.digest(data.getBytes());

        StringBuilder sb = new StringBuilder();
        for (byte b : digest) {
            sb.append(String.format("%02x", b));
        }

        return sb.toString();
    }

}
