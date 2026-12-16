
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestion des salles - FixIt ESEN</title>

    <link rel="stylesheet"
          href="<c:url value='/assets/css/fixit-admin.css'/>">
</head>

<body>

<%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

<main class="page-content">

    <div class="page-title">
        <div>
            <h2>Gestion des salles</h2>
            <h5>Consulter et gérer les salles de l'ESEN.</h5>
        </div>
    </div>

    <div class="breadcrumb">
        <span>Administration</span> / <strong>Salles</strong>
    </div>

    <!-- Messages -->
    <c:if test="${not empty succes}">
        <div class="alert alert-success">
            <c:out value="${succes}"/>
        </div>
    </c:if>

    <c:if test="${not empty erreur}">
        <div class="alert alert-error">
            <c:out value="${erreur}"/>
        </div>
    </c:if>

    <!-- Statistiques -->
    <div class="stats-container">

        <div class="content-card">
            <div class="card-header">
                <h3>Total des salles</h3>
            </div>
            <div class="card-body">
                <h2>
                    <c:out value="${totalSalles}"/>
                </h2>
            </div>
        </div>

        <div class="content-card">
            <div class="card-header">
                <h3>Bâtiments concernés</h3>
            </div>
            <div class="card-body">
                <h2>
                    <c:out value="${totalBatiments}"/>
                </h2>
            </div>
        </div>

    </div>

    <!-- Liste des salles -->
    <section class="content-card">

        <div class="card-header">
            <h2>Liste des salles</h2>
            <a href="<c:url value='/admin/salles/ajouter'/>"
                       class="btn btn-accent">
                        + Ajouter une salle
            </a>
        </div>

        <div class="card-body">

            <!-- Recherche et filtre -->
            <div class="filters-container">

                <input type="text"
                       id="rechercheSalle"
                       placeholder="Rechercher par numéro..."
                       class="form-control">

                <select id="filtreBatiment"
                        class="form-control">

                    <option value="">Tous les bâtiments</option>

                    <c:forEach items="${batiments}" var="batiment">
                        <option value="<c:out value='${batiment.id}'/>">
                            <c:out value="${batiment.nom}"/>
                        </option>
                    </c:forEach>

                </select>

            </div>

            <div class="table-container">

                <table class="data-table" id="tableSalles">

                    <thead>
                    <tr>
                        <th>Numéro</th>
                        <th>Bâtiment</th>
                        <th>Étage</th>
                        <th>Équipements</th>
                        <th>Actions</th>
                    </tr>
                    </thead>

                    <tbody>

                    <c:choose>

                        <c:when test="${empty salles}">
                            <tr>
                                <td colspan="5">
                                    Aucune salle enregistrée.
                                </td>
                            </tr>
                        </c:when>

                        <c:otherwise>

                            <c:forEach items="${salles}" var="salle">

                                <tr class="ligne-salle"
                                    data-batiment="<c:out value='${salle.batiment.id}'/>">

                                    <td>
                                        <strong>
                                            <c:out value="${salle.numero}"/>
                                        </strong>
                                    </td>

                                    <td>
                                        <c:out value="${salle.batiment.nom}"/>
                                    </td>

                                    <td>
                                        <c:out value="${salle.etage}"/>
                                    </td>

                                    <td>
                                        <c:out value="${equipementsParSalle[salle.id]}"/>
                                    </td>

                                    <td>
                                        <a class="btn btn-secondary"
                                           href="<c:url value='/admin/salles/modifier'>
                                                    <c:param name='id' value='${salle.id}'/>
                                                 </c:url>">
                                            Modifier
                                        </a>

                                        <form method="post"
                                              action="<c:url value='/admin/salles/supprimer'/>"
                                              style="display:inline;"
                                              onsubmit="return confirm('Voulez-vous vraiment supprimer cette salle ?');">

                                            <input type="hidden"
                                                   name="id"
                                                   value="<c:out value='${salle.id}'/>">

                                            <input type="hidden"
                                                   name="csrfToken"
                                                   value="<c:out value='${csrfTokenSupprimerSalle}'/>">

                                            <button type="submit"
                                                    class="btn btn-danger">
                                                Supprimer
                                            </button>

                                        </form>
                                    </td>

                                </tr>

                            </c:forEach>

                        </c:otherwise>

                    </c:choose>

                    </tbody>

                </table>

                <p id="aucunResultat" style="display:none;">
                    Aucune salle ne correspond à votre recherche.
                </p>

            </div>

        </div>

    </section>

</main>

<script>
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
</script>

</body>
</html>
