<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Mes tickets"/>
<c:set var="active" value="tickets"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page">
    <div class="page-head">
        <div>
            <h1>Mes tickets</h1>
            <p class="muted">Suivez l'avancement de vos signalements.</p>
        </div>
        <a class="btn btn-orange" href="<c:url value='/demandeur/tickets/nouveau'/>">Signaler une panne</a>
    </div>

    <section class="card" aria-label="Liste des tickets">
        <form class="filtre" method="get" action="<c:url value='/demandeur/tickets'/>">
            <label for="statut">Statut</label>
            <select id="statut" name="statut">
                <option value="">Tous</option>
                <option value="OUVERT"<c:if test="${statutFiltre == 'OUVERT'}"> selected</c:if>>Ouvert</option>
                <option value="EN_COURS"<c:if test="${statutFiltre == 'EN_COURS'}"> selected</c:if>>En cours</option>
                <option value="RESOLU"<c:if test="${statutFiltre == 'RESOLU'}"> selected</c:if>>Résolu</option>
                <option value="CLOTURE"<c:if test="${statutFiltre == 'CLOTURE'}"> selected</c:if>>Clôturé</option>
            </select>
            <button type="submit" class="btn btn-blue btn-small">Filtrer</button>
        </form>

        <c:choose>
            <c:when test="${empty tickets}">
                <p class="empty">Aucun ticket ne correspond à votre recherche.</p>
            </c:when>
            <c:otherwise>
                <div class="table-wrap">
                    <table>
                        <thead>
                            <tr>
                                <th scope="col">N°</th>
                                <th scope="col">Titre</th>
                                <th scope="col">Équipement</th>
                                <th scope="col">Lieu</th>
                                <th scope="col">Priorité</th>
                                <th scope="col">Statut</th>
                                <th scope="col">Créé le</th>
                                <th scope="col">Date limite</th>
                                <th scope="col">Actions</th>
                                <th scope="col">Chat</th>
                            </tr>
                        </thead>
                        <tbody>
                        <c:forEach var="t" items="${tickets}">
                            <tr>
                                <td><c:out value="${t.id}"/></td>
                                <td><a href="<c:url value='/demandeur/tickets/details'><c:param name='id' value='${t.id}'/></c:url>"><c:out value="${t.titre}"/></a></td>
                                <td><c:out value="${t.equipement.libelle}"/></td>
                                <td><c:out value="${t.equipement.salle.numero}"/> · <c:out value="${t.equipement.salle.batiment.nom}"/></td>
                                <td><fx:badgePriorite valeur="${t.priorite}"/></td>
                                <td><fx:badgeStatut valeur="${t.statut}"/></td>
                                <td><fx:dateHeure valeur="${t.dateCreation}"/></td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty t.dateLimite}">
                                            <fx:dateHeure valeur="${t.dateLimite}"/>
                                        </c:when>
                                        <c:otherwise>Non définie</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <c:if test="${modifiables.contains(t.id)}">
                                        <a class="btn btn-outline btn-small" href="<c:url value='/demandeur/tickets/modifier'><c:param name='id' value='${t.id}'/></c:url>">
                                        Modifier</a>
                                    </c:if>
                                </td>
                                <td>
                                    <a href="<c:url value='/commentaires'>
                                                <c:param name='ticketId' value='${t.id}'/>
                                             </c:url>"
                                       class="btn-chat">
                                        💬 Chat

                                        <c:if test="${nonLusParTicket[t.id] gt 0}">
                                            <span class="chat-count">
                                                <c:out value="${nonLusParTicket[t.id]}"/>
                                            </span>
                                        </c:if>
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>