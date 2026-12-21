<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Mon profil"/>
<c:set var="active" value="profil"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page page-narrow">
    <h1>Mon profil</h1>

    <section class="card" aria-labelledby="p-infos">
        <h2 id="p-infos">Mes informations</h2>
        <dl class="infos">
            <dt>Nom</dt><dd><c:out value="${utilisateur.nom}"/></dd>
            <dt>Adresse e-mail</dt><dd><c:out value="${utilisateur.email}"/></dd>
            <dt>Profil</dt><dd>Demandeur (étudiant ou enseignant)</dd>
        </dl>
    </section>

    <section class="card" aria-labelledby="p-mdp">
        <h2 id="p-mdp">Changer mon mot de passe</h2>
        <form method="post" action="<c:url value='/demandeur/profil'/>">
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
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>