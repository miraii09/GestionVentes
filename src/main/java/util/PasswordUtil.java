package util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Hachage des mots de passe : SHA-256 avec sel aléatoire (décision D9), via java.security.MessageDigest.
 * Format stocké dans UTILISATEUR.mot_de_passe : base64(sel) + ":" + base64(SHA-256(sel + motDePasse)).
 * Le mot de passe en clair n'est JAMAIS stocké ni journalisé.
 */
public final class PasswordUtil {

    private static final int TAILLE_SEL = 16;
    private static final SecureRandom ALEA = new SecureRandom();

    private PasswordUtil() {
    }

    /** Retourne la valeur à stocker en base pour ce mot de passe (nouveau sel à chaque appel). */
    public static String hasher(String motDePasse) {
        byte[] sel = new byte[TAILLE_SEL];
        ALEA.nextBytes(sel);
        byte[] hash = sha256(sel, motDePasse);
        return Base64.getEncoder().encodeToString(sel) + ":" + Base64.getEncoder().encodeToString(hash);
    }

    /** Vérifie un mot de passe saisi par rapport à la valeur stockée en base. */
    public static boolean verifier(String motDePasse, String valeurStockee) {
        if (motDePasse == null || valeurStockee == null) {
            return false;
        }
        String[] parties = valeurStockee.split(":");
        if (parties.length != 2) {
            return false;
        }
        try {
            byte[] sel = Base64.getDecoder().decode(parties[0]);
            byte[] attendu = Base64.getDecoder().decode(parties[1]);
            // MessageDigest.isEqual : comparaison à temps constant
            return MessageDigest.isEqual(attendu, sha256(sel, motDePasse));
        } catch (IllegalArgumentException e) {
            return false;
        }
    }

    private static byte[] sha256(byte[] sel, String motDePasse) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(sel);
            md.update(motDePasse.getBytes(StandardCharsets.UTF_8));
            return md.digest();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponible", e);
        }
    }
}
