
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Attribuer les droits ADMIN - FixIt ESEN</title>
    <link rel="stylesheet"
              href="<c:out value='${pageContext.request.contextPath}'/>/assets/css/fixit-admin.css">
</head>
<body>

<%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

<main class="page-content page-attribution">

    <div class="breadcrumb" style="color:black">
        Administration / Gestion des utilisateurs / Attribuer les droits
    </div>

    <h1 class="page-title">Donner accès à l'administration</h1>

    <div class="content-card">

        <div class="card-header">
            <h2 class="card-title">Vérifier l'utilisateur</h2>
        </div>

        <div class="card-body">

            <h4>
                Saisissez l'adresse email d'un utilisateur déjà inscrit
                pour vérifier son compte.
            </h4>

            <form method="post"
                  action="<c:url value='/admin/utilisateurs/verifier'/>">

                <input type="hidden"
                       name="csrfToken"
                       value="<c:out value='${csrfToken}'/>">

                <div class="form-group">

                    <label for="email" style="color:red">Adresse email</label>

                    <input type="email"
                           id="email"
                           name="email"
                           class="form-control"
                           placeholder="exemple@esen.tn"
                           value="<c:out value='${emailSaisi}'/>"
                           required>

                    <c:if test="${not empty erreurEmail}">
                        <p class="alert alert-error">
                            <c:out value="${erreurEmail}"/>
                        </p>
                    </c:if>

                </div>

                <div class="equipements-actions">

                    <button type="submit" class="btn btn-accent">
                        Vérifier l'utilisateur
                    </button>

                    <a href="<c:url value='/admin/utilisateurs'/>"
                       class="btn btn-secondary">
                        Annuler
                    </a>

                </div>

            </form>

        </div>

    </div>

</main>

</body>
</html>
