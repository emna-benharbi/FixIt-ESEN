<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Créer un administrateur - FixIt ESEN</title>

    <link rel="stylesheet"
              href="<c:url value='/assets/css/fixit-admin.css'/>">
    <link rel="stylesheet"
                  href="<c:url value='/assets/css/style.css'/>">
</head>

<body>

<div class="admin-create-container">

    <div class="admin-create-card">
      <div class="dashboard-page">
        <img src="<c:url value='/assets/image/logo-esen.png'/>"
                         alt="Logo ESEN" class="logo">
        <h1>Créer un compte administrateur</h1>
      </div>
        <p class="admin-create-description">
            Remplissez les informations pour envoyer une invitation
            au nouvel administrateur.
        </p>

        <c:if test="${not empty erreur}">
            <div class="admin-create-error">
                <c:out value="${erreur}"/>
            </div>
        </c:if>

        <form method="post"
              action="<c:url value='/admin/utilisateurs/creer-admin'/>"
              class="admin-create-form">

            <input type="hidden" name="csrfToken"
                   value="<c:out value='${sessionScope.csrfTokenUtilisateurs}'/>">

            <div class="admin-create-field">
                <label for="nom">Nom complet</label>
                <input type="text" id="nom" name="nom"
                       value="<c:out value='${nomSaisi}'/>"
                       maxlength="100" required>
            </div>

            <div class="admin-create-field">
                <label for="email">Adresse email</label>
                <input type="email" id="email" name="email"
                       value="<c:out value='${emailSaisi}'/>"
                       maxlength="150" required>
            </div>

            <button type="submit" class="admin-create-submit">
                Envoyer l'invitation
            </button>

        </form>

        <a href="<c:url value='/admin/dashboard'/>"
           class="admin-create-back">
            Retour au dashboard
        </a>

    </div>

</div>

</body>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</html>
