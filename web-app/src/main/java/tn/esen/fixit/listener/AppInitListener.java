package tn.esen.fixit.listener;

import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tn.esen.fixit.util.JpaUtil;

/** Préchauffe JPA au démarrage : la première connexion n'attend plus l'ouverture de la base. */
@WebListener
public class AppInitListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try (EntityManager em = JpaUtil.em()) {
            em.createQuery("SELECT COUNT(u) FROM Utilisateur u", Long.class).getSingleResult();
        } catch (Exception | ExceptionInInitializerError e) {
            sce.getServletContext().log("Préchauffage JPA impossible : " + e.getMessage());
        }
    }
}