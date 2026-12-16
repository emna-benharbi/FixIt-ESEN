
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Modifier une salle - FixIt ESEN</title>

    <link rel="stylesheet" href="<c:url value='/assets/css/fixit-admin.css'/>">

    <style>
        .error-message {
            display: block;
            color: #dc2626;
            font-size: 13px;
            margin-top: 6px;
            font-weight: 500;
        }
    </style>
</head>

<body>

<%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

<main class="page-content">

    <div class="page-title">
        <h2>Modifier une salle</h2>
        <p>Accueil / Salles / Modifier</p>
    </div>

    <div class="content-card add-building-card">

        <div class="card-header add-building-header">
            <h3>Informations de la salle</h3>
        </div>

        <div class="card-body add-building-body">

            <!-- Erreur générale : uniquement pour les erreurs techniques -->
            <c:if test="${not empty erreur}">
                <div class="alert alert-danger" role="alert">
                    <c:out value="${erreur}"/>
                </div>
            </c:if>

            <form method="post"
                  action="<c:url value='/admin/salles/modifier'/>"
                  novalidate>

                <input type="hidden"
                       name="csrfToken"
                       value="<c:out value='${csrfToken}'/>">

                <input type="hidden"
                       name="id"
                       value="<c:out value='${salle.id}'/>">

                <!-- Numéro -->
                <div class="form-group">
                    <label for="numero">Numéro de la salle</label>

                    <input type="text"
                           id="numero"
                           name="numero"
                           class="form-control"
                           maxlength="50"
                           required
                           value="<c:out value='${empty numero ? salle.numero : numero}'/>">

                    <c:if test="${not empty erreurNumero}">
                        <span class="error-message">
                            <c:out value="${erreurNumero}"/>
                        </span>
                    </c:if>
                </div>

                <!-- Bâtiment -->
                <div class="form-group">
                    <label for="batimentId">Bâtiment</label>

                    <select id="batimentId"
                            name="batimentId"
                            class="form-control"
                            required>

                        <c:forEach var="batiment" items="${batiments}">
                            <option value="<c:out value='${batiment.id}'/>"
                                <c:if test="${empty batimentId
                                    ? batiment.id == salle.batiment.id
                                    : batiment.id == batimentId}">
                                    selected
                                </c:if>>
                                <c:out value="${batiment.nom}"/>
                            </option>
                        </c:forEach>

                    </select>

                    <c:if test="${not empty erreurBatimentId}">
                        <span class="error-message">
                            <c:out value="${erreurBatimentId}"/>
                        </span>
                    </c:if>
                </div>

                <!-- Étage -->
                <div class="form-group">
                    <label for="etage">Étage</label>

                    <input type="number"
                           id="etage"
                           name="etage"
                           class="form-control"
                           min="0"
                           required
                           value="<c:out value='${empty etage ? salle.etage : etage}'/>">

                    <c:if test="${not empty erreurEtage}">
                        <span class="error-message">
                            <c:out value="${erreurEtage}"/>
                        </span>
                    </c:if>
                </div>

                <div class="add-building-actions">

                    <a href="<c:url value='/admin/salles'/>"
                       class="btn btn-secondary">
                        Annuler
                    </a>

                    <button type="submit" class="btn btn-primary">
                        Enregistrer les modifications
                    </button>

                </div>

            </form>

        </div>
    </div>

</main>
</body>
</html>
