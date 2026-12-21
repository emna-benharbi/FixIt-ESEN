(function () {

    // Recherche et filtres
    const searchInput = document.getElementById("ticketSearch");
    const statusFilter = document.getElementById("statusFilter");
    const priorityFilter = document.getElementById("priorityFilter");

    const cards = document.querySelectorAll(".ticket-card");
    const noResults = document.getElementById("ticketsNoResults");
    const resultCount = document.getElementById("ticketsResultCount");

    // Modal
    const modal = document.getElementById("modalAffectation");

    const titre = document.getElementById("ticketTitreAffectation");
    const typeEquipement = document.getElementById("typeEquipementAffectation");
    const ticketId = document.getElementById("ticketIdAffectation");

    const selectTechnicien = document.getElementById("technicienId");
    const aucunTechnicien = document.getElementById("aucunTechnicien");
    const confirmer = document.getElementById("confirmerAffectation");

    const fermer = document.getElementById("fermerModal");
    const annuler = document.getElementById("annulerAffectation");

    // Conserver les options originales des techniciens
    const toutesLesOptions = Array.from(selectTechnicien.options)
        .filter(option => option.value !== "");

    const optionPlaceholder = selectTechnicien.options[0].cloneNode(true);

    // Filtrer les tickets
    function filterTickets() {

        const search = searchInput.value.trim().toLowerCase();
        const status = statusFilter.value;
        const priority = priorityFilter.value;

        let visibleCount = 0;

        cards.forEach(function (card) {

            const text = card.textContent.toLowerCase();

            const matchesSearch = text.includes(search);
            const matchesStatus = !status || card.dataset.status === status;
            const matchesPriority = !priority || card.dataset.priority === priority;

            const visible = matchesSearch && matchesStatus && matchesPriority;

            card.hidden = !visible;

            if (visible) {
                visibleCount++;
            }

        });

        if (noResults) {
            noResults.hidden = visibleCount !== 0;
        }

        if (resultCount) {
            resultCount.textContent = visibleCount + " ticket(s)";
        }

    }

    if (searchInput && statusFilter && priorityFilter) {
        searchInput.addEventListener("input", filterTickets);
        statusFilter.addEventListener("change", filterTickets);
        priorityFilter.addEventListener("change", filterTickets);
    }

    // Filtrer les techniciens selon le type d'équipement
    function filtrerTechniciens(type) {

        const techniciensCorrespondants = toutesLesOptions.filter(function (option) {
            return option.dataset.specialite === type;
        });

        // Réinitialiser la liste
        selectTechnicien.replaceChildren(optionPlaceholder.cloneNode(true));

        // Ajouter uniquement les techniciens correspondants
        techniciensCorrespondants.forEach(function (option) {
            selectTechnicien.appendChild(option.cloneNode(true));
        });

        // Afficher un message si aucun technicien ne correspond
        const aucunResultat = techniciensCorrespondants.length === 0;

        aucunTechnicien.hidden = !aucunResultat;
        confirmer.disabled = aucunResultat;

    }

    // Ouvrir le modal
    function ouvrirModal(bouton) {

        const id = bouton.dataset.ticketId;
        const nomTicket = bouton.dataset.ticketTitre;
        const type = bouton.dataset.typeEquipement;

        ticketId.value = id;
        titre.textContent = nomTicket;
        typeEquipement.textContent = type;

        // Afficher les techniciens de la spécialité correspondante
        filtrerTechniciens(type);

        modal.hidden = false;

    }

    // Fermer le modal
    function fermerModal() {

        modal.hidden = true;

        ticketId.value = "";
        titre.textContent = "";
        typeEquipement.textContent = "";

        selectTechnicien.selectedIndex = 0;

    }

    // Boutons Affecter technicien
    document.querySelectorAll(".btn-ouvrir-modal").forEach(function (bouton) {

        bouton.addEventListener("click", function () {
            ouvrirModal(bouton);
        });

    });

    // Bouton X
    fermer.addEventListener("click", fermerModal);

    // Bouton Annuler
    annuler.addEventListener("click", fermerModal);

    // Fermer en cliquant sur le fond sombre
    modal.addEventListener("click", function (event) {

        if (event.target === modal) {
            fermerModal();
        }

    });

})();