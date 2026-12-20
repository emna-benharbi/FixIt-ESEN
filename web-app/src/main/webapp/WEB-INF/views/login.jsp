<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Connexion"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<section class="hero">
    <div class="container">
        <h1>Une panne sur le campus ?</h1>
        <p>Signalez-la en une minute et suivez sa résolution jusqu'à la clôture.</p>
    </div>
</section>

<div class="container login-zone">
    <section class="card login-card" aria-labelledby="titre-connexion">
        <h2 id="titre-connexion">Connexion</h2>

        <c:if test="${not empty erreur}">
            <p class="alert alert-error" role="alert"><c:out value="${erreur}"/></p>
        </c:if>

        <form method="post" action="<c:url value='/login'/>">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="field">
                <label for="email">Adresse e-mail</label>
                <input id="email" name="email" type="email" maxlength="254" required
                       autocomplete="username" placeholder="prenom.nom@esen.tn"
                       value="<c:out value='${param.email}'/>">
            </div>

            <div class="field">
                <label for="motDePasse">Mot de passe</label>
                <input id="motDePasse" name="motDePasse" type="password" maxlength="72" required
                       autocomplete="current-password">
            </div>

            <button type="submit" class="btn btn-orange btn-block">Se connecter</button>
        </form>

        <p class="login-alt">Pas encore de compte ? <a href="<c:url value='/register'/>">Créer un compte</a></p>
    </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>