package rubrica.logica;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hash delle password con PBKDF2 e salt casuale.
 * Formato salvato nel database: iterazioni:salt:hash (salt e hash in Base64).
 */
public class Password {

    private static final int ITERAZIONI = 600_000;

    private Password() {
    }

    public static String calcolaHash(char[] password) {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        Base64.Encoder base64 = Base64.getEncoder();
        return ITERAZIONI + ":" + base64.encodeToString(salt)
                + ":" + base64.encodeToString(pbkdf2(password, salt, ITERAZIONI));
    }

    public static boolean verifica(char[] password, String salvata) {
        String[] parti = salvata.split(":");
        byte[] salt = Base64.getDecoder().decode(parti[1]);
        byte[] atteso = Base64.getDecoder().decode(parti[2]);
        return MessageDigest.isEqual(atteso, pbkdf2(password, salt, Integer.parseInt(parti[0])));
    }

    private static byte[] pbkdf2(char[] password, byte[] salt, int iterazioni) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password, salt, iterazioni, 256);
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Stampa l'hash di una password, da usare per aggiungere un utente alla tabella "utenti". */
    public static void main(String[] args) {
        if (args.length != 1) {
            System.err.println("Uso: java -cp Rubrica.jar rubrica.logica.Password <password>");
            System.exit(1);
        }
        System.out.println(calcolaHash(args[0].toCharArray()));
    }
}
