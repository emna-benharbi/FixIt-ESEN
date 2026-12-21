package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import tn.esen.fixit.model.Technicien;
import tn.esen.fixit.model.EtatUtilisateur;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.util.JpaUtil;

public class UtilisateurDao {

    /**
     * Rechercher un utilisateur par son identifiant.
     * Retourne null si introuvable.
     */
    public Utilisateur find(Long id) {
        try (EntityManager em = JpaUtil.em()) {
            return em.find(Utilisateur.class, id);
        }
    }

    /**
     * Rechercher un utilisateur par email,
     * sans tenir compte des majuscules.
     */
    public Utilisateur findByEmail(String email) {
        try (EntityManager em = JpaUtil.em()) {
            List<Utilisateur> resultats = em.createQuery(
                            "SELECT u FROM Utilisateur u " +
                                    "WHERE LOWER(u.email) = LOWER(:email)",
                            Utilisateur.class
                    )
                    .setParameter("email", email)
                    .getResultList();

            return resultats.isEmpty() ? null : resultats.get(0);
        }
    }

    /**
     * Ajouter un utilisateur.
     */
    public Utilisateur create(Utilisateur utilisateur) {
        return JpaUtil.tx(em -> {
            em.persist(utilisateur);
            return utilisateur;
        });
    }

    /**
     * Modifier les informations d'un utilisateur.
     * Le mot de passe et l'état ne sont pas modifiés ici.
     */
    public Utilisateur update(Utilisateur utilisateur) {
        return JpaUtil.tx(em -> em.merge(utilisateur));
    }

    /**
     * Modifier l'état d'un compte.
     */
    public void updateEtat(Long id, EtatUtilisateur etat) {
        JpaUtil.tx(em -> {
            Utilisateur utilisateur = em.find(Utilisateur.class, id);

            if (utilisateur == null) {
                throw new IllegalArgumentException(
                        "Utilisateur introuvable."
                );
            }

            utilisateur.setEtat(etat);
            return null;
        });
    }
    /**
     * Récupérer uniquement les techniciens actifs.
     */
    public List<Technicien> findTechniciensActifs() {
        try (EntityManager em = JpaUtil.em()) {

            return em.createQuery(
                            "SELECT t FROM Technicien t " +
                                    "WHERE t.etat = :etat " +
                                    "ORDER BY t.nom ASC",
                            Technicien.class
                    )
                    .setParameter("etat", EtatUtilisateur.ACTIF)
                    .getResultList();
        }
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
    /** Modifier le mot de passe (hash BCrypt) d'un utilisateur. */
    public void updateMotDePasse(Long id, String hash) {
        JpaUtil.tx(em -> {
            Utilisateur u = em.find(Utilisateur.class, id);
            if (u != null) u.setMotDePasse(hash);
            return null;
        });
    }

}
