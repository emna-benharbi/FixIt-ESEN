<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ attribute name="valeur" required="true" type="java.lang.Object" %>
<c:choose>
    <c:when test="${valeur == 'PROJECTEUR'}">Vidéoprojecteur</c:when>
    <c:when test="${valeur == 'CLIMATISATION'}">Climatisation</c:when>
    <c:when test="${valeur == 'PC'}">Ordinateur</c:when>
    <c:otherwise>Autre équipement</c:otherwise>
</c:choose>