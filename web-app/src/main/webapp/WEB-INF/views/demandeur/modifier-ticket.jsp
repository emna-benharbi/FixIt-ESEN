<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Modifier le ticket"/>
<c:set var="active" value="tickets"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<%-- Après une erreur on réaffiche la saisie ; sinon les valeurs actuelles du ticket --%>
<c:set var="vEquip" value="${not empty errors ? param.equipement : ticket.equipement.id}"/>
<c:set var="vUrgence" value="${not empty errors ? param.urgence : urgenceActuelle}"/>
<c:set var="vTitre" value="${not empty errors ? param.titre : ticket.titre}"/>
<c:set var="vDescription" value="${not empty errors ? param.description : ticket.description}"/>
<c:set var="vDateLimite" value="${not empty errors ? param.dateLimite : dateLimiteSaisie}"/>
<div class="container page page-narrow">
    <p class="back"><a href="<c:url value='/demandeur/tickets/details'><c:param name='id' value='${ticket.id}'/></c:url>">Retour au ticket</a></p>
    <h1>Modifier le ticket n° <c:out value="${ticket.id}"/></h1>
    <p class="muted">Corrigez une erreur de saisie. La modification est possible tant que le ticket n'est pas pris en charge.</p>

    <section class="card" aria-label="Formulaire de modification">
        <c:if test="${not empty errors.general}">
            <p class="alert alert-error" role="alert"><c:out value="${errors.general}"/></p>
        </c:if>

        <form method="post" action="<c:url value='/demandeur/tickets/modifier'/>">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">
            <input type="hidden" name="ticketId" value="<c:out value='${ticket.id}'/>">

            <div class="field">
                <label for="equipement">Équipement concerné</label>
                <select id="equipement" name="equipement" required aria-invalid="${not empty errors.equipement}">
                    <option value="">Choisir un équipement…</option>
                    <c:forEach var="e" items="${equipements}">
                        <option value="<c:out value='${e.id}'/>"<c:if test="${fn:trim(vEquip) == fn:trim(e.id)}"> selected</c:if>>
                            <c:out value="${e.libelle}"/> – <c:out value="${e.salle.numero}"/>, <c:out value="${e.salle.batiment.nom}"/>
                        </option>
                    </c:forEach>
                </select>
                <c:if test="${not empty errors.equipement}"><p class="field-error"><c:out value="${errors.equipement}"/></p></c:if>
            </div>

            <div class="field">
                <label for="urgence">Niveau d'urgence</label>
                <select id="urgence" name="urgence" required aria-invalid="${not empty errors.urgence}">
                    <option value="">Choisir…</option>
                    <option value="BLOQUANT"<c:if test="${vUrgence == 'BLOQUANT'}"> selected</c:if>>Bloquante : cours ou examen impossible</option>
                    <option value="ELEVEE"<c:if test="${vUrgence == 'ELEVEE'}"> selected</c:if>>Élevée : forte gêne</option>
                    <option value="NORMALE"<c:if test="${vUrgence == 'NORMALE'}"> selected</c:if>>Normale</option>
                    <option value="FAIBLE"<c:if test="${vUrgence == 'FAIBLE'}"> selected</c:if>>Faible : simple confort</option>
                </select>
                <c:if test="${not empty errors.urgence}"><p class="field-error"><c:out value="${errors.urgence}"/></p></c:if>
            </div>

            <div class="field">
                <label for="dateLimite">Date et heure limites</label>
                <input id="dateLimite" name="dateLimite"
                       type="datetime-local" required
                       aria-invalid="${not empty errors.dateLimite}"
                       value="<c:out value='${vDateLimite}'/>">
                <c:if test="${not empty errors.dateLimite}">
                    <p class="field-error">
                        <c:out value="${errors.dateLimite}"/>
                    </p>
                </c:if>
            </div>
            <div class="field">
                <label for="titre">Titre</label>
                <input id="titre" name="titre" type="text" maxlength="120" required
                       aria-invalid="${not empty errors.titre}"
                       value="<c:out value='${vTitre}'/>">
                <c:if test="${not empty errors.titre}"><p class="field-error"><c:out value="${errors.titre}"/></p></c:if>
            </div>

            <div class="field">
                <label for="description">Description</label>
                <textarea id="description" name="description" rows="5" maxlength="2000" required
                          aria-invalid="${not empty errors.description}"><c:out value="${vDescription}"/></textarea>
                <c:if test="${not empty errors.description}"><p class="field-error"><c:out value="${errors.description}"/></p></c:if>
            </div>

            <div class="actions">
                <a class="btn btn-outline" href="<c:url value='/demandeur/tickets/details'><c:param name='id' value='${ticket.id}'/></c:url>">Annuler</a>
                <button type="submit" class="btn btn-orange">Enregistrer les modifications</button>
            </div>
        </form>
    </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>