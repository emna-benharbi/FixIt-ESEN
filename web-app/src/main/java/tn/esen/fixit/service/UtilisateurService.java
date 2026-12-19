package tn.esen.fixit.service;

import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

import org.mindrot.jbcrypt.BCrypt;

import tn.esen.fixit.dao.AdminDao;
import tn.esen.fixit.dao.UtilisateurDao;

import tn.esen.fixit.model.Admin;
import tn.esen.fixit.model.Demandeur;
import tn.esen.fixit.model.EtatUtilisateur;
import tn.esen.fixit.model.Role;
import tn.esen.fixit.model.Technicien;
import tn.esen.fixit.model.TypeEquipement;
import tn.esen.fixit.model.Utilisateur;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.time.LocalDateTime;

import tn.esen.fixit.dao.InvitationAdminDao;
import tn.esen.fixit.model.InvitationAdmin;
public class UtilisateurService {

    private final UtilisateurDao utilisateurDao;
    private final AdminDao adminDao;
    private final InvitationAdminDao invitationAdminDao;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
                    Pattern.CASE_INSENSITIVE
            );

    public UtilisateurService() {
        this.utilisateurDao = new UtilisateurDao();
        this.adminDao = new AdminDao();
        this.invitationAdminDao = new InvitationAdminDao();
    }

    /**
     * Consulter tous les utilisateurs.
     */
    public List<Utilisateur> getAll() {
        return adminDao.findAll();
    }

    /**
     * Rechercher un utilisateur par son identifiant.
     */
    public Utilisateur getById(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant utilisateur invalide."
            );
        }

        Utilisateur utilisateur = utilisateurDao.find(id);

        if (utilisateur == null) {
            throw new IllegalArgumentException(
                    "Utilisateur introuvable."
            );
        }

        return utilisateur;
    }

    /**
     * Rechercher un utilisateur par email.
     */
    public Utilisateur getByEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new ValidationException(
                    "email",
                    "L'adresse email est obligatoire."
            );
        }

        String emailNormalise = email.trim().toLowerCase(Locale.ROOT);

        return utilisateurDao.findByEmail(emailNormalise);
    }

    /**
     * Consulter les utilisateurs selon leur rôle.
     */
    public List<Utilisateur> getByRole(Role role) {

        if (role == null) {
            throw new IllegalArgumentException(
                    "Le rôle est obligatoire."
            );
        }

        return adminDao.findByRole(role);
    }

    /**
     * Créer un utilisateur.
     */
    public Utilisateur create(
            String nom,
            String email,
            String motDePasse,
            Role role,
            TypeEquipement specialite) {

        nom = validerNom(nom);
        email = validerEmail(email);

        // Vérification de l'unicité de l'email
        if (utilisateurDao.findByEmail(email) != null) {
            throw new ValidationException(
                    "email",
                    "Cette adresse email est déjà utilisée."
            );
        }

        // Validation du mot de passe
        if (motDePasse == null || motDePasse.isBlank()) {
            throw new ValidationException(
                    "motDePasse",
                    "Le mot de passe est obligatoire."
            );
        }

        if (motDePasse.length() < 8) {
            throw new ValidationException(
                    "motDePasse",
                    "Le mot de passe doit contenir au moins 8 caractères."
            );
        }

        if (motDePasse.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > 72) {
            throw new ValidationException(
                    "motDePasse",
                    "Le mot de passe dépasse la limite acceptée par BCrypt."
            );
        }

        if (role == null) {
            throw new ValidationException(
                    "role",
                    "Le rôle est obligatoire."
            );
        }

        Utilisateur utilisateur;

        switch (role) {

            case ADMIN:
                if (specialite != null) {
                    throw new ValidationException(
                            "specialite",
                            "Un administrateur ne possède pas de spécialité."
                    );
                }
                utilisateur = new Admin();
                break;

            case DEMANDEUR:
                if (specialite != null) {
                    throw new ValidationException(
                            "specialite",
                            "Un demandeur ne possède pas de spécialité."
                    );
                }
                utilisateur = new Demandeur();
                break;

            case TECHNICIEN:
                if (specialite == null) {
                    throw new ValidationException(
                            "specialite",
                            "La spécialité du technicien est obligatoire."
                    );
                }

                Technicien technicien = new Technicien();
                technicien.setSpecialite(specialite);
                utilisateur = technicien;
                break;

            default:
                throw new ValidationException(
                        "role",
                        "Rôle invalide."
                );
        }

        utilisateur.setNom(nom);
        utilisateur.setEmail(email);

        // Hachage du mot de passe
        String hash = BCrypt.hashpw(
                motDePasse,
                BCrypt.gensalt(12)
        );

        utilisateur.setMotDePasse(hash);
        utilisateur.setEtat(EtatUtilisateur.ACTIF);

        return utilisateurDao.create(utilisateur);
    }


    /**
     * Modifier les informations d'un utilisateur.
     * Le rôle, le mot de passe et l'état sont conservés.
     */
    public Utilisateur update(
            Long id,
            String nom,
            String email,
            String specialiteValeur) {

        Utilisateur utilisateur = getById(id);

        nom = validerNom(nom);
        email = validerEmail(email);

        // Vérifier si l'email appartient à un autre utilisateur
        Utilisateur existant = utilisateurDao.findByEmail(email);

        if (existant != null && !existant.getId().equals(id)) {
            throw new ValidationException(
                    "email",
                    "Cette adresse email est déjà utilisée."
            );
        }

        // Vérifier et convertir la spécialité selon le rôle
        if (utilisateur instanceof Technicien) {

            if (specialiteValeur == null || specialiteValeur.isBlank()) {
                throw new ValidationException(
                        "specialite",
                        "La spécialité du technicien est obligatoire."
                );
            }

            TypeEquipement specialite;

            try {
                specialite = TypeEquipement.valueOf(specialiteValeur.trim());
            } catch (IllegalArgumentException e) {
                throw new ValidationException(
                        "specialite",
                        "La spécialité sélectionnée est invalide."
                );
            }

            ((Technicien) utilisateur).setSpecialite(specialite);

        } else if (specialiteValeur != null && !specialiteValeur.isBlank()) {

            throw new ValidationException(
                    "specialite",
                    "Seul un technicien possède une spécialité."
            );
        }

        utilisateur.setNom(nom);
        utilisateur.setEmail(email);

        return utilisateurDao.update(utilisateur);
    }

    /**
     * Rechercher les utilisateurs selon leur nom et leur rôle.
     */
    public List<Utilisateur> rechercher(String nom, String roleValeur) {

        // Normaliser le nom saisi
        if (nom != null) {
            nom = nom.trim();

            if (nom.length() > 100) {
                throw new ValidationException(
                        "nom",
                        "La recherche ne doit pas dépasser 100 caractères."
                );
            }

            if (nom.isBlank()) {
                nom = null;
            }
        }

        // Convertir et valider le rôle
        Role role = null;

        if (roleValeur != null
                && !roleValeur.isBlank()
                && !"TOUS".equals(roleValeur)) {

            try {
                role = Role.valueOf(roleValeur.trim().toUpperCase(Locale.ROOT));
            } catch (IllegalArgumentException e) {
                throw new ValidationException(
                        "role",
                        "Le rôle sélectionné est invalide."
                );
            }
        }

        return adminDao.rechercher(nom, role);
    }


    public void updateEtat(Long id, EtatUtilisateur etat) {

        // Vérifier l'existence du compte.
        Utilisateur utilisateur = getById(id);

        if (etat == null) {
            throw new ValidationException(
                    "etat",
                    "L'état du compte est obligatoire."
            );
        }

        // Un administrateur inactif doit obligatoirement
        // passer par le lien d'invitation.
        if (utilisateur instanceof Admin
                && utilisateur.getEtat() == EtatUtilisateur.INACTIF
                && etat == EtatUtilisateur.ACTIF) {

            throw new ValidationException(
                    "etat",
                    "Un administrateur inactif doit activer son compte avec son invitation."
            );
        }

        utilisateurDao.updateEtat(id, etat);
    }

    /**
     * Valider et normaliser le nom.
     */
    private String validerNom(String nom) {

        if (nom == null || nom.isBlank()) {
            throw new ValidationException(
                    "nom",
                    "Le nom est obligatoire."
            );
        }

        nom = nom.trim();

        if (nom.length() > 100) {
            throw new ValidationException(
                    "nom",
                    "Le nom ne doit pas dépasser 100 caractères."
            );
        }

        return nom;
    }

    /**
     * Valider et normaliser l'email.
     */
    private String validerEmail(String email) {

        if (email == null || email.isBlank()) {
            throw new ValidationException(
                    "email",
                    "L'adresse email est obligatoire."
            );
        }

        email = email.trim().toLowerCase(Locale.ROOT);

        if (email.length() > 150 ||
                !EMAIL_PATTERN.matcher(email).matches()) {

            throw new ValidationException(
                    "email",
                    "L'adresse email est invalide."
            );
        }

        return email;
    }

    /**
     * Compter tous les utilisateurs.
     */
    public long count() {
        return adminDao.count();
    }

    /**
     * Créer un compte administrateur inactif
     * et générer son invitation.
     *
     * Retourne le token en clair pour permettre
     * au service email d'envoyer le lien.
     */
    public String creerAdminAvecInvitation(String nom, String email) {

        nom = validerNom(nom);
        email = validerEmail(email);

        if (utilisateurDao.findByEmail(email) != null) {
            throw new ValidationException(
                    "email",
                    "Cette adresse email est déjà utilisée."
            );
        }

        // Générer un token sécurisé de 256 bits.
        byte[] aleatoire = new byte[32];
        SECURE_RANDOM.nextBytes(aleatoire);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(aleatoire);

        String tokenHash = calculerHashToken(token);

        // Mot de passe provisoire aléatoire, jamais communiqué.
        byte[] provisoire = new byte[32];
        SECURE_RANDOM.nextBytes(provisoire);

        String motDePasseProvisoire = Base64.getEncoder()
                .encodeToString(provisoire);

        Admin admin = new Admin();
        admin.setNom(nom);
        admin.setEmail(email);
        admin.setMotDePasse(
                BCrypt.hashpw(motDePasseProvisoire, BCrypt.gensalt(12))
        );
        admin.setEtat(EtatUtilisateur.INACTIF);

        InvitationAdmin invitation = new InvitationAdmin();
        invitation.setTokenHash(tokenHash);
        LocalDateTime maintenant = LocalDateTime.now();

        invitation.setDateCreation(maintenant);
        invitation.setDateExpiration(maintenant.plusMinutes(20));

        // Création atomique via le DAO.
        invitationAdminDao.createAdminWithInvitation(
                admin,
                invitation
        );

        return token;
    }

    /**
     * Définir le mot de passe et activer le compte
     * après validation de l'invitation.
     */
    public boolean definirMotDePasseAvecInvitation(
            String token,
            String motDePasse,
            String confirmation) {

        if (token == null || token.length() != 43) {
            return false;
        }

        if (motDePasse == null || motDePasse.isBlank()) {
            throw new ValidationException(
                    "motDePasse",
                    "Le mot de passe est obligatoire."
            );
        }

        if (motDePasse.length() < 8) {
            throw new ValidationException(
                    "motDePasse",
                    "Le mot de passe doit contenir au moins 8 caractères."
            );
        }

        if (motDePasse.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new ValidationException(
                    "motDePasse",
                    "Le mot de passe dépasse la limite acceptée par BCrypt."
            );
        }

        if (confirmation == null || !motDePasse.equals(confirmation)) {
            throw new ValidationException(
                    "confirmation",
                    "Les mots de passe ne correspondent pas."
            );
        }

        String tokenHash = calculerHashToken(token);

        String hashMotDePasse = BCrypt.hashpw(
                motDePasse,
                BCrypt.gensalt(12)
        );

        return invitationAdminDao.activerCompteAvecInvitation(
                tokenHash,
                hashMotDePasse
        );
    }

    /**
     * Calculer le SHA-256 du token.
     */
    private String calculerHashToken(String token) {

        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return java.util.HexFormat.of().formatHex(hash);

        } catch (java.security.NoSuchAlgorithmException e) {
            throw new IllegalStateException(
                    "Impossible de calculer le hash du token.", e
            );
        }
    }
    public boolean invitationValide(String token) {

        if (token == null || token.length() != 43) {
            return false;
        }

        String tokenHash = calculerHashToken(token);

        return invitationAdminDao.findValidByTokenHash(tokenHash) != null;
    }
    /**
     * Générer et enregistrer une nouvelle invitation
     * pour un administrateur inactif.
     *
     * Retourne le token en clair pour l'envoi par email.
     */
    public String renvoyerInvitationAdmin(Long utilisateurId) {

        // Vérifier l'identifiant et récupérer l'utilisateur.
        Utilisateur utilisateur = getById(utilisateurId);

        // Vérifier qu'il s'agit d'un administrateur inactif.
        if (!(utilisateur instanceof Admin)
                || utilisateur.getEtat() != EtatUtilisateur.INACTIF) {
            throw new ValidationException(
                    "utilisateur",
                    "Seul un administrateur inactif peut recevoir une invitation."
            );
        }

        // Générer un nouveau token sécurisé de 256 bits.
        byte[] aleatoire = new byte[32];
        SECURE_RANDOM.nextBytes(aleatoire);

        String token = Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(aleatoire);

        // Enregistrer uniquement le hash du token.
        String tokenHash = calculerHashToken(token);

        InvitationAdmin invitation = new InvitationAdmin();
        invitation.setTokenHash(tokenHash);

        LocalDateTime maintenant = LocalDateTime.now();
        invitation.setDateCreation(maintenant);
        invitation.setDateExpiration(maintenant.plusMinutes(20));

        // Remplacer les anciennes invitations dans une transaction.
        invitationAdminDao.remplacerInvitation(
                utilisateurId,
                invitation
        );

        return token;
    }
}
