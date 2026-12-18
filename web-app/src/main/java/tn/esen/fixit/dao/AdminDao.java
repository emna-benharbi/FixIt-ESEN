
package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.util.List;

import tn.esen.fixit.model.*;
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

    /**
     * Rechercher les utilisateurs selon leur nom et leur rôle.
     * Les deux critères sont facultatifs.
     */
    public List<Utilisateur> rechercher(String nom, Role role) {

        try (EntityManager em = JpaUtil.em()) {

            StringBuilder jpql = new StringBuilder(
                    "SELECT u FROM Utilisateur u WHERE 1=1"
            );

            if (nom != null && !nom.isBlank()) {
                jpql.append(" AND LOWER(u.nom) LIKE LOWER(:nom)");
            }

            if (role != null) {
                jpql.append(" AND TYPE(u) = :type");
            }

            jpql.append(" ORDER BY u.nom");

            var query = em.createQuery(jpql.toString(), Utilisateur.class);

            if (nom != null && !nom.isBlank()) {
                query.setParameter("nom", "%" + nom.trim() + "%");
            }

            if (role != null) {
                Class<? extends Utilisateur> type = switch (role) {
                    case ADMIN -> Admin.class;
                    case TECHNICIEN -> Technicien.class;
                    case DEMANDEUR -> Demandeur.class;
                };

                query.setParameter("type", type);
            }

            return query.getResultList();
        }
    }

    /** Consulter les utilisateurs selon leur rôle. */
    public List<Utilisateur> findByRole(Role role) {
        // 1. Vérifier le rôle
        if (role == null) {
            throw new IllegalArgumentException("Le rôle est obligatoire.");
        }

        // 2. Ouvrir l'EntityManager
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
