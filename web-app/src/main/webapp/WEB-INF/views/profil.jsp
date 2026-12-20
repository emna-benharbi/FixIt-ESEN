<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Mon profil"/>
<c:set var="active" value="profil"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page page-narrow">
    <h1>Mon profil</h1>
    <p class="muted">
        Profil :
        <c:choose>
            <c:when test="${sessionScope.userRole == 'DEMANDEUR'}">Demandeur (étudiant ou enseignant)</c:when>
            <c:when test="${sessionScope.userRole == 'TECHNICIEN'}">Technicien</c:when>
            <c:otherwise>Administrateur</c:otherwise>
        </c:choose>
    </p>

    <c:if test="${not empty errors.general}">
        <p class="alert alert-error" role="alert"><c:out value="${errors.general}"/></p>
    </c:if>

    <section class="card" aria-labelledby="p-infos">
        <h2 id="p-infos">Mes informations</h2>
        <form method="post" action="<c:url value='/profil'/>">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="field">
                <label for="nom">Nom complet</label>
                <input id="nom" name="nom" type="text" maxlength="80" required autocomplete="name"
                       aria-invalid="${not empty errors.nom}"
                       value="<c:out value='${not empty param.nom ? param.nom : utilisateur.nom}'/>">
                <c:if test="${not empty errors.nom}"><p class="field-error"><c:out value="${errors.nom}"/></p></c:if>
            </div>

            <div class="field">
                <label for="email">Adresse e-mail</label>
                <input id="email" name="email" type="email" maxlength="254" required autocomplete="email"
                       aria-invalid="${not empty errors.email}"
                       value="<c:out value='${not empty param.email ? param.email : utilisateur.email}'/>">
                <c:if test="${not empty errors.email}"><p class="field-error"><c:out value="${errors.email}"/></p></c:if>
            </div>

            <div class="field">
                <label for="mdp-confirmation">Mot de passe actuel</label>
                <input id="mdp-confirmation" name="motDePasse" type="password" maxlength="72"
                       autocomplete="current-password" aria-invalid="${not empty errors.motDePasse}">
                <p class="hint">Obligatoire seulement si vous changez votre adresse e-mail.</p>
                <c:if test="${not empty errors.motDePasse}"><p class="field-error"><c:out value="${errors.motDePasse}"/></p></c:if>
            </div>

            <button type="submit" class="btn btn-orange">Enregistrer</button>
        </form>
    </section>

    <section class="card" aria-labelledby="p-mdp">
        <h2 id="p-mdp">Changer mon mot de passe</h2>
        <form method="post" action="<c:url value='/profil/mot-de-passe'/>">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="field">
                <label for="ancien">Mot de passe actuel</label>
                <input id="ancien" name="ancien" type="password" maxlength="72" required autocomplete="current-password">
                <c:if test="${not empty errors.ancien}"><p class="field-error"><c:out value="${errors.ancien}"/></p></c:if>
            </div>
            <div class="field">
                <label for="nouveau">Nouveau mot de passe</label>
                <input id="nouveau" name="nouveau" type="password" maxlength="72" required autocomplete="new-password">
                <p class="hint">8 à 72 caractères, avec au moins une lettre et un chiffre.</p>
                <c:if test="${not empty errors.nouveau}"><p class="field-error"><c:out value="${errors.nouveau}"/></p></c:if>
            </div>
            <div class="field">
                <label for="confirmation">Confirmer le nouveau mot de passe</label>
                <input id="confirmation" name="confirmation" type="password" maxlength="72" required autocomplete="new-password">
                <c:if test="${not empty errors.confirmation}"><p class="field-error"><c:out value="${errors.confirmation}"/></p></c:if>
            </div>
            <button type="submit" class="btn btn-orange">Enregistrer le mot de passe</button>
        </form>
    </section>

    <section class="card card-danger" aria-labelledby="p-desactiver">
        <h2 id="p-desactiver">Désactiver mon compte</h2>
        <p>Vous serez déconnecté et vous ne pourrez plus vous reconnecter. Seul un administrateur pourra réactiver votre compte. Vos tickets sont conservés.</p>
        <form method="post" action="<c:url value='/profil/desactiver'/>">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="field">
                <label for="mdp-desactivation">Mot de passe actuel</label>
                <input id="mdp-desactivation" name="motDePasse" type="password" maxlength="72" required autocomplete="current-password">
            </div>
            <div class="field">
                <label class="check" for="confirmer">
                    <input id="confirmer" name="confirmer" type="checkbox" value="oui" required>
                    Je confirme vouloir désactiver mon compte.
                </label>
                <c:if test="${not empty errors.desactivation}"><p class="field-error"><c:out value="${errors.desactivation}"/></p></c:if>
            </div>
            <button type="submit" class="btn btn-danger">Désactiver mon compte</button>
        </form>
    </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>