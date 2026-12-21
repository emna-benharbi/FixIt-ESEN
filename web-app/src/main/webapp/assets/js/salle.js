document.addEventListener("DOMContentLoaded", function () {

    const recherche = document.getElementById("rechercheSalle");
    const filtre = document.getElementById("filtreBatiment");
    const lignes = document.querySelectorAll(".ligne-salle");
    const aucunResultat = document.getElementById("aucunResultat");

    function filtrerSalles() {

        const terme = recherche.value.trim().toLowerCase();
        const batimentId = filtre.value;

        let nombreVisible = 0;

        lignes.forEach(function (ligne) {

            const numero = ligne.cells[0].textContent.toLowerCase();
            const batiment = ligne.dataset.batiment;

            const correspondRecherche = numero.includes(terme);
            const correspondBatiment =
                batimentId === "" || batiment === batimentId;

            const visible =
                correspondRecherche && correspondBatiment;

            ligne.style.display = visible ? "" : "none";

            if (visible) {
                nombreVisible++;
            }
        });

        aucunResultat.style.display =
            nombreVisible === 0 && lignes.length > 0 ? "block" : "none";
    }

    recherche.addEventListener("input", filtrerSalles);
    filtre.addEventListener("change", filtrerSalles);

});