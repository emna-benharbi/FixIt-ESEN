<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestion des tickets | FixIt ESEN</title>

    <link rel="stylesheet"
          href="<c:url value='/assets/css/fixit-admin.css'/>">
</head>

<body class="tickets-page">

<%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

<main class="tickets-container">

    <section class="tickets-heading">
        <div>
            <h2>Gestion des tickets</h2>
            <p>Consultez et suivez les signalements des équipements.</p>
        </div>
    </section>

    <!-- Messages -->
    <c:if test="${not empty succes}">
        <div class="tickets-message tickets-success">
            <c:out value="${succes}"/>
        </div>
    </c:if>

    <c:if test="${not empty erreur}">
        <div class="tickets-message tickets-error">
            <c:out value="${erreur}"/>
        </div>
    </c:if>

    <!-- Statistiques -->
    <section class="tickets-stats">

        <div class="tickets-stat-card">
            <span class="tickets-stat-label">Total tickets</span>
            <strong><c:out value="${totalTickets}"/></strong>
        </div>

        <div class="tickets-stat-card">
            <span class="tickets-stat-label">Ouverts</span>
            <strong><c:out value="${ticketsOuverts}"/></strong>
        </div>

        <div class="tickets-stat-card">
            <span class="tickets-stat-label">En cours</span>
            <strong><c:out value="${ticketsEnCours}"/></strong>
        </div>

        <div class="tickets-stat-card">
            <span class="tickets-stat-label">Résolus</span>
            <strong><c:out value="${ticketsResolus}"/></strong>
        </div>

        <div class="tickets-stat-card">
            <span class="tickets-stat-label">Clôturés</span>
            <strong><c:out value="${ticketsClotures}"/></strong>
        </div>

        <div class="tickets-stat-card tickets-stat-critical">
            <span class="tickets-stat-label">Priorité critique</span>
            <strong><c:out value="${ticketsCritiques}"/></strong>
        </div>

    </section>

    <!-- Recherche et filtres -->
    <section class="tickets-filters">

        <div class="tickets-search">
            <label for="ticketSearch">Rechercher un ticket</label>
            <input type="search"
                   id="ticketSearch"
                   placeholder="Titre, équipement, demandeur...">
        </div>

        <div class="tickets-filter">
            <label for="statusFilter">Statut</label>
            <select id="statusFilter">
                <option value="">Tous les statuts</option>

                <c:forEach items="${statuts}" var="statut">
                    <option value="<c:out value='${statut}'/>">
                        <c:out value="${statut}"/>
                    </option>
                </c:forEach>
            </select>
        </div>

        <div class="tickets-filter">
            <label for="priorityFilter">Priorité</label>
            <select id="priorityFilter">
                <option value="">Toutes les priorités</option>

                <c:forEach items="${priorites}" var="priorite">
                    <option value="<c:out value='${priorite}'/>">
                        <c:out value="${priorite}"/>
                    </option>
                </c:forEach>
            </select>
        </div>

    </section>

    <!-- Liste des tickets -->
    <section class="tickets-list-section">

        <div class="tickets-list-heading">
            <h3>Liste des tickets</h3>

            <span id="ticketsResultCount">
                <c:out value="${tickets.size()}"/> ticket(s)
            </span>
        </div>

        <div class="tickets-grid" id="ticketsGrid">

            <c:choose>

                <c:when test="${empty tickets}">
                    <div class="tickets-empty">
                        <h3>Aucun ticket disponible</h3>
                        <p>Les tickets signalés apparaîtront ici.</p>
                    </div>
                </c:when>

                <c:otherwise>

                    <c:forEach items="${tickets}" var="ticket">

                        <article class="ticket-card"
                                 data-status="<c:out value='${ticket.statut}'/>"
                                 data-priority="<c:out value='${ticket.priorite}'/>">

                            <div class="ticket-card-top">

                                <div>
                                    <span class="ticket-id">
                                        Ticket #<c:out value="${ticket.id}"/>
                                    </span>

                                    <h4>
                                        <c:out value="${ticket.titre}"/>
                                    </h4>
                                </div>

                                <span class="ticket-priority">
                                    <c:out value="${ticket.priorite}"/>
                                </span>

                            </div>

                            <p class="ticket-description">
                                <c:out value="${ticket.description}"
                                       default="Aucune description disponible."/>
                            </p>

                            <div class="ticket-details">

                                <div>
                                    <span>Équipement</span>
                                    <strong>
                                        <c:out value="${ticket.equipement.libelle}"
                                               default="Non renseigné"/>
                                    </strong>
                                </div>

                                <div>
                                    <span>Type d'équipement</span>
                                    <strong>
                                        <c:out value="${ticket.equipement.type}"
                                               default="Non renseigné"/>
                                    </strong>
                                </div>

                                <div>
                                    <span>Salle</span>
                                    <strong>
                                        <c:out value="${ticket.equipement.salle.numero}"
                                               default="Non renseignée"/>
                                    </strong>
                                </div>

                                <div>
                                    <span>Bâtiment</span>
                                    <strong>
                                        <c:out value="${ticket.equipement.salle.batiment.nom}"
                                               default="Non renseigné"/>
                                    </strong>
                                </div>

                                <div>
                                    <span>Demandeur</span>
                                    <strong>
                                        <c:out value="${ticket.demandeur.nom}"
                                               default="Non renseigné"/>
                                    </strong>
                                </div>

                                <div>
                                    <span>Date de création</span>
                                    <strong>
                                        <c:out value="${requestScope['dateCreation_'.concat(ticket.id)]}"
                                               default="Non renseignée"/>
                                    </strong>
                                </div>

                                <div>
                                    <span>Technicien</span>
                                    <strong>
                                        <c:choose>
                                            <c:when test="${not empty ticket.technicien}">
                                                <c:out value="${ticket.technicien.nom}"/>
                                            </c:when>

                                            <c:otherwise>
                                                Non affecté
                                            </c:otherwise>
                                        </c:choose>
                                    </strong>
                                </div>

                            </div>

                            <div class="ticket-card-footer">

                                <span class="ticket-status">
                                    <c:out value="${ticket.statut}"/>
                                </span>

                                <div class="ticket-actions">
                                    <c:if test="${ticket.statut == 'RESOLU'}">

                                        <form action="<c:url value='/admin/tickets'/>"
                                              method="post">

                                            <input type="hidden"
                                                   name="csrfToken"
                                                   value="<c:out value='${csrfToken}'/>">

                                            <input type="hidden"
                                                   name="action"
                                                   value="cloturer">

                                            <input type="hidden"
                                                   name="ticketId"
                                                   value="<c:out value='${ticket.id}'/>">

                                            <button type="submit"
                                                    class="ticket-btn btn-danger"
                                                    onclick="return confirm('Voulez-vous vraiment clôturer ce ticket ?');">
                                                Clôturer
                                            </button>

                                        </form>

                                    </c:if>
                                    <c:if test="${ticket.statut == 'OUVERT' || ticket.statut == 'EN_COURS'}">
                                        <button type="button"
                                                class="ticket-btn ticket-btn-accent btn-ouvrir-modal"
                                                data-ticket-id="<c:out value='${ticket.id}'/>"
                                                data-ticket-titre="<c:out value='${ticket.titre}'/>"
                                                data-type-equipement="<c:out value='${ticket.equipement.type}'/>">
                                            Affecter technicien
                                        </button>
                                    </c:if>

                                    <c:url var="interventionsUrl"
                                           value="/admin/interventions">
                                        <c:param name="ticketId"
                                                 value="${ticket.id}"/>
                                    </c:url>

                                    <a href="<c:out value='${interventionsUrl}'/>"
                                       class="ticket-btn ticket-btn-secondary">
                                        Voir interventions
                                    </a>

                                </div>

                            </div>

                        </article>

                    </c:forEach>

                    <div class="tickets-empty tickets-no-results"
                         id="ticketsNoResults"
                         hidden>
                        <h3>Aucun résultat</h3>
                        <p>Modifiez vos critères de recherche.</p>
                    </div>

                </c:otherwise>

            </c:choose>

        </div>

    </section>

