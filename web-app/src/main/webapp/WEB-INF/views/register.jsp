<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Créer un compte"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="hero">
    <div class="container">
        <h1>Rejoignez FixIt ESEN</h1>
        <p>Créez votre compte pour signaler une panne ou traiter les tickets.</p>
    </div>
</section>

<div class="container login-zone">
    <section class="card login-card" aria-labelledby="titre-inscription">
        <h2 id="titre-inscription">Créer un compte</h2>

        <c:if test="${not empty errors.general}">
            <p class="alert alert-error" role="alert"><c:out value="${errors.general}"/></p>
        </c:if>

        <form method="post" action="<c:url value='/register'/>">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="field">
                <label for="nom">Nom complet</label>
                <input id="nom" name="nom" type="text" maxlength="80" required autocomplete="name"
                       aria-invalid="${not empty errors.nom}"
                       value="<c:out value='${param.nom}'/>">
                <c:if test="${not empty errors.nom}"><p class="field-error"><c:out value="${errors.nom}"/></p></c:if>
            </div>

            <div class="field">
                <label for="email">Adresse e-mail</label>
                <input id="email" name="email" type="email" maxlength="254" required autocomplete="email"
                       placeholder="prenom.nom@esen.tn"
                       aria-invalid="${not empty errors.email}"
                       value="<c:out value='${param.email}'/>">
                <c:if test="${not empty errors.email}"><p class="field-error"><c:out value="${errors.email}"/></p></c:if>
            </div>

            <div class="field">
                <label for="role">Profil</label>
                <select id="role" name="role" required aria-invalid="${not empty errors.role}">
                    <option value="DEMANDEUR"<c:if test="${param.role != 'TECHNICIEN'}"> selected</c:if>>Demandeur (étudiant ou enseignant)</option>
                    <option value="TECHNICIEN"<c:if test="${param.role == 'TECHNICIEN'}"> selected</c:if>>Technicien</option>
                </select>
                <c:if test="${not empty errors.role}"><p class="field-error"><c:out value="${errors.role}"/></p></c:if>
            </div>

            <div class="field field-specialite<c:if test="${param.role == 'TECHNICIEN'}"> show</c:if>" id="bloc-specialite">
                <label for="specialite">Spécialité</label>
                <select id="specialite" name="specialite" aria-invalid="${not empty errors.specialite}">
                    <option value="">Choisir votre spécialité…</option>
                    <c:forEach var="s" items="${specialites}">
                        <option value="<c:out value='${s.name()}'/>"<c:if test="${param.specialite == s.name()}"> selected</c:if>><fx:typeEquipement valeur="${s}"/></option>
                    </c:forEach>
                </select>
                <p class="hint">Vous verrez les tickets des équipements de ce type.</p>
                <c:if test="${not empty errors.specialite}"><p class="field-error"><c:out value="${errors.specialite}"/></p></c:if>
            </div>

            <div class="field">
                <label for="motDePasse">Mot de passe</label>
                <input id="motDePasse" name="motDePasse" type="password" maxlength="72" required
                       autocomplete="new-password" aria-invalid="${not empty errors.motDePasse}">
                <p class="hint">8 à 72 caractères, avec au moins une lettre et un chiffre.</p>
                <c:if test="${not empty errors.motDePasse}"><p class="field-error"><c:out value="${errors.motDePasse}"/></p></c:if>
            </div>

            <div class="field">
                <label for="confirmation">Confirmer le mot de passe</label>
                <input id="confirmation" name="confirmation" type="password" maxlength="72" required
                       autocomplete="new-password" aria-invalid="${not empty errors.confirmation}">
                <c:if test="${not empty errors.confirmation}"><p class="field-error"><c:out value="${errors.confirmation}"/></p></c:if>
            </div>

            <button type="submit" class="btn btn-orange btn-block">Créer mon compte</button>
        </form>

        <p class="login-alt">Vous avez déjà un compte ? <a href="<c:url value='/login'/>">Se connecter</a></p>
    </section>
</div>

<script src="<c:url value='/js/register.js'/>"></script>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>