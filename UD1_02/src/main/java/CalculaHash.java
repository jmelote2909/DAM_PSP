import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class CalculaHash {
    static void main(String[] args) {

        if (args.length > 0) {
            String hash;
            try {
                hash = sha256(args[0]);
            }catch (Exception e){
                hash = "";
            }
            System.out.println(hash);
        }

        System.out.println(args.length);
        System.out.println(args[0]);

    }

    /**
     * Funcion que calcula el hash de una cada dada
     * @param data
     * @return
     * @throws NoSuchAlgorithmException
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
