
<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Mon profil"/>
<c:set var="active" value="profil"/>
<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Mon profil - FixIt ESEN</title>

    <link rel="stylesheet" href="<c:url value='/assets/css/profil-admin.css'/>">
</head>

<body>
<%@ include file="/WEB-INF/jspf/nav_admin.jspf" %>
<main class="profil-admin-content">

    <header class="profile-header">
        <h1>Mon profil</h1>
        <p>Gérez vos informations personnelles et la sécurité de votre compte.</p>
    </header>

    <c:if test="${not empty flash}">
        <div class="alert alert-success" role="status">
            <c:out value="${flash}"/>
        </div>
    </c:if>

    <!-- INFORMATIONS PERSONNELLES -->
    <section class="card profile-card">
        <h2>Informations personnelles</h2>
        <p class="section-description">
            Consultez et modifiez vos informations de compte.
        </p>

        <form method="post"
              action="<c:url value='/admin/profil'/>">

            <input type="hidden" name="_csrf"
                   value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="form-group">
                <label for="nom">Nom complet</label>
                <input type="text"
                       id="nom"
                       name="nom"
                       value="<c:out value='${utilisateur.nom}'/>"
                       required>
                <c:if test="${not empty errors.nom}">
                    <small class="error"><c:out value="${errors.nom}"/></small>
                </c:if>
            </div>

            <div class="form-group">
                <label for="email">Adresse e-mail</label>
                <input type="email"
                       id="email"
                       name="email"
                       value="<c:out value='${utilisateur.email}'/>"
                       required>
                <c:if test="${not empty errors.email}">
                    <small class="error"><c:out value="${errors.email}"/></small>
                </c:if>
            </div>
            <div class="form-group">
                <label for="mdp-confirmation">Mot de passe actuel</label>
                <input id="mdp-confirmation"
                       name="motDePasse"
                       type="password"
                       maxlength="72"
                       autocomplete="current-password"
                       aria-invalid="${not empty errors.motDePasseProfil}">

                <p class="hint">
                    Obligatoire seulement si vous changez votre adresse e-mail.
                </p>

                <c:if test="${not empty errors.motDePasseProfil}">
                    <small class="error">
                        <c:out value="${errors.motDePasseProfil}"/>
                    </small>
                </c:if>
            </div>
            <button type="submit" class="btn-primary">
                Enregistrer les modifications
            </button>
        </form>
    </section>

    <!-- CHANGEMENT DU MOT DE PASSE -->
    <section class="card profile-card">
        <h2>Sécurité du compte</h2>
        <p class="section-description">
            Modifiez régulièrement votre mot de passe pour protéger votre compte.
        </p>

        <form method="post"
              action="<c:url value='/admin/profil/mot-de-passe'/>">

            <input type="hidden" name="_csrf"
                   value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="form-group">
                <label for="ancien">Mot de passe actuel</label>
                <input type="password"
                       id="ancien"
                       name="ancien"
                       autocomplete="current-password"
                       required>
                <c:if test="${not empty errors.ancien}">
                    <small class="error"><c:out value="${errors.ancien}"/></small>
                </c:if>
            </div>

            <div class="form-group">
                <label for="nouveau">Nouveau mot de passe</label>
                <input type="password"
                       id="nouveau"
                       name="nouveau"
                       autocomplete="new-password"
                       required>
                <c:if test="${not empty errors.nouveau}">
                    <small class="error"><c:out value="${errors.nouveau}"/></small>
                </c:if>
            </div>

            <div class="form-group">
                <label for="confirmation">Confirmer le nouveau mot de passe</label>
                <input type="password"
                       id="confirmation"
                       name="confirmation"
                       autocomplete="new-password"
                       required>
                <c:if test="${not empty errors.confirmation}">
                    <small class="error"><c:out value="${errors.confirmation}"/></small>
                </c:if>
            </div>

            <button type="submit" class="btn-primary">
                Modifier le mot de passe
            </button>
        </form>
    </section>

    <!-- DESACTIVATION DU COMPTE -->
    <section class="card danger-card">
        <h2>Désactivation du compte</h2>
        <p>
            Cette action désactive votre compte administrateur et met fin à votre session.
        </p>

        <form method="post"
              action="<c:url value='/admin/profil/desactiver'/>"
              id="form-desactivation">

            <input type="hidden" name="_csrf"
                   value="<c:out value='${sessionScope.csrfToken}'/>">

            <input type="hidden" name="confirmer" value="oui">

            <div class="form-group">
                <label for="motDePasse">Confirmez votre mot de passe</label>
                <input type="password"
                       id="motDePasse"
                       name="motDePasse"
                       autocomplete="current-password"
                       required>
                <c:if test="${not empty errors.motDePasse}">
                    <small class="error"><c:out value="${errors.motDePasse}"/></small>
                </c:if>
            </div>

            <c:if test="${not empty errors.desactivation}">
                <small class="error"><c:out value="${errors.desactivation}"/></small>
            </c:if>

            <button type="submit" class="btn-danger">
                Désactiver mon compte
            </button>
        </form>
    </section>

</main>

<script src="<c:url value='/assets/js/profil-admin.js'/>" defer></script>
</body>
</html>
