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

public class UtilisateurService {

    private final UtilisateurDao utilisateurDao;
    private final AdminDao adminDao;

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[A-Z0-9._%+-]+@[A-Z0-9.-]+\\.[A-Z]{2,}$",
                    Pattern.CASE_INSENSITIVE
            );

    public UtilisateurService() {
        this.utilisateurDao = new UtilisateurDao();
        this.adminDao = new AdminDao();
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


    /**
     * Activer ou désactiver un compte.
     */
    public void updateEtat(Long id, EtatUtilisateur etat) {

        // Vérifier l'existence du compte
        getById(id);

        if (etat == null) {
            throw new ValidationException(
                    "etat",
                    "L'état du compte est obligatoire."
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
     * Accorder l'accès à l'administration à un demandeur.
     */
    public void accorderAccesAdmin(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException("Identifiant invalide.");
        }

        Utilisateur utilisateur = getById(id);

        if (utilisateur.getRole() != Role.DEMANDEUR) {
            throw new IllegalArgumentException(
                    "Seuls les demandeurs peuvent recevoir cet accès."
            );
        }

        if (utilisateur.isAdmin()) {
            throw new IllegalArgumentException(
                    "Cet utilisateur possède déjà l'accès administrateur."
            );
        }

        utilisateurDao.updateAdminAccess(id, true);
    }
    /**
     * Compter tous les utilisateurs.
     */
    public long count() {
        return adminDao.count();
    }
}
