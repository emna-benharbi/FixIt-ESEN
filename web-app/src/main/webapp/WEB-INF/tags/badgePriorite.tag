<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="valeur" required="true" type="java.lang.Object" %>
<c:choose>
    <c:when test="${valeur == 'CRITIQUE'}"><span class="badge p-critique">Critique</span></c:when>
    <c:when test="${valeur == 'HAUTE'}"><span class="badge p-haute">Haute</span></c:when>
    <c:when test="${valeur == 'MOYENNE'}"><span class="badge p-moyenne">Moyenne</span></c:when>
    <c:otherwise><span class="badge p-basse">Basse</span></c:otherwise>
</c:choose>