</main>

<!-- Modal Affectation technicien -->
<div id="modalAffectation" class="modal-overlay" hidden>

    <div class="modal-content">

        <div class="modal-header">

            <h3 style="color:blue">Affecter un technicien</h3>

            <button type="button"
                    class="modal-close"
                    id="fermerModal"
                    aria-label="Fermer" style="color:red">
                &times;
            </button>

        </div>

        <p>
            Ticket concerné :
            <strong id="ticketTitreAffectation"></strong>
        </p>

        <p>
            Type d'équipement :
            <strong id="typeEquipementAffectation"></strong>
        </p>

        <form action="<c:url value='/admin/tickets'/>"
              method="post">

            <input type="hidden"
                   name="csrfToken"
                   value="<c:out value='${csrfToken}'/>">

            <input type="hidden"
                   name="action"
                   value="affecter">

            <input type="hidden"
                   name="ticketId"
                   id="ticketIdAffectation">

            <div class="form-group">

                <label for="technicienId">
                    Choisir un technicien
                </label>

                <select id="technicienId"
                        name="technicienId"
                        required>

                    <option value="">
                        -- Sélectionner --
                    </option>

                    <c:forEach items="${techniciens}" var="technicien">

                        <option value="<c:out value='${technicien.id}'/>"
                                data-specialite="<c:out value='${technicien.specialite}'/>">

                            <c:out value="${technicien.nom}"/>

                        </option>

                    </c:forEach>

                </select>

                <p id="aucunTechnicien"
                   class="tickets-message tickets-error"
                   hidden>
                    Aucun technicien actif ne possède cette spécialité.
                </p>

            </div>

            <div class="modal-actions">

                <button type="button"
                        class="ticket-btn ticket-btn-secondary"
                        id="annulerAffectation">
                    Annuler
                </button>

                <button type="submit"
                        class="ticket-btn ticket-btn-accent"
                        id="confirmerAffectation"
                        disabled>
                    Confirmer
                </button>

            </div>

        </form>

    </div>

</div>

<script>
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
</script>

</body>
</html>
