
"use strict";

document.addEventListener("DOMContentLoaded", () => {
    const formulaire = document.getElementById("form-desactivation");

    if (!formulaire) {
        return;
    }

    formulaire.addEventListener("submit", (event) => {
        const confirmation = window.confirm(
            "Voulez-vous vraiment désactiver votre compte administrateur ?"
        );

        if (!confirmation) {
            event.preventDefault();
        }
    });
});
