<%@ page isErrorPage="true" %>
<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Erreur"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page">
    <section class="card erreur">
        <c:choose>
            <c:when test="${pageContext.errorData.statusCode == 403}">
                <h1>Accès refusé</h1>
                <p>Vous n'avez pas les droits nécessaires pour consulter cette page.</p>
            </c:when>
            <c:when test="${pageContext.errorData.statusCode == 404}">
                <h1>Page introuvable</h1>
                <p>La page demandée n'existe pas ou n'est plus disponible.</p>
            </c:when>
            <c:otherwise>
                <h1>Une erreur est survenue</h1>
                <p>Le traitement de votre demande a échoué. Réessayez dans quelques instants.</p>
            </c:otherwise>
        </c:choose>
        <a class="btn btn-blue" href="<c:url value='/'/>">Retour à l'accueil</a>
    </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>