
package tn.esen.fixit.service;

import java.util.List;

import tn.esen.fixit.dao.BatimentDao;
import tn.esen.fixit.dao.SalleDao;
import tn.esen.fixit.model.Batiment;

public class BatimentService {

    private final BatimentDao batimentDao;
    private final SalleDao salleDao;

    // Constructeur
    public BatimentService() {
        this.batimentDao = new BatimentDao();
        this.salleDao = new SalleDao();
    }

    /** Consulter tous les bâtiments.*/
    public List<Batiment> findAll() {
        return batimentDao.findAll();
    }

    /** Rechercher un bâtiment par son identifiant.*/
    public Batiment find(Long id) {

        if (id == null || id <= 0) {
            throw new IllegalArgumentException(
                    "Identifiant du bâtiment invalide."
            );
        }

        Batiment batiment = batimentDao.find(id);

        if (batiment == null) {
            throw new IllegalArgumentException(
                    "Bâtiment introuvable."
            );
        }

        return batiment;
    }

    /** Ajouter un bâtiment.*/
    public Batiment create(String nom, String description) {

        // Validation du nom
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du bâtiment est obligatoire."
            );
        }

        nom = nom.trim();

        // Vérifier la longueur du nom
        if (nom.length() > 100) {
            throw new IllegalArgumentException(
                    "Le nom ne doit pas dépasser 100 caractères."
            );
        }

        // Vérifier la longueur de la description
        if (description != null && description.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "La description ne doit pas dépasser 255 caractères."
            );
        }

        if (description != null) {
            description = description.trim();

            if (description.isEmpty()) {
                description = null;
            }
        }

        // Vérifier l'unicité du nom
        if (batimentDao.existsByNom(nom)) {
            throw new IllegalArgumentException(
                    "Un bâtiment portant ce nom existe déjà."
            );
        }

        return batimentDao.create(nom, description);
    }

    /** Récupérer le nombre de salles pour chaque bâtiment. */
    public List<Object[]> countSallesByBatiment() {
        return batimentDao.countSallesByBatiment();
    }

    /** Modifier un bâtiment */
    public void update(Long id, String nom, String description) {

        // Vérifier l'existence du bâtiment
        Batiment batiment = find(id);

        // Validation du nom
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException(
                    "Le nom du bâtiment est obligatoire."
            );
        }

        nom = nom.trim();

        if (nom.length() > 100) {
            throw new IllegalArgumentException(
                    "Le nom ne doit pas dépasser 100 caractères."
            );
        }

        // Validation de la description
        if (description != null && description.trim().length() > 255) {
            throw new IllegalArgumentException(
                    "La description ne doit pas dépasser 255 caractères."
            );
        }

        if (description != null) {
            description = description.trim();

            if (description.isEmpty()) {
                description = null;
            }
        }

        // Vérifier si le nom appartient à un autre bâtiment
        if (!batiment.getNom().equalsIgnoreCase(nom)
                && batimentDao.existsByNom(nom)) {

            throw new IllegalArgumentException(
                    "Ce nom est déjà utilisé par un autre bâtiment."
            );
        }

        batimentDao.update(id, nom, description);
    }

    /** Supprimer un bâtiment.**/
    public void delete(Long id) {

        // Vérifier l'existence du bâtiment
        find(id);

        // Vérifier qu'il ne contient aucune salle
        if (salleDao.countByBatiment(id) > 0) {
            throw new IllegalArgumentException(
                    "Impossible de supprimer ce bâtiment : "
                            + "il contient encore des salles."
            );
        }

        batimentDao.delete(id);
    }

    /**Compter le nombre total de bâtiments.**/
    public long count() {
        return batimentDao.count();
    }
}
