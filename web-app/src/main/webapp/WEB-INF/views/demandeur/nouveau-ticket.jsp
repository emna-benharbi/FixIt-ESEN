<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>
<c:set var="pageTitle" value="Signaler une panne"/>
<c:set var="active" value="nouveau"/>
<%@ include file="/WEB-INF/jspf/header.jspf" %>

<div class="container page page-narrow">
    <h1>Signaler une panne</h1>
    <p class="muted">La priorité et le délai d'intervention sont déterminés à partir du niveau d'urgence.</p>

    <section class="card" aria-label="Formulaire de signalement">
        <c:if test="${not empty errors.general}">
            <p class="alert alert-error" role="alert"><c:out value="${errors.general}"/></p>
        </c:if>

        <form method="post" action="<c:url value='/demandeur/tickets/nouveau'/>">
            <input type="hidden" name="_csrf" value="<c:out value='${sessionScope.csrfToken}'/>">

            <div class="field">
                <label for="equipement">Équipement concerné</label>
                <select id="equipement" name="equipement" required aria-invalid="${not empty errors.equipement}">
                    <option value="">Choisir un équipement…</option>
                    <c:forEach var="e" items="${equipements}">
                        <option value="<c:out value='${e.id}'/>"<c:if test="${param.equipement == e.id.toString()}"> selected</c:if>>
                            <fx:typeEquipement valeur="${e.type}"/> – <c:out value="${e.salle.numero}"/>, <c:out value="${e.salle.batiment.nom}"/> (n° <c:out value="${e.numeroSerie}"/>)
                        </option>
                    </c:forEach>
                </select>
                <c:if test="${not empty errors.equipement}"><p class="field-error"><c:out value="${errors.equipement}"/></p></c:if>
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
                <label for="urgence">Niveau d'urgence</label>
                <select id="urgence" name="urgence" required aria-invalid="${not empty errors.urgence}">
                    <option value="">Choisir…</option>
                    <option value="BLOQUANT"<c:if test="${param.urgence == 'BLOQUANT'}"> selected</c:if>>Bloquante : cours ou examen impossible</option>
                    <option value="ELEVEE"<c:if test="${param.urgence == 'ELEVEE'}"> selected</c:if>>Élevée : forte gêne</option>
                    <option value="NORMALE"<c:if test="${param.urgence == 'NORMALE'}"> selected</c:if>>Normale</option>
                    <option value="FAIBLE"<c:if test="${param.urgence == 'FAIBLE'}"> selected</c:if>>Faible : simple confort</option>
                </select>
                <c:if test="${not empty errors.urgence}"><p class="field-error"><c:out value="${errors.urgence}"/></p></c:if>
            </div>

            <div class="field">
                <label for="titre">Titre</label>
                <input id="titre" name="titre" type="text" maxlength="120" required
                       placeholder="Ex. : le vidéoprojecteur ne s'allume plus"
                       aria-invalid="${not empty errors.titre}"
                       value="<c:out value='${param.titre}'/>">
                <c:if test="${not empty errors.titre}"><p class="field-error"><c:out value="${errors.titre}"/></p></c:if>
            </div>

            <div class="field">
                <label for="description">Description</label>
                <textarea id="description" name="description" rows="5" maxlength="2000" required
                          aria-invalid="${not empty errors.description}"><c:out value="${param.description}"/></textarea>
                <c:if test="${not empty errors.description}"><p class="field-error"><c:out value="${errors.description}"/></p></c:if>
            </div>

            <div class="actions">
                <a class="btn btn-outline" href="<c:url value='/demandeur/dashboard'/>">Annuler</a>
                <button type="submit" class="btn btn-orange">Envoyer le signalement</button>
            </div>
        </form>
    </section>
</div>

<%@ include file="/WEB-INF/jspf/footer.jspf" %>