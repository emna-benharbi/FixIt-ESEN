import org.mindrot.jbcrypt.BCrypt;

public class PasswordHasher {

    public static void main(String[] args) {

        String motDePasse = "MonMotDePasse123";

        // Hachage du mot de passe
        String hash = BCrypt.hashpw(motDePasse, BCrypt.gensalt(12));

        System.out.println("Mot de passe haché : " + hash);

        // Vérification
        boolean valide = BCrypt.checkpw(motDePasse, hash);

        System.out.println("Mot de passe valide : " + valide);
    }
}
