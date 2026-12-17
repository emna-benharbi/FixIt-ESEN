
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestion des équipements - FixIt ESEN</title>

    <link rel="stylesheet"
          href="<c:url value='/assets/css/fixit-admin.css'/>">
</head>

<body>

<%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

<main class="page-content">

    <div class="page-title">
        <div>
            <h2>Gestion des équipements</h2>
            <h5>Consulter et gérer les équipements de l'ESEN.</h5>
        </div>
    </div>

    <div class="breadcrumb">
        <span>Administration</span> / <strong>Équipements</strong>
    </div>

    <!-- Messages -->
    <c:if test="${not empty succes}">
        <div class="alert alert-success" role="status">
            <c:out value="${succes}"/>
        </div>
    </c:if>

    <c:if test="${not empty erreur}">
        <div class="alert alert-error" role="alert">
            <c:out value="${erreur}"/>
        </div>
    </c:if>

    <!-- Statistiques -->
    <div class="stats-container">

        <div class="content-card">
            <div class="card-header">
                <h3>Total des équipements</h3>
            </div>
            <div class="card-body">
                <h2>
                    <c:out value="${totalEquipements}"/>
                </h2>
            </div>
        </div>

        <div class="content-card">
            <div class="card-header">
                <h3>Équipements en service</h3>
            </div>
            <div class="card-body">
                <h2>
                    <c:out value="${totalEnService}"/>
                </h2>
            </div>
        </div>

        <div class="content-card">
            <div class="card-header">
                <h3>Équipements en panne</h3>
            </div>
            <div class="card-body">
                <h2>
                    <c:out value="${totalEnPanne}"/>
                </h2>
            </div>
        </div>

        <div class="content-card">
            <div class="card-header">
                <h3>À remplacer</h3>
            </div>
            <div class="card-body">
                <h2>
                    <c:out value="${totalARemplacer}"/>
                </h2>
            </div>
        </div>

    </div>

    <!-- Liste des équipements -->
    <section class="content-card">

        <div class="card-header">
            <h2>Liste des équipements</h2>

            <a href="<c:url value='/admin/equipements/ajouter'/>"
               class="btn btn-accent">
                + Ajouter un équipement
            </a>
        </div>

        <div class="card-body">

            <!-- Recherche et filtres -->
            <div class="filters-container">

                <input type="text"
                       id="rechercheEquipement"
                       placeholder="Rechercher par libellé ou numéro de série..."
                       class="form-control">

                <select id="filtreSalle" class="form-control">
                    <option value="">Toutes les salles</option>

                    <c:forEach items="${salles}" var="salle">
                        <option value="<c:out value='${salle.id}'/>">
                            <c:out value="${salle.numero}"/> -
                            <c:out value="${salle.batiment.nom}"/>
                        </option>
                    </c:forEach>
                </select>

                <select id="filtreStatut" class="form-control">
                    <option value="">Tous les statuts</option>
                    <option value="EN_SERVICE">En service</option>
                    <option value="EN_PANNE">En panne</option>
                    <option value="A_REMPLACER">À remplacer</option>
                </select>

                <select id="filtreType" class="form-control">
                    <option value="">Tous les types</option>
                    <option value="PROJECTEUR">Projecteur</option>
                    <option value="CLIMATISATION">Climatisation</option>
                    <option value="PC">PC</option>
                    <option value="AUTRE">Autre</option>
                </select>

            </div>

            <!-- Tableau -->
            <div class="table-container">

                <table class="data-table" id="tableEquipements">

                    <thead>
                    <tr>
                        <th>Libellé</th>
                        <th>Type</th>
                        <th>Numéro de série</th>
                        <th>Salle</th>
                        <th>Bâtiment</th>
                        <th>Date d'installation</th>
                        <th>Statut</th>
                        <th>Actions</th>
                    </tr>
                    </thead>

                    <tbody>

                    <c:choose>

                        <c:when test="${empty equipements}">
                            <tr>
                                <td colspan="8">
                                    Aucun équipement enregistré.
                                </td>
                            </tr>
                        </c:when>

                        <c:otherwise>

                            <c:forEach items="${equipements}" var="e">

                                <tr class="ligne-equipement"
                                    data-salle="<c:out value='${e.salle.id}'/>"
                                    data-statut="<c:out value='${e.statut}'/>"
                                    data-type="<c:out value='${e.type}'/>">

                                    <td>
                                        <strong>
                                            <c:out value="${e.libelle}"/>
                                        </strong>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${e.type == 'PROJECTEUR'}">
                                                Projecteur
                                            </c:when>
                                            <c:when test="${e.type == 'CLIMATISATION'}">
                                                Climatisation
                                            </c:when>
                                            <c:when test="${e.type == 'PC'}">
                                                PC
                                            </c:when>
                                            <c:otherwise>
                                                Autre
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty e.numeroSerie}">
                                                <c:out value="${e.numeroSerie}"/>
                                            </c:when>
                                            <c:otherwise>
                                                -
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <td>
                                        <c:out value="${e.salle.numero}"/>
                                    </td>

                                    <td>
                                        <c:out value="${e.salle.batiment.nom}"/>
                                    </td>

                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty e.dateInstallation}">
                                                <c:out value="${e.dateInstallation}"/>
                                            </c:when>
                                            <c:otherwise>
                                                -
                                            </c:otherwise>
                                        </c:choose>
                                    </td>

                                    <td>
                                        <c:choose>

                                            <c:when test="${e.statut == 'EN_SERVICE'}">
                                                <span class="equipement-status equipement-status-en-service">
                                                    En service
                                                </span>
                                            </c:when>

                                            <c:when test="${e.statut == 'EN_PANNE'}">
                                                <span class="equipement-status equipement-status-en-panne">
                                                    En panne
                                                </span>
                                            </c:when>

                                            <c:otherwise>
                                                <span class="equipement-status equipement-status-a-remplacer">
                                                    À remplacer
                                                </span>
                                            </c:otherwise>

                                        </c:choose>
                                    </td>

                                    <td>

                                        <div class="equipements-actions">

                                            <!-- Modifier -->
                                            <a class="btn btn-secondary"
                                               href="<c:url value='/admin/equipements/modifier'>
                                                        <c:param name='id' value='${e.id}'/>
                                                     </c:url>">
                                                Modifier
                                            </a>

                                            <!-- Modifier le statut -->
                                            <form method="post"
                                                  action="<c:url value='/admin/equipements/statut'/>">

                                                <input type="hidden"
                                                       name="id"
                                                       value="<c:out value='${e.id}'/>">

                                                <input type="hidden"
                                                       name="csrfToken"
                                                       value="<c:out value='${csrfToken}'/>">

                                                <select name="statut"
                                                        class="form-control"
                                                        aria-label="Nouveau statut">

                                                    <option value="EN_SERVICE"
                                                        <c:if test="${e.statut == 'EN_SERVICE'}">selected</c:if>>
                                                        En service
                                                    </option>

                                                    <option value="EN_PANNE"
                                                        <c:if test="${e.statut == 'EN_PANNE'}">selected</c:if>>
                                                        En panne
                                                    </option>

                                                    <option value="A_REMPLACER"
                                                        <c:if test="${e.statut == 'A_REMPLACER'}">selected</c:if>>
                                                        À remplacer
                                                    </option>

                                                </select>

                                                <button type="submit"
                                                        class="btn btn-success">
                                                    Valider
                                                </button>

                                            </form>

                                            <!-- Supprimer -->
                                            <form method="post"
                                                  action="<c:url value='/admin/equipements/supprimer'/>"
                                                  onsubmit="return confirm('Voulez-vous vraiment supprimer cet équipement ?');">

                                                <input type="hidden"
                                                       name="id"
                                                       value="<c:out value='${e.id}'/>">

                                                <input type="hidden"
                                                       name="csrfToken"
                                                       value="<c:out value='${csrfToken}'/>">

                                                <button type="submit"
                                                        class="btn btn-danger">
                                                    Supprimer
                                                </button>

                                            </form>

                                        </div>

                                    </td>

                                </tr>

                            </c:forEach>

                        </c:otherwise>

                    </c:choose>

                    </tbody>

                </table>

                <p id="aucunResultat">
                    Aucun équipement ne correspond à votre recherche.
                </p>

            </div>

        </div>

    </section>

</main>

<script>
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
</script>

</body>
</html>
