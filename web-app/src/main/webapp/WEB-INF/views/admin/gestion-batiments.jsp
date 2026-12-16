
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Gestion des bâtiments - FixIt ESEN</title>

    <link rel="stylesheet"
          href="<c:out value='${pageContext.request.contextPath}'/>/assets/css/fixit-admin.css">
</head>

<body>

    <%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

    <main class="page-content">

        <!-- Titre de la page -->
        <div class="page-title">
            <div>
                <h2>Gestion des bâtiments</h2>
                <p class="breadcrumb">
                    Administration / Bâtiments
                </p>
            </div>
        </div>

        <!-- Messages de retour -->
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
                    <h3 class="card-title">Total bâtiments</h3>
                </div>

                <div class="stat-value">
                    <c:out value="${totalBatiments != null ? totalBatiments : 0}"/>
                </div>
            </div>

            <div class="content-card">
                <div class="card-header">
                    <h3 class="card-title">Total salles</h3>
                </div>

                <div class="stat-value">
                    <c:out value="${totalSalles != null ? totalSalles : 0}"/>
                </div>
            </div>

        </div>

        <!-- Liste des bâtiments -->
        <section class="content-card">

            <div class="card-header">
                <h3 class="card-title">Liste des bâtiments</h3>

                <c:url var="ajouterUrl" value="/admin/batiments/ajouter"/>

                <a href="<c:out value='${ajouterUrl}'/>"
                   class="btn btn-accent">
                    + Ajouter un bâtiment
                </a>
            </div>

            <!-- Recherche -->
            <div class="form-group">
                <input type="search"
                       id="searchBatiment"
                       class="form-control"
                       placeholder="Rechercher un bâtiment..."
                       aria-label="Rechercher un bâtiment">
            </div>

            <!-- Tableau -->
            <div class="table-container">

                <table class="data-table" id="tableBatiments">

                    <thead>
                        <tr>
                            <th>ID</th>
                            <th>Nom du bâtiment</th>
                            <th>Description</th>
                            <th>Nombre de salles</th>
                            <th>Actions</th>
                        </tr>
                    </thead>

                    <tbody>

                        <c:choose>

                            <c:when test="${not empty batiments}">

                                <c:forEach var="batiment" items="${batiments}">

                                    <tr>

                                        <td>
                                            <c:out value="${batiment.id}"/>
                                        </td>

                                        <td>
                                            <c:out value="${batiment.nom}"/>
                                        </td>

                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty batiment.description}">
                                                    <c:out value="${batiment.description}"/>
                                                </c:when>
                                                <c:otherwise>
                                                    -
                                                </c:otherwise>
                                            </c:choose>
                                        </td>

                                        <td>
                                            <c:out value="${sallesParBatiment[batiment.id] != null ? sallesParBatiment[batiment.id] : 0}"/>
                                        </td>

                                        <td>

                                            <!-- Modifier -->
                                            <c:url var="modifierUrl"
                                                   value="/admin/batiments/modifier">
                                                <c:param name="id"
                                                         value="${batiment.id}"/>
                                            </c:url>

                                            <a href="<c:out value='${modifierUrl}'/>"
                                               class="btn btn-secondary">
                                                Modifier
                                            </a>

                                            <!-- Supprimer -->
                                            <c:url var="supprimerUrl"
                                                   value="/admin/batiments/supprimer"/>

                                            <form method="post"
                                                  action="<c:out value='${supprimerUrl}'/>"
                                                  style="display:inline;">

                                                <input type="hidden"
                                                       name="id"
                                                       value="<c:out value='${batiment.id}'/>">

                                                <!-- Token CSRF -->
                                                <input type="hidden"
                                                       name="csrfToken"
                                                       value="<c:out value='${csrfToken}'/>">

                                                <button type="submit"
                                                        class="btn btn-danger"
                                                        onclick="return confirm('Voulez-vous vraiment supprimer ce bâtiment ?');">
                                                    Supprimer
                                                </button>

                                            </form>

                                        </td>

                                    </tr>

                                </c:forEach>

                            </c:when>

                            <c:otherwise>

                                <tr id="emptyRow">
                                    <td colspan="5">
                                        Aucun bâtiment disponible.
                                    </td>
                                </tr>

                            </c:otherwise>

                        </c:choose>

                    </tbody>

                </table>

            </div>

        </section>

    </main>

    <!-- Recherche dynamique -->
    <script>
        "use strict";

        const searchInput = document.getElementById("searchBatiment");
        const tableBody = document.querySelector("#tableBatiments tbody");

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

                row.style.display = rowText.includes(searchValue)
                    ? ""
                    : "none";
            });
        });
    </script>

</body>
</html>
