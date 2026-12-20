package tn.esen.fixit.service;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import tn.esen.fixit.dao.UtilisateurDao;
import tn.esen.fixit.model.Demandeur;
import tn.esen.fixit.model.EtatUtilisateur;
import tn.esen.fixit.model.Technicien;
import tn.esen.fixit.model.TypeEquipement;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.util.PasswordUtil;
import tn.esen.fixit.util.Validator;

public class AuthService {

    private static final String HASH_FACTICE = PasswordUtil.hash("mot-de-passe-factice-esen");
    private static final Pattern NOM = Pattern.compile("^\\p{L}[\\p{L} '.\\-]{1,79}$");

    private final UtilisateurDao utilisateurDao = new UtilisateurDao();

    public Utilisateur authentifier(String email, String motDePasse) {
        Utilisateur u = utilisateurDao.findByEmail(email);
        String hash = (u != null) ? u.getMotDePasse() : HASH_FACTICE;
        boolean ok = PasswordUtil.verify(motDePasse, hash);
        return (u != null && ok) ? u : null;
    }

    /** Seuls les comptes à l'état ACTIF peuvent se connecter. */
    public boolean estActif(Utilisateur u) {
        return u != null && u.getEtat() == EtatUtilisateur.ACTIF;
    }

    public Utilisateur chargerProfil(Long id) {
        return utilisateurDao.find(id);
    }

    /** Crée un compte DEMANDEUR ou TECHNICIEN (jamais ADMIN). La spécialité n'est lue que pour un technicien. */
    public Utilisateur inscrire(String nom, String email, String role, String specialite,
                                String motDePasse, String confirmation) throws ValidationException {
        Map<String, String> errors = new LinkedHashMap<>();
        nom = Validator.clean(nom);
        email = Validator.clean(email).toLowerCase(Locale.ROOT);

        if (!NOM.matcher(nom).matches()) {
            errors.put("nom", "Entrez votre nom complet (2 à 80 caractères, lettres uniquement).");
        }
        if (!Validator.isEmail(email)) {
            errors.put("email", "Adresse e-mail invalide.");
        } else if (utilisateurDao.findByEmail(email) != null) {
            errors.put("email", "Cette adresse e-mail est déjà utilisée.");
        }

        boolean technicien = "TECHNICIEN".equals(role);
        if (!technicien && !"DEMANDEUR".equals(role)) {
            errors.put("role", "Choisissez votre profil : demandeur ou technicien.");
        }
        TypeEquipement spec = null;
        if (technicien) {
            try {
                spec = TypeEquipement.valueOf(specialite);
            } catch (IllegalArgumentException | NullPointerException e) {
                errors.put("specialite", "Choisissez votre spécialité.");
            }
        }
        if (!Validator.isStrongPassword(motDePasse)) {
            errors.put("motDePasse", "8 à 72 caractères, avec au moins une lettre et un chiffre.");
        }
        if (motDePasse == null || !motDePasse.equals(confirmation)) {
            errors.put("confirmation", "Les deux mots de passe ne sont pas identiques.");
        }
        if (!errors.isEmpty()) throw new ValidationException(errors);

        Utilisateur u;
        if (technicien) {
            Technicien t = new Technicien();
            t.setSpecialite(spec);
            u = t;
        } else {
            u = new Demandeur();
        }
        u.setNom(nom);
        u.setEmail(email);
        u.setMotDePasse(PasswordUtil.hash(motDePasse));
        u.setEtat(EtatUtilisateur.ACTIF);
        try {
            return utilisateurDao.create(u);
        } catch (RuntimeException e) {
            throw new ValidationException(Map.of("general", "Création du compte impossible. Réessayez."));
        }
    }

    /** Modifie le nom et l'e-mail. Le mot de passe actuel est exigé seulement si l'e-mail change. */
    public Utilisateur modifierProfil(Long userId, String nom, String email, String motDePasse)
            throws ValidationException {
        Map<String, String> errors = new LinkedHashMap<>();
        nom = Validator.clean(nom);
        email = Validator.clean(email).toLowerCase(Locale.ROOT);

        Utilisateur u = utilisateurDao.find(userId);
        if (u == null) throw new ValidationException(Map.of("general", "Compte introuvable."));

        if (!NOM.matcher(nom).matches()) {
            errors.put("nom", "Entrez votre nom complet (2 à 80 caractères, lettres uniquement).");
        }
        if (!Validator.isEmail(email)) {
            errors.put("email", "Adresse e-mail invalide.");
        } else {
            Utilisateur autre = utilisateurDao.findByEmail(email);
            if (autre != null && !autre.getId().equals(userId)) {
                errors.put("email", "Cette adresse e-mail est déjà utilisée.");
            }
        }
        boolean emailChange = !email.equalsIgnoreCase(u.getEmail());
        if (emailChange && !errors.containsKey("email")
                && !PasswordUtil.verify(motDePasse, u.getMotDePasse())) {
            errors.put("motDePasse", "Mot de passe incorrect : il est demandé pour changer l'adresse e-mail.");
        }
        if (!errors.isEmpty()) throw new ValidationException(errors);

        utilisateurDao.updateProfil(userId, nom, email);
        return utilisateurDao.find(userId);
    }

    public void changerMotDePasse(Long userId, String ancien, String nouveau, String confirmation)
            throws ValidationException {
        Map<String, String> errors = new LinkedHashMap<>();
        Utilisateur u = utilisateurDao.find(userId);
        if (u == null || !PasswordUtil.verify(ancien, u.getMotDePasse())) {
            errors.put("ancien", "Le mot de passe actuel est incorrect.");
        }
        if (!Validator.isStrongPassword(nouveau)) {
            errors.put("nouveau", "8 à 72 caractères, avec au moins une lettre et un chiffre.");
        }
        if (nouveau == null || !nouveau.equals(confirmation)) {
            errors.put("confirmation", "Les deux mots de passe ne sont pas identiques.");
        }
        if (!errors.isEmpty()) throw new ValidationException(errors);

        utilisateurDao.updateMotDePasse(userId, PasswordUtil.hash(nouveau));
    }

    /** Désactive le compte après vérification du mot de passe. */
    public void desactiver(Long userId, String motDePasse) throws ValidationException {
        Utilisateur u = utilisateurDao.find(userId);
        if (u == null || !PasswordUtil.verify(motDePasse, u.getMotDePasse())) {
            throw new ValidationException(Map.of("desactivation", "Mot de passe incorrect."));
        }
        utilisateurDao.updateEtat(userId, EtatUtilisateur.INACTIF);
    }
}