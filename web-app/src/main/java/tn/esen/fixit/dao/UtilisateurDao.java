package tn.esen.fixit.dao;

import jakarta.persistence.EntityManager;
import java.util.List;
import tn.esen.fixit.model.Role;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.util.JpaUtil;

public class UtilisateurDao {
    /** Consulter tous les utilisateurs (par ordre alphabétique). */
    public List<Utilisateur> findAll() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT u FROM Utilisateur u ORDER BY u.nom", Utilisateur.class).getResultList();
        }
    }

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

    /** Consulter les utilisateurs selon leur rôle. */
    public List<Utilisateur> findByRole(Role role) {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT u FROM Utilisateur u WHERE u.role = :r ORDER BY u.nom", Utilisateur.class)
                    .setParameter("r", role)
                    .getResultList();
        }
    }

    /** Ajouter un utilisateur (le mot de passe doit déjà être haché avec BCrypt). */
    public Utilisateur create(Utilisateur utilisateur) {
        return JpaUtil.tx(em -> {
            em.persist(utilisateur);
            return utilisateur;
        });
    }

    /** Modifier un utilisateur. */
    public void update(Utilisateur utilisateur) {
        JpaUtil.tx(em -> {
            em.merge(utilisateur);
            return null;
        });
    }

    /** Supprimer un utilisateur (échoue s'il est référencé par des tickets, interventions ou commentaires). */
    public void delete(Long id) {
        JpaUtil.tx(em -> {
            Utilisateur u = em.find(Utilisateur.class, id);
            if (u != null) em.remove(u);
            return null;
        });
    }

    /** Compter les utilisateurs. */
    public long count() {
        try (EntityManager em = JpaUtil.em()) {
            return em.createQuery("SELECT COUNT(u) FROM Utilisateur u", Long.class).getSingleResult();
        }
    }
}
