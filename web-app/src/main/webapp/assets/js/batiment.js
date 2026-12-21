<!-- Recherche dynamique -->
"use strict";

document.addEventListener("DOMContentLoaded", function () {

    // Recherche dynamique
    const searchInput = document.getElementById("searchBatiment");
    const tableBody = document.querySelector("#tableBatiments tbody");

    if (searchInput && tableBody) {

        searchInput.addEventListener("input", function () {

            const searchValue = this.value
                .toLocaleLowerCase("fr")
                .normalize("NFD")
                .replace(/[\u0300-\u036f]/g, "")
                .trim();

            const rows = tableBody.querySelectorAll("tr:not(#emptyRow)");

            rows.forEach(function (row) {

                const rowText = row.textContent
                    .toLocaleLowerCase("fr")
                    .normalize("NFD")
                    .replace(/[\u0300-\u036f]/g, "");

                row.classList.toggle(
                    "ligne-masquee",
                    !rowText.includes(searchValue)
                );
            });
        });
    }

    // Confirmation de suppression
    document.addEventListener("click", function (e) {

        const bouton = e.target.closest(".btn-supprimer-batiment");

        if (!bouton) return;

        if (!window.confirm("Voulez-vous vraiment supprimer ce bâtiment ?")) {
            e.preventDefault();
        }
    });

});
