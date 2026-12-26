<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Ticket ${ticket.id}"/>
<c:set var="active" value="tickets"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page">
    <p class="back"><a href="<c:url value='/demandeur/tickets'/>">Retour à mes tickets</a></p>

    <c:if test="${not empty errors.general}">
        <p class="alert alert-error" role="alert"><c:out value="${errors.general}"/></p>
    </c:if>

    <div class="page-head">
        <div>
            <h1>Ticket n° <c:out value="${ticket.id}"/> : <c:out value="${ticket.titre}"/></h1>
            <p><fx:badgeStatut valeur="${ticket.statut}"/> <fx:badgePriorite valeur="${ticket.priorite}"/></p>
        </div>
        <c:if test="${peutModifier}">
            <a class="btn btn-orange" href="<c:url value='/demandeur/tickets/modifier'><c:param name='id' value='${ticket.id}'/></c:url>">Modifier ce ticket</a>
        </c:if>
    </div>

    <div class="grid-2">
        <section class="card" aria-labelledby="t-infos">
            <h2 id="t-infos">Informations</h2>
            <dl class="infos">
                <dt>Équipement</dt>
                <dd><c:out value="${ticket.equipement.libelle}"/></dd>
                <dt>Lieu</dt>
                <dd><c:out value="${ticket.equipement.salle.numero}"/>, <c:out value="${ticket.equipement.salle.batiment.nom}"/></dd>
                <dt>Signalé le</dt>
                <dd><fx:dateHeure valeur="${ticket.dateCreation}"/></dd>

                <dt>Date limite</dt>
                <dd>
                    <c:choose>
                        <c:when test="${not empty ticket.dateLimite}">
                            <fx:dateHeure valeur="${ticket.dateLimite}"/>
                        </c:when>
                        <c:otherwise>Non définie</c:otherwise>
                    </c:choose>
                </dd>

                <dt>Résolu le</dt>
                <dd><fx:dateHeure valeur="${ticket.dateResolution}"/></dd>
                <dt>Technicien</dt>
                <dd>
                    <c:choose>
                        <c:when test="${empty ticket.technicien}">Pas encore assigné</c:when>
                        <c:otherwise><c:out value="${ticket.technicien.nom}"/></c:otherwise>
                    </c:choose>
                </dd>
            </dl>
            <h3>Description</h3>
            <p class="texte"><c:out value="${ticket.description}"/></p>
        </section>

        <section class="card" aria-labelledby="t-interventions">
            <h2 id="t-interventions">Suivi du traitement</h2>
            <c:choose>
                <c:when test="${empty interventions}">
                    <p class="empty">Aucune intervention enregistrée pour le moment.</p>
                </c:when>
                <c:otherwise>
                    <ul class="fil">
                        <c:forEach var="i" items="${interventions}">
                            <li>
                                <p class="fil-meta"><fx:dateHeure valeur="${i.dateDebut}"/> – <c:out value="${i.technicien.nom}"/></p>
                                <p class="texte"><c:out value="${i.rapport}"/></p>
                            </li>
                        </c:forEach>
                    </ul>
                </c:otherwise>
            </c:choose>
        </section>
    </div>

</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>