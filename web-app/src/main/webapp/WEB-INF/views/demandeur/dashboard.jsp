<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Tableau de bord"/>
<c:set var="active" value="dashboard"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page">
    <div class="page-head">
        <div>
            <h1>Bonjour, <c:out value="${sessionScope.userNom}"/></h1>
            <p class="muted">Voici l'état de vos signalements.</p>
        </div>
        <a class="btn btn-orange" href="<c:url value='/demandeur/tickets/nouveau'/>">Signaler une panne</a>
    </div>

    <ul class="stats">
        <li class="stat"><span class="stat-num"><c:out value="${stats.OUVERT}"/></span><span class="stat-label">Ouverts</span></li>
        <li class="stat"><span class="stat-num"><c:out value="${stats.EN_COURS}"/></span><span class="stat-label">En cours</span></li>
        <li class="stat"><span class="stat-num"><c:out value="${stats.RESOLU}"/></span><span class="stat-label">Résolus</span></li>
        <li class="stat"><span class="stat-num"><c:out value="${stats.CLOTURE}"/></span><span class="stat-label">Clôturés</span></li>
    </ul>

    <section class="card" aria-labelledby="titre-recents">
        <h2 id="titre-recents">Derniers tickets</h2>
        <c:choose>
            <c:when test="${empty recents}">
                <p class="empty">Vous n'avez encore signalé aucune panne.
                    <a href="<c:url value='/demandeur/tickets/nouveau'/>">Signaler une panne</a></p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead>
                        <tr><th scope="col">N°</th><th scope="col">Titre</th><th scope="col">Lieu</th>
                            <th scope="col">Priorité</th><th scope="col">Statut</th><th scope="col">Créé le</th></tr>
                        </thead>
                        <tbody>
                        <c:forEach var="t" items="${recents}">
                            <tr>
                                <td><c:out value="${t.id}"/></td>
                                <td><a href="<c:url value='/demandeur/tickets/details'><c:param name='id' value='${t.id}'/></c:url>"><c:out value="${t.titre}"/></a></td>
                                <td><c:out value="${t.equipement.salle.numero}"/> · <c:out value="${t.equipement.salle.batiment.nom}"/></td>
                                <td><fx:badgePriorite valeur="${t.priorite}"/></td>
                                <td><fx:badgeStatut valeur="${t.statut}"/></td>
                                <td><fx:dateHeure valeur="${t.dateCreation}"/></td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
                <p class="more"><a href="<c:url value='/demandeur/tickets'/>">Voir tous mes tickets</a></p>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>