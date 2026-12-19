
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Activer mon compte - FixIt ESEN</title>

    <link rel="stylesheet"
                  href="<c:url value='/assets/css/fixit-admin.css'/>">
</head>
<body>

<div class="admin-create-container">

    <div class="admin-create-card">

        <h1>Activation du compte administrateur</h1>

        <p class="admin-create-description">
            Choisissez un mot de passe sécurisé pour activer votre compte FixIt ESEN.
        </p>

        <c:if test="${not empty erreur}">
            <div class="admin-create-error">
                <c:out value="${erreur}"/>
            </div>
        </c:if>

        <c:if test="${afficherFormulaire}">

            <form method="post"
                  action="<c:url value='/admin/activer-compte'/>"
                  class="admin-create-form">

                <input type="hidden" name="token"
                       value="<c:out value='${token}'/>">

                <input type="hidden" name="csrfToken"
                       value="<c:out value='${sessionScope.csrfTokenInvitationAdmin}'/>">

                <div class="admin-create-field">
                    <label for="motDePasse">Nouveau mot de passe</label>
                    <input type="password"
                           id="motDePasse"
                           name="motDePasse"
                           minlength="8"
                           maxlength="72"
                           autocomplete="new-password"
                           required>
                </div>

                <div class="admin-create-field">
                    <label for="confirmation">Confirmer le mot de passe</label>
                    <input type="password"
                           id="confirmation"
                           name="confirmation"
                           minlength="8"
                           maxlength="72"
                           autocomplete="new-password"
                           required>
                </div>

                <button type="submit" class="admin-create-submit">
                    Activer mon compte
                </button>

            </form>

        </c:if>

    </div>

</div>

</body>
</html>
