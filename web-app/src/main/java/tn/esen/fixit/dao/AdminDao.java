
package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import tn.esen.fixit.model.Role;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.util.JpaUtil;

public class AdminDao {

    /** Consulter tous les utilisateurs par ordre alphabétique. */
    public List<Utilisateur> findAll() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT u FROM Utilisateur u ORDER BY u.nom",
                    Utilisateur.class
            ).getResultList();
        }
    }

    /** Consulter les utilisateurs selon leur rôle. */
    public List<Utilisateur> findByRole(Role role) {
        try (EntityManager em = JpaUtil.em()) {

            String jpql = switch (role) {
                case ADMIN -> "SELECT u FROM Admin u ORDER BY u.nom";
                case TECHNICIEN -> "SELECT u FROM Technicien u ORDER BY u.nom";
                case DEMANDEUR -> "SELECT u FROM Demandeur u ORDER BY u.nom";
            };

            return em.createQuery(jpql, Utilisateur.class).getResultList();
        }
    }

    /** Supprimer un utilisateur. */
    public void delete(Long id) {
        JpaUtil.tx(em -> {
            Utilisateur u = em.find(Utilisateur.class, id);
            if (u != null) {
                em.remove(u);
            }
            return null;
        });
    }

    /** Compter les utilisateurs. */
    public long count() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery(
                    "SELECT COUNT(u) FROM Utilisateur u",
                    Long.class
            ).getSingleResult();
        }
    }
}
