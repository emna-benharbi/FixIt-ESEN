
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Ajouter un bâtiment - FixIt ESEN</title>

    <link rel="stylesheet"
          href="<c:out value='${pageContext.request.contextPath}'/>/assets/css/fixit-admin.css">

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

    <%-- Menu horizontal commun à toutes les pages admin --%>
    <%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

    <main class="page-content">

        <div class="page-title">
            <div>
                <h2>Ajouter un bâtiment</h2>
                <p class="breadcrumb">Administration / Bâtiments / Ajouter</p>
            </div>
        </div>

        <%-- Message d'erreur générale --%>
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
                    <h2>Ajouter un Bâtiment</h2>
                    <p>Veuillez remplir les informations ci-dessous</p>
                </div>

            </div>

            <div class="add-building-body">

                <form method="post"
                      action="${pageContext.request.contextPath}/admin/batiments/ajouter"
                      novalidate>

                    <%-- Protection CSRF --%>
                    <input type="hidden"
                           name="csrfToken"
                           value="<c:out value='${csrfToken}'/>">

                    <%-- Nom du bâtiment --%>
                    <div class="form-group">

                        <label for="nom">
                            Nom du bâtiment <span>*</span>
                        </label>

                        <input
                            type="text"
                            id="nom"
                            name="nom"
                            class="form-control"
                            placeholder="Ex : Bâtiment A"
                            maxlength="100"
                            value="<c:out value='${nom}'/>"
                            required>

                        <c:if test="${not empty erreurNom}">
                            <small class="error-message" role="alert">
                                <c:out value="${erreurNom}"/>
                            </small>
                        </c:if>

                    </div>

                    <%-- Description --%>
                    <div class="form-group">

                        <label for="description">
                            Description
                        </label>

                        <textarea
                            id="description"
                            name="description"
                            class="form-control"
                            rows="4"
                            maxlength="255"
                            placeholder="Description du bâtiment (optionnelle)..."><c:out value="${description}"/></textarea>

                        <c:if test="${not empty erreurDescription}">
                            <small class="error-message" role="alert">
                                <c:out value="${erreurDescription}"/>
                            </small>
                        </c:if>

                    </div>

                    <%-- Boutons --%>
                    <div class="add-building-actions">

                        <a href="${pageContext.request.contextPath}/admin/batiments"
                           class="btn btn-secondary">
                            ← Retour à la liste
                        </a>

                        <button type="submit" class="btn btn-primary">
                            Enregistrer
                        </button>

                    </div>

                </form>

            </div>

        </section>

    </main>

</body>
</html>
