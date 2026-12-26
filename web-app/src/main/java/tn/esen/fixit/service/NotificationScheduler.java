
package tn.esen.fixit.service;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import tn.esen.fixit.dao.NotificationDao;

public class NotificationScheduler {

    private final ScheduledExecutorService scheduler;
    private final NotificationDao notificationDao;

    public NotificationScheduler() {
        this.notificationDao = new NotificationDao();
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
    }

    public void demarrer() {

        scheduler.scheduleAtFixedRate(() -> {
            try {
                int nombre = notificationDao.creerNotificationsAutomatiques();

                if (nombre > 0) {
                    System.out.println(
                            nombre + " notification(s) administrateur créée(s)."
                    );
                }

            } catch (Exception e) {
                System.err.println(
                        "Erreur lors du traitement automatique des notifications : "
                                + e.getMessage()
                );
                e.printStackTrace();
            }

        }, 0, 60, TimeUnit.SECONDS);
    }

    public void arreter() {
        scheduler.shutdownNow();

        try {
            if (!scheduler.awaitTermination(10, TimeUnit.SECONDS)) {
                System.err.println(
                        "Le planificateur ne s'est pas arrêté à temps."
                );
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
    public boolean estArrete() {
        return scheduler.isTerminated();
    }
}
