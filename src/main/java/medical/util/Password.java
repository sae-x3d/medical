package medical.util;

import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

/**
 * Hachage des mots de passe en PBKDF2-HMAC-SHA256 avec sel aleatoire.
 * Aucune dependance externe.
 */
public final class Password {

    private static final int ITERATIONS = 120_000;
    private static final int LONGUEUR_CLE = 256;
    private static final int TAILLE_SEL = 16;
    private static final SecureRandom ALEATOIRE = new SecureRandom();

    private Password() {
    }

    public static String hacher(String motDePasse) {
        byte[] sel = new byte[TAILLE_SEL];
        ALEATOIRE.nextBytes(sel);
        byte[] hache = deriver(motDePasse, sel, ITERATIONS);

        return ITERATIONS
                + ":" + Base64.getEncoder().encodeToString(sel)
                + ":" + Base64.getEncoder().encodeToString(hache);
    }

    public static boolean verifier(String motDePasse, String stocke) {
        if (motDePasse == null || stocke == null) {
            return false;
        }

        String[] parties = stocke.split(":");
        if (parties.length != 3) {
            return false;
        }

        try {
            int iterations = Integer.parseInt(parties[0]);
            byte[] sel = Base64.getDecoder().decode(parties[1]);
            byte[] attendu = Base64.getDecoder().decode(parties[2]);
            byte[] obtenu = deriver(motDePasse, sel, iterations);
            return MessageDigest.isEqual(attendu, obtenu);
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static byte[] deriver(String motDePasse, byte[] sel, int iterations) {
        PBEKeySpec specification = new PBEKeySpec(motDePasse.toCharArray(), sel, iterations, LONGUEUR_CLE);
        try {
            SecretKeyFactory fabrique = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return fabrique.generateSecret(specification).getEncoded();
        } catch (Exception e) {
            throw new IllegalStateException("Hachage du mot de passe impossible.", e);
        } finally {
            specification.clearPassword();
        }
    }
}
