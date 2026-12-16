
package tn.esen.fixit.service;

import java.util.List;

import tn.esen.fixit.dao.SalleDao;
import tn.esen.fixit.dao.BatimentDao;
import tn.esen.fixit.dao.EquipementDao;

import tn.esen.fixit.model.Salle;

public class SalleService {

    private final SalleDao salleDao;
    private final BatimentDao batimentDao;
    private final EquipementDao equipementDao;

    public SalleService() {
        this.salleDao = new SalleDao();
        this.batimentDao = new BatimentDao();
        this.equipementDao = new EquipementDao();
    }

    /** Consulter toutes les salles */
    public List<Salle> findAll() {
        return salleDao.findAll();
    }

    /** Consulter les salles d'un bâtiment */
    public List<Salle> findByBatiment(Long batimentId) {

        if (batimentId == null || batimentId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant du bâtiment invalide."
            );
        }

        if (batimentDao.find(batimentId) == null) {
            throw new IllegalArgumentException(
                    "Bâtiment introuvable."
            );
        }

        return salleDao.findByBatiment(batimentId);
    }

    /** Consulter une salle par son identifiant */
    public Salle find(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant de la salle invalide."
            );
        }

        Salle salle = salleDao.find(id);

        if (salle == null) {
            throw new IllegalArgumentException(
                    "Salle introuvable."
            );
        }

        return salle;
    }

    /** Ajouter une salle dans un bâtiment */
    public Salle create(Long batimentId, String numero, int etage) {

        if (batimentId == null || batimentId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant du bâtiment invalide."
            );
        }

        if (batimentDao.find(batimentId) == null) {
            throw new IllegalArgumentException(
                    "Le bâtiment sélectionné n'existe pas."
            );
        }

        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro de la salle est obligatoire."
            );
        }

        numero = numero.trim();

        if (numero.length() > 50) {
            throw new IllegalArgumentException(
                    "Le numéro de la salle ne doit pas dépasser 50 caractères."
            );
        }

        if (etage < 0) {
            throw new IllegalArgumentException(
                    "L'étage ne peut pas être négatif."
            );
        }

        if (salleDao.existsByNumero(batimentId, numero)) {
            throw new IllegalArgumentException(
                    "Une salle portant ce numéro existe déjà dans ce bâtiment."
            );
        }

        return salleDao.create(batimentId, numero, etage);
    }

    /** Modifier une salle */
    public Salle update(Long id, Long batimentId, String numero, int etage) {

        // Vérifier que la salle existe
        Salle salle = find(id);

        // Vérifier le bâtiment
        if (batimentId == null || batimentId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant du bâtiment invalide."
            );
        }

        if (batimentDao.find(batimentId) == null) {
            throw new IllegalArgumentException(
                    "Le bâtiment sélectionné n'existe pas."
            );
        }

        // Vérifier le numéro
        if (numero == null || numero.isBlank()) {
            throw new IllegalArgumentException(
                    "Le numéro de la salle est obligatoire."
            );
        }

        numero = numero.trim();

        if (numero.length() > 50) {
            throw new IllegalArgumentException(
                    "Le numéro de la salle ne doit pas dépasser 50 caractères."
            );
        }

        // Vérifier l'étage
        if (etage < 0) {
            throw new IllegalArgumentException(
                    "L'étage ne peut pas être négatif."
            );
        }

        // Vérifier le doublon uniquement si le numéro ou le bâtiment change
        boolean numeroChange = !salle.getNumero().equalsIgnoreCase(numero);
        boolean batimentChange = !salle.getBatiment().getId().equals(batimentId);

        if (numeroChange || batimentChange) {
            if (salleDao.existsByNumero(batimentId, numero)) {
                throw new IllegalArgumentException(
                        "Une salle portant ce numéro existe déjà dans ce bâtiment."
                );
            }
        }

        salleDao.update(id, batimentId, numero, etage);

        return salleDao.find(id);
    }
    /**
      Supprimer une salle sachant que
     La suppression est interdite si la salle contient des équipements */
    public void delete(Long id) {

        find(id);

        if (equipementDao.countBySalle(id) > 0) {
            throw new IllegalArgumentException(
                    "Impossible de supprimer cette salle : elle contient encore des équipements."
            );
        }

        salleDao.delete(id);
    }

    /** Compter le nombre total de salles */
    public long count() {
        return salleDao.count();
    }

    /** Compter les salles d'un bâtiment */
    public long countByBatiment(Long batimentId) {

        if (batimentId == null || batimentId <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant du bâtiment invalide."
            );
        }

        return salleDao.countByBatiment(batimentId);
    }
}
