package tn.esen.fixit.service;

import tn.esen.fixit.dao.StatistiqueDao;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

public class StatistiqueService {

    private final StatistiqueDao statistiqueDao;

    public StatistiqueService() {
        this.statistiqueDao = new StatistiqueDao();
    }

    // 1. Nombre total de tickets
    public Long getTotalTickets() {
        return statistiqueDao.countTotalTickets();
    }

    // 2. Nombre de tickets en retard
    public Long getTicketsEnRetard() {
        return statistiqueDao.countTicketsEnRetard();
    }

    // 3. Répartition des tickets par statut
    public List<Object[]> getTicketsParStatut() {
        return statistiqueDao.countTicketsParStatut();
    }

    // 4. Répartition des tickets par priorité
    public List<Object[]> getTicketsParPriorite() {
        return statistiqueDao.countTicketsParPriorite();
    }

    // 5. Répartition des équipements par statut
    public List<Object[]> getEquipementsParStatut() {
        return statistiqueDao.countEquipementsParStatut();
    }

    // 6. Top 5 des équipements les plus signalés
    public List<Object[]> getTop5Equipements() {
        return statistiqueDao.top5EquipementsSignales();
    }

    // 7. Top 5 des bâtiments les plus affectés
    public List<Object[]> getTop5Batiments() {
        return statistiqueDao.top5BatimentsAffectes();
    }

    // 8. Charge de travail par technicien
    public List<Object[]> getChargeTravailTechniciens() {
        return statistiqueDao.chargeTravailTechniciens();
    }

    // 9. Taux de respect des délais (SLA)
    public double getTauxRespectSLA() {

        Long total = statistiqueDao.countTicketsResolusAvecDelai();
        Long dansDelai = statistiqueDao.countTicketsResolusDansDelai();

        if (total == null || total == 0) {
            return 0.0;
        }

        return (dansDelai.doubleValue() / total.doubleValue()) * 100;
    }

    // 10. Durée moyenne de résolution en heures

    public double getDureeMoyenneResolutionHeures() {

        List<Object[]> dates = statistiqueDao.datesResolutionTickets();

        if (dates == null || dates.isEmpty()) {
            return 0.0;
        }

        double totalHeures = 0;
        int nombreValide = 0;

        for (Object[] ligne : dates) {

            LocalDateTime creation = (LocalDateTime) ligne[0];
            LocalDateTime resolution = (LocalDateTime) ligne[1];

            if (creation != null && resolution != null) {

                totalHeures += Duration.between(
                        creation, resolution
                ).toMinutes() / 60.0;

                nombreValide++;
            }
        }

        if (nombreValide == 0) {
            return 0.0;
        }

        return totalHeures / nombreValide;
    }
    public String getDureeMoyenneResolutionFormatee() {
        double heures = getDureeMoyenneResolutionHeures();

        long totalMinutes = Math.round(heures * 60);

        long h = totalMinutes / 60;
        long min = totalMinutes % 60;

        return h + " h " + min + " min";
    }

    // 11. Nombre total d'interventions
    public Long getTotalInterventions() {
        return statistiqueDao.countTotalInterventions();
    }

    // 12. Nombre d'interventions terminées
    public Long getInterventionsTerminees() {
        return statistiqueDao.countInterventionsTerminees();
    }

    // 13. Nombre d'interventions en cours
    public Long getInterventionsEnCours() {
        return statistiqueDao.countInterventionsEnCours();
    }
}
