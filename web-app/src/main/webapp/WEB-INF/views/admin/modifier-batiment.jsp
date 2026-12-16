
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Modifier un bâtiment - FixIt ESEN</title>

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
            <h2>Modifier un bâtiment</h2>
            <p class="breadcrumb">
                Administration / Bâtiments / Modifier
            </p>
        </div>
    </div>

    <c:if test="${not empty erreur}">
        <div class="alert alert-error" role="alert">
            <c:out value="${erreur}"/>
        </div>
    </c:if>

    <section class="add-building-card">

        <div class="add-building-header">
            <div class="building-icon">
                <span>🏢</span>
            </div>

            <div>
                <h2>Modifier le bâtiment</h2>
                <p>Modifiez les informations ci-dessous.</p>
            </div>
        </div>

        <div class="add-building-body">

            <form method="post"
                  action="<c:url value='/admin/batiments/modifier'/>"
                  novalidate>

                <input type="hidden"
                       name="id"
                       value="<c:out value='${batiment.id}'/>">

                <input type="hidden"
                       name="csrfToken"
                       value="<c:out value='${csrfToken}'/>">

                <!-- Nom -->
                <div class="form-group">

                    <label for="nom">
                        Nom du bâtiment <span>*</span>
                    </label>

                    <input type="text"
                           id="nom"
                           name="nom"
                           class="form-control"
                           placeholder="Ex : Bâtiment A"
                           maxlength="100"
                           value="<c:out value='${empty nom ? batiment.nom : nom}'/>"
                           required>

                    <c:if test="${not empty erreurNom}">
                        <small class="error-message" role="alert">
                            <c:out value="${erreurNom}"/>
                        </small>
                    </c:if>

                </div>

                <!-- Description -->
                <div class="form-group">

                    <label for="description">
                        Description
                    </label>

                    <textarea id="description"
                              name="description"
                              class="form-control"
                              rows="4"
                              maxlength="255"
                              placeholder="Description du bâtiment (optionnelle)..."><c:out value="${empty description ? batiment.description : description}"/></textarea>

                    <c:if test="${not empty erreurDescription}">
                        <small class="error-message" role="alert">
                            <c:out value="${erreurDescription}"/>
                        </small>
                    </c:if>

                </div>

                <div class="add-building-actions">

                    <a href="<c:url value='/admin/batiments'/>"
                       class="btn btn-secondary">
                        ← Retour à la liste
                    </a>

                    <button type="submit" class="btn btn-primary">
                        Enregistrer les modifications
                    </button>

                </div>

            </form>

        </div>

    </section>

</main>

</body>
</html>