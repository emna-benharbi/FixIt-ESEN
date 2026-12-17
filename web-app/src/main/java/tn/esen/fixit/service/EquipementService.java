
package tn.esen.fixit.service;

import java.util.List;

import tn.esen.fixit.dao.TicketDao;
import tn.esen.fixit.dao.EquipementDao;
import tn.esen.fixit.dao.SalleDao;

import tn.esen.fixit.model.Equipement;
import tn.esen.fixit.model.StatutEquipement;
import tn.esen.fixit.model.TypeEquipement;

public class EquipementService {

    private final EquipementDao equipementDao;
    private final SalleDao salleDao;
    private final TicketDao ticketDao;

    public EquipementService() {
        this.equipementDao = new EquipementDao();
        this.salleDao = new SalleDao();
        this.ticketDao = new TicketDao();
    }

    // Récupérer tous les équipements
    public List<Equipement> getAll() {
        return equipementDao.findAll();
    }

    // Récupérer les équipements d'une salle
    public List<Equipement> getBySalle(Long salleId) {
        verifierId(
                salleId,
                "salleId",
                "Identifiant de salle invalide."
        );

        if (salleDao.find(salleId) == null) {
            throw new ValidationException(
                    "salleId",
                    "Salle introuvable."
            );
        }

        return equipementDao.findBySalle(salleId);
    }

    // Récupérer un équipement par son identifiant
    public Equipement getById(Long id) {
        verifierId(
                id,
                "id",
                "Identifiant d'équipement invalide."
        );

        Equipement equipement = equipementDao.find(id);

        if (equipement == null) {
            throw new IllegalArgumentException(
                    "Équipement introuvable."
            );
        }

        return equipement;
    }

    // Ajouter un équipement
    public Equipement create(
            Long salleId,
            String libelle,
            TypeEquipement type,
            String numeroSerie
    ) {
        verifierSalle(salleId);
        verifierLibelle(libelle);
        verifierType(type);

        String serie = normaliserNumeroSerie(numeroSerie);

        if (serie != null && equipementDao.existsByNumeroSerie(serie)) {
            throw new ValidationException(
                    "numeroSerie",
                    "Ce numéro de série existe déjà."
            );
        }

        return equipementDao.create(
                salleId,
                libelle.trim(),
                type,
                serie
        );
    }

    // Modifier les informations d'un équipement
    public void update(
            Long id,
            Long salleId,
            String libelle,
            TypeEquipement type,
            String numeroSerie
    ) {
        getById(id);
        verifierSalle(salleId);
        verifierLibelle(libelle);
        verifierType(type);

        String serie = normaliserNumeroSerie(numeroSerie);

        if (serie != null &&
                equipementDao.existsByNumeroSerieExceptId(serie, id)) {
            throw new ValidationException(
                    "numeroSerie",
                    "Ce numéro de série appartient déjà à un autre équipement."
            );
        }

        equipementDao.update(
                id,
                salleId,
                libelle.trim(),
                type,
                serie
        );
    }

    // Modifier le statut
    public void updateStatut(Long id, StatutEquipement statut) {
        getById(id);

        if (statut == null) {
            throw new ValidationException(
                    "statut",
                    "Le statut est obligatoire."
            );
        }

        equipementDao.updateStatut(id, statut);
    }

    // Supprimer un équipement
    public void delete(Long id) {
        getById(id);

        if (ticketDao.existsByEquipement(id)) {
            throw new IllegalArgumentException(
                    "Impossible de supprimer cet équipement : il est associé à un ou plusieurs tickets."
            );
        }

        equipementDao.delete(id);
    }

    // Statistiques
    public long count() {
        return equipementDao.count();
    }

    public long countBySalle(Long salleId) {
        verifierId(
                salleId,
                "salleId",
                "Identifiant de salle invalide."
        );

        if (salleDao.find(salleId) == null) {
            throw new ValidationException(
                    "salleId",
                    "Salle introuvable."
            );
        }

        return equipementDao.countBySalle(salleId);
    }

    public long countByStatut(StatutEquipement statut) {
        if (statut == null) {
            throw new ValidationException(
                    "statut",
                    "Statut invalide."
            );
        }

        return equipementDao.countByStatut(statut);
    }

    // Vérifier l'identifiant
    private void verifierId(
            Long id,
            String champ,
            String message
    ) {
        if (id == null || id <= 0) {
            throw new ValidationException(champ, message);
        }
    }

    // Vérifier l'existence de la salle
    private void verifierSalle(Long salleId) {
        verifierId(
                salleId,
                "salleId",
                "Veuillez sélectionner une salle valide."
        );

        if (salleDao.find(salleId) == null) {
            throw new ValidationException(
                    "salleId",
                    "La salle sélectionnée n'existe pas."
            );
        }
    }

    // Vérifier le libellé
    private void verifierLibelle(String libelle) {
        if (libelle == null || libelle.isBlank()) {
            throw new ValidationException(
                    "libelle",
                    "Le libellé est obligatoire."
            );
        }

        if (libelle.trim().length() > 150) {
            throw new ValidationException(
                    "libelle",
                    "Le libellé ne doit pas dépasser 150 caractères."
            );
        }
    }

    // Vérifier le type
    private void verifierType(TypeEquipement type) {
        if (type == null) {
            throw new ValidationException(
                    "type",
                    "Le type est obligatoire."
            );
        }
    }

    // Normaliser et vérifier le numéro de série
    private String normaliserNumeroSerie(String numeroSerie) {
        if (numeroSerie == null || numeroSerie.isBlank()) {
            return null;
        }

        String serie = numeroSerie.trim();

        if (serie.length() > 100) {
            throw new ValidationException(
                    "numeroSerie",
                    "Le numéro de série ne doit pas dépasser 100 caractères."
            );
        }

        return serie;
    }
}

