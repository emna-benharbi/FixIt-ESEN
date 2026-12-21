<%@ tag body-content="empty" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ attribute name="valeur" required="false" type="java.lang.Object" %>
<c:choose>
    <c:when test="${empty valeur}">—</c:when>
    <c:otherwise>
        <c:set var="iso" value="${valeur}"/>
        <c:out value="${fn:substring(iso, 8, 10)}/${fn:substring(iso, 5, 7)}/${fn:substring(iso, 0, 4)} ${fn:substring(iso, 11, 16)}"/>
    </c:otherwise>
</c:choose>