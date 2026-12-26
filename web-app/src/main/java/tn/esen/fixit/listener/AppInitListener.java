package tn.esen.fixit.listener;

import jakarta.persistence.EntityManager;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import tn.esen.fixit.util.JpaUtil;
import tn.esen.fixit.service.NotificationScheduler;
/** Préchauffe JPA au démarrage : la première connexion n'attend plus l'ouverture de la base. */
@WebListener
public class AppInitListener implements ServletContextListener {
    private NotificationScheduler notificationScheduler;
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        try (EntityManager em = JpaUtil.em()) {
            em.createQuery("SELECT COUNT(u) FROM Utilisateur u", Long.class)
                    .getSingleResult();
        } catch (Exception | ExceptionInInitializerError e) {
            sce.getServletContext().log(
                    "Préchauffage JPA impossible : " + e.getMessage(), e
            );
            return;
        }

        sce.getServletContext().log("Préchauffage JPA réussi.");

        notificationScheduler = new NotificationScheduler();
        notificationScheduler.demarrer();

        sce.getServletContext().log("Planificateur des notifications démarré.");
    }
    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (notificationScheduler != null) {
            notificationScheduler.arreter();

            if (!notificationScheduler.estArrete()) {
                sce.getServletContext().log(
                        "Le planificateur ne s'est pas arrêté à temps."
                );
                return;
            }

            sce.getServletContext().log(
                    "Planificateur des notifications arrêté."
            );
        }

        JpaUtil.close();
    }
}