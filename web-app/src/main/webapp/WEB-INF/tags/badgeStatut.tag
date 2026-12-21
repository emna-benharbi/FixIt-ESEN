<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="valeur" required="true" type="java.lang.Object" %>
<c:choose>
    <c:when test="${valeur == 'OUVERT'}"><span class="badge s-ouvert">Ouvert</span></c:when>
    <c:when test="${valeur == 'EN_COURS'}"><span class="badge s-encours">En cours</span></c:when>
    <c:when test="${valeur == 'RESOLU'}"><span class="badge s-resolu">Résolu</span></c:when>
    <c:otherwise><span class="badge s-cloture">Clôturé</span></c:otherwise>
</c:choose>