package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.util.JpaUtil;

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




}
