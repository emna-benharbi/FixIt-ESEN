

<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Ajouter une salle - FixIt ESEN</title>

    <link rel="stylesheet"
          href="<c:url value='/assets/css/fixit-admin.css'/>">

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
        <div>
            <h1>Ajouter une salle</h1>
            <p>Enregistrer une nouvelle salle dans un bâtiment.</p>
        </div>
    </div>

    <div class="breadcrumb">
        <a href="<c:url value='/admin/salles'/>">Salles</a>
        / <strong>Ajouter une salle</strong>
    </div>

    <!-- Erreur générale -->
    <c:if test="${not empty erreur}">
        <div class="alert alert-error" role="alert">
            <c:out value="${erreur}"/>
        </div>
    </c:if>

    <section class="content-card add-building-card">

        <div class="card-header add-building-header">
            <div class="building-icon">+</div>

            <div>
                <h2>Informations de la salle</h2>
                <p>Veuillez remplir les champs ci-dessous.</p>
            </div>
        </div>

        <div class="add-building-body">

            <form method="post"
                  action="<c:url value='/admin/salles/ajouter'/>"
                  novalidate>

                <input type="hidden"
                       name="csrfToken"
                       value="<c:out value='${csrfToken}'/>">

                <!-- Bâtiment -->
                <div class="form-group">

                    <label for="batimentId">Bâtiment *</label>

                    <select id="batimentId"
                            name="batimentId"
                            class="form-control"
                            required>

                        <option value="">-- Sélectionner un bâtiment --</option>

                        <c:forEach items="${batiments}" var="batiment">

                            <option value="<c:out value='${batiment.id}'/>"
                                <c:if test="${not empty batimentId
                                    and batimentId == batiment.id}">
                                    selected
                                </c:if>>

                                <c:out value="${batiment.nom}"/>

                            </option>

                        </c:forEach>

                    </select>

                    <c:if test="${not empty erreurBatimentId}">
                        <small class="error-message" role="alert">
                            <c:out value="${erreurBatimentId}"/>
                        </small>
                    </c:if>

                </div>

                <!-- Numéro -->
                <div class="form-group">

                    <label for="numero">Numéro de la salle *</label>

                    <input type="text"
                           id="numero"
                           name="numero"
                           class="form-control"
                           maxlength="50"
                           placeholder="Exemple : A101"
                           value="<c:out value='${numero}'/>"
                           required>

                    <c:if test="${not empty erreurNumero}">
                        <small class="error-message" role="alert">
                            <c:out value="${erreurNumero}"/>
                        </small>
                    </c:if>

                </div>

                <!-- Étage -->
                <div class="form-group">

                    <label for="etage">Étage *</label>

                    <input type="number"
                           id="etage"
                           name="etage"
                           class="form-control"
                           min="0"
                           placeholder="Exemple : 1"
                           value="<c:out value='${etage}'/>"
                           required>

                    <c:if test="${not empty erreurEtage}">
                        <small class="error-message" role="alert">
                            <c:out value="${erreurEtage}"/>
                        </small>
                    </c:if>

                </div>

                <!-- Boutons -->
                <div class="add-building-actions">

                    <a href="<c:url value='/admin/salles'/>"
                       class="btn btn-secondary">
                        Annuler
                    </a>

                    <button type="submit" class="btn btn-primary">
                        Ajouter la salle
                    </button>

                </div>

            </form>

        </div>

    </section>

</main>

</body>
</html>
