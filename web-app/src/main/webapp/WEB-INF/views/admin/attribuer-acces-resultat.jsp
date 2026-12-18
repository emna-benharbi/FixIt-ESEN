<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Confirmation accès ADMIN - FixIt ESEN</title>

    <link rel="stylesheet"
          href="<c:out value='${pageContext.request.contextPath}'/>/assets/css/fixit-admin.css">
</head>

<body>

<%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

<main class="page-content">

    <div class="breadcrumb">
        Administration / Gestion des utilisateurs / Confirmation
    </div>

    <h1 class="page-title">Confirmer l'accès administrateur</h1>

    <div class="content-card">

        <div class="card-header">
            <h2 class="card-title">Vérification de l'utilisateur</h2>
        </div>

        <div class="card-body">

            <c:if test="${not empty erreur}">
                <p class="alert alert-error">
                    <c:out value="${erreur}"/>
                </p>
            </c:if>
            <c:if test="${not empty succes}">
                <p class="alert alert-success">
                    <c:out value="${succes}"/>
                </p>
            </c:if>
            <c:choose>

                <c:when test="${not empty utilisateur}">

                    <p style ="color :red">Vérifiez les informations avant d'accorder l'accès.</p>

                    <div class="form-group">
                        <label>Nom</label>
                        <p><c:out value="${utilisateur.nom}"/></p>
                    </div>

                    <div class="form-group">
                        <label>Email</label>
                        <p><c:out value="${utilisateur.email}"/></p>
                    </div>

                    <form method="post"
                          action="<c:url value='/admin/utilisateurs/attribuer'/>">

                        <input type="hidden"
                               name="csrfToken"
                               value="<c:out value='${csrfToken}'/>">

                        <input type="hidden"
                               name="id"
                               value="<c:out value='${utilisateur.id}'/>">

                        <div class="equipements-actions">

                            <button type="submit" class="btn btn-accent">
                                Confirmer l'accès ADMIN
                            </button>

                            <a href="<c:url value='/admin/utilisateurs'/>"
                               class="btn btn-secondary">
                                Annuler
                            </a>

                        </div>

                    </form>

                </c:when>

                <c:otherwise>

                    <a href="<c:url value='/admin/utilisateurs'/>"
                       class="btn btn-secondary">
                        Retour
                    </a>

                </c:otherwise>

            </c:choose>

        </div>

    </div>

</main>

</body>
</html>

