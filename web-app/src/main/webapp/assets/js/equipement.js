document.addEventListener("DOMContentLoaded", function () {

    const recherche = document.getElementById("rechercheEquipement");
    const filtreSalle = document.getElementById("filtreSalle");
    const filtreStatut = document.getElementById("filtreStatut");
    const filtreType = document.getElementById("filtreType");
    const lignes = document.querySelectorAll(".ligne-equipement");
    const aucunResultat = document.getElementById("aucunResultat");

    function filtrerEquipements() {

        const terme = recherche.value.trim().toLowerCase();
        const salleId = filtreSalle.value;
        const statut = filtreStatut.value;
        const type = filtreType.value;

        let nombreVisible = 0;

        lignes.forEach(function (ligne) {

            const libelle = ligne.cells[0].textContent.toLowerCase();
            const numeroSerie = ligne.cells[2].textContent.toLowerCase();

            const correspondRecherche =
                libelle.includes(terme) ||
                numeroSerie.includes(terme);

            const correspondSalle =
                salleId === "" || ligne.dataset.salle === salleId;

            const correspondStatut =
                statut === "" || ligne.dataset.statut === statut;

            const correspondType =
                type === "" || ligne.dataset.type === type;

            const visible =
                correspondRecherche &&
                correspondSalle &&
                correspondStatut &&
                correspondType;

            ligne.style.display = visible ? "" : "none";

            if (visible) {
                nombreVisible++;
            }
        });

        aucunResultat.style.display =
            nombreVisible === 0 && lignes.length > 0 ? "block" : "none";
    }

    recherche.addEventListener("input", filtrerEquipements);
    filtreSalle.addEventListener("change", filtrerEquipements);
    filtreStatut.addEventListener("change", filtrerEquipements);
    filtreType.addEventListener("change", filtrerEquipements);

});