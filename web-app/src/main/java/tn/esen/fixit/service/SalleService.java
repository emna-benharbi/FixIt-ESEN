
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

        verifierBatiment(batimentId);

        if (batimentDao.find(batimentId) == null) {
            throw new ValidationException(
                    "batimentId",
                    "Bâtiment introuvable."
            );
        }

        return salleDao.findByBatiment(batimentId);
    }

    /** Consulter une salle par son identifiant */
    public Salle find(Long id) {

        verifierId(id);

        Salle salle = salleDao.find(id);

        if (salle == null) {
            throw new ValidationException(
                    "id",
                    "Salle introuvable."
            );
        }

        return salle;
    }

    /** Ajouter une salle dans un bâtiment */
    public Salle create(Long batimentId, String numero, Integer etage) {

        // Vérifier le bâtiment
        verifierBatiment(batimentId);

        if (batimentDao.find(batimentId) == null) {
            throw new ValidationException(
                    "batimentId",
                    "Le bâtiment sélectionné n'existe pas."
            );
        }

        // Vérifier le numéro
        if (numero == null || numero.isBlank()) {
            throw new ValidationException(
                    "numero",
                    "Le numéro de la salle est obligatoire."
            );
        }

        numero = numero.trim();

        if (numero.length() > 50) {
            throw new ValidationException(
                    "numero",
                    "Le numéro de la salle ne doit pas dépasser 50 caractères."
            );
        }

        // Vérifier l'étage
        if (etage == null) {
            throw new ValidationException(
                    "etage",
                    "L'étage est obligatoire."
            );
        }

        if (etage < 0) {
            throw new ValidationException(
                    "etage",
                    "L'étage ne peut pas être négatif."
            );
        }

        // Vérifier le doublon
        if (salleDao.existsByNumero(batimentId, numero)) {
            throw new ValidationException(
                    "numero",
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
        verifierBatiment(batimentId);

        if (batimentDao.find(batimentId) == null) {
            throw new ValidationException(
                    "batimentId",
                    "Le bâtiment sélectionné n'existe pas."
            );
        }

        // Vérifier le numéro
        if (numero == null || numero.isBlank()) {
            throw new ValidationException(
                    "numero",
                    "Le numéro de la salle est obligatoire."
            );
        }

        numero = numero.trim();

        if (numero.length() > 50) {
            throw new ValidationException(
                    "numero",
                    "Le numéro de la salle ne doit pas dépasser 50 caractères."
            );
        }

        // Vérifier l'étage
        if (etage < 0) {
            throw new ValidationException(
                    "etage",
                    "L'étage ne peut pas être négatif."
            );
        }

        // Vérifier le doublon uniquement si le numéro ou le bâtiment change
        boolean numeroChange =
                !salle.getNumero().equalsIgnoreCase(numero);

        boolean batimentChange =
                !salle.getBatiment().getId().equals(batimentId);

        if (numeroChange || batimentChange) {

            if (salleDao.existsByNumero(batimentId, numero)) {
                throw new ValidationException(
                        "numero",
                        "Une salle portant ce numéro existe déjà dans ce bâtiment."
                );
            }
        }

        salleDao.update(id, batimentId, numero, etage);

        return salleDao.find(id);
    }

    /** Supprimer une salle */
    public void delete(Long id) {

        find(id);

        if (equipementDao.countBySalle(id) > 0) {
            throw new ValidationException(
                    "id",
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

        verifierBatiment(batimentId);

        if (batimentDao.find(batimentId) == null) {
            throw new ValidationException(
                    "batimentId",
                    "Bâtiment introuvable."
            );
        }

        return salleDao.countByBatiment(batimentId);
    }

    /** Vérifier l'identifiant du bâtiment */
    private void verifierBatiment(Long batimentId) {

        if (batimentId == null || batimentId <= 0) {
            throw new ValidationException(
                    "batimentId",
                    "Identifiant du bâtiment invalide."
            );
        }
    }

    /** Vérifier l'identifiant de la salle */
    private void verifierId(Long id) {

        if (id == null || id <= 0) {
            throw new ValidationException(
                    "id",
                    "Identifiant de la salle invalide."
            );
        }
    }
}
