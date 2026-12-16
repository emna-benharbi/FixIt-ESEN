
package tn.esen.fixit.test;

import tn.esen.fixit.model.Batiment;
import tn.esen.fixit.model.Salle;
import tn.esen.fixit.service.BatimentService;
import tn.esen.fixit.service.SalleService;

public class TestServices {

    public static void main(String[] args) {

        BatimentService batimentService = new BatimentService();
        SalleService salleService = new SalleService();

        // Nom unique pour éviter les conflits avec les données existantes
        String suffixe = String.valueOf(System.currentTimeMillis());

        String nomBatiment = "TEST_BATIMENT_" + suffixe;
        String numeroSalle = "TEST_SALLE_" + suffixe;

        Long batimentId = null;
        Long salleId = null;

        try {

            // 1. TEST : Ajouter un bâtiment
            System.out.println("TEST 1 : Ajouter un bâtiment");

            Batiment batiment = batimentService.create(
                    nomBatiment,
                    "Bâtiment créé pour les tests"
            );

            batimentId = batiment.getId();

            System.out.println("SUCCESS : Bâtiment ajouté avec ID = " + batimentId);


            // 2. TEST : Consulter le bâtiment
            System.out.println("\nTEST 2 : Consulter le bâtiment");

            Batiment resultat = batimentService.find(batimentId);

            System.out.println("SUCCESS : " + resultat.getNom());


            // 3. TEST : Vérifier les doublons de bâtiments
            System.out.println("\nTEST 3 : Vérifier les doublons");

            try {
                batimentService.create(nomBatiment, "Doublon");
                System.out.println("ECHEC : Le doublon a été accepté.");

            } catch (IllegalArgumentException e) {
                System.out.println("SUCCESS : Doublon refusé.");
            }


            // 4. TEST : Modifier un bâtiment
            System.out.println("\nTEST 4 : Modifier un bâtiment");

            batimentService.update(
                    batimentId,
                    nomBatiment + "_MODIF",
                    "Description modifiée"
            );

            System.out.println("SUCCESS : Bâtiment modifié.");


            // 5. TEST : Ajouter une salle
            System.out.println("\nTEST 5 : Ajouter une salle");

            Salle salle = salleService.create(
                    batimentId,
                    numeroSalle,
                    1
            );

            salleId = salle.getId();

            System.out.println("SUCCESS : Salle ajoutée avec ID = " + salleId);


            // 6. TEST : Vérifier les doublons de salles
            System.out.println("\nTEST 6 : Vérifier les doublons de salles");

            try {
                salleService.create(batimentId, numeroSalle, 1);
                System.out.println("ECHEC : Le doublon a été accepté.");

            } catch (IllegalArgumentException e) {
                System.out.println("SUCCESS : Doublon refusé.");
            }


            // 7. TEST : Consulter les salles du bâtiment
            System.out.println("\nTEST 7 : Consulter les salles");

            System.out.println(
                    "Nombre de salles : "
                            + salleService.findByBatiment(batimentId).size()
            );


            // 8. TEST : Empêcher la suppression d'un bâtiment contenant une salle
            System.out.println("\nTEST 8 : Supprimer un bâtiment contenant une salle");

            try {
                batimentService.delete(batimentId);
                System.out.println("ECHEC : Le bâtiment a été supprimé.");

            } catch (IllegalArgumentException e) {
                System.out.println("SUCCESS : Suppression du bâtiment refusée.");
            }


            // 9. TEST : Supprimer la salle
            System.out.println("\nTEST 9 : Supprimer la salle");

            salleService.delete(salleId);
            salleId = null;

            System.out.println("SUCCESS : Salle supprimée.");


            // 10. TEST : Supprimer le bâtiment vide
            System.out.println("\nTEST 10 : Supprimer le bâtiment vide");

            batimentService.delete(batimentId);
            batimentId = null;

            System.out.println("SUCCESS : Bâtiment supprimé.");

            System.out.println("\n================================");
            System.out.println("TOUS LES TESTS SONT TERMINES !");
            System.out.println("================================");

        } catch (Exception e) {

            System.out.println("\nERREUR PENDANT LES TESTS :");
            e.printStackTrace();

        } finally {

            // Nettoyage si un test échoue en cours de route
            if (salleId != null) {
                try {
                    salleService.delete(salleId);
                } catch (Exception e) {
                    System.out.println("Nettoyage salle impossible : " + e.getMessage());
                }
            }

            if (batimentId != null) {
                try {
                    batimentService.delete(batimentId);
                } catch (Exception e) {
                    System.out.println("Nettoyage bâtiment impossible : " + e.getMessage());
                }
            }
        }
    }
}
