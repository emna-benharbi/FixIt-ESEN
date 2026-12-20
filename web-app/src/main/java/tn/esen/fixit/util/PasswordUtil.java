package tn.esen.fixit.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private static final int COST = 12;

    private PasswordUtil() {}

    public static String hash(String motDePasse) {
        return BCrypt.hashpw(motDePasse, BCrypt.gensalt(COST));
    }

    public static boolean verify(String motDePasse, String hash) {
        if (motDePasse == null || hash == null) return false;
        try {
            return BCrypt.checkpw(motDePasse, normaliser(hash));
        } catch (IllegalArgumentException e) { // hash illisible (ex. mot de passe en clair en base)
            return false;
        }
    }

    /** jBCrypt ne lit que $2a$ ; $2b$ et $2y$ (PHP, Python, Spring) sont compatibles. */
    private static String normaliser(String hash) {
        if (hash.length() > 4 && (hash.startsWith("$2b$") || hash.startsWith("$2y$"))) {
            return "$2a$" + hash.substring(4);
        }
        return hash;
    }

    /** Génère un hash pour le jeu de données : lancez cette méthode main. */
    public static void main(String[] args) {
        System.out.println(hash(args.length > 0 ? args[0] : "Esen2026!"));
    }
}