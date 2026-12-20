package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.util.JpaUtil;
import tn.esen.fixit.model.EtatUtilisateur;

public class UtilisateurDao {

    /** Rechercher un utilisateur par son identifiant (retourne null si introuvable). */
    public Utilisateur find(Long id) {
        try (EntityManager em = JpaUtil.em()) {
            return em.find(Utilisateur.class, id);
        }
    }

    /** Rechercher un utilisateur par son email, sans tenir compte des majuscules (null si introuvable). */
    public Utilisateur findByEmail(String email) {
        try (EntityManager em = JpaUtil.em()) {
            List<Utilisateur> r = em.createQuery(
                            "SELECT u FROM Utilisateur u WHERE LOWER(u.email) = LOWER(:email)", Utilisateur.class)
                    .setParameter("email", email)
                    .getResultList();
            return r.isEmpty() ? null : r.get(0);
        }
    }

    /** Ajouter un utilisateur  */
    public Utilisateur create(Utilisateur utilisateur) {
        return JpaUtil.tx(em -> {
            em.persist(utilisateur);
            return utilisateur;
        });
    }
    /** Modifier le mot de passe (hash BCrypt) d'un utilisateur. */
    public void updateMotDePasse(Long id, String hash) {
        JpaUtil.tx(em -> {
            Utilisateur u = em.find(Utilisateur.class, id);
            if (u != null) u.setMotDePasse(hash);
            return null;
        });
    }

    /** Modifier le nom et l'adresse e-mail. */
    public void updateProfil(Long id, String nom, String email) {
        JpaUtil.tx(em -> {
            Utilisateur u = em.find(Utilisateur.class, id);
            if (u != null) {
                u.setNom(nom);
                u.setEmail(email);
            }
            return null;
        });
    }

    /** Changer l'état du compte (ACTIF ou INACTIF). */
    public void updateEtat(Long id, EtatUtilisateur etat) {
        JpaUtil.tx(em -> {
            Utilisateur u = em.find(Utilisateur.class, id);
            if (u != null) u.setEtat(etat);
            return null;
        });
    }



}
