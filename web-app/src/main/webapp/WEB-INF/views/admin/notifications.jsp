
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Historique des notifications - FixIt ESEN</title>

    <link rel="stylesheet"
          href="<c:url value='/assets/css/fixit-admin.css'/>">
    <link rel="stylesheet"
          href="<c:url value='/assets/css/notifications.css'/>">
</head>
<body>

<%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

<main class="main-content">
    <div class="page-header">
        <div>
            <h2>Historique des notifications</h2>
            <p>Consultation de toutes les notifications administrateur.</p>
        </div>
    </div>
    <form class="filtre-notifications"
          method="get"
          action="${pageContext.request.contextPath}/admin/notifications">

        <label for="statut">Filtrer par statut :</label>

        <select name="statut" id="statut">
            <option value="">Toutes</option>
            <option value="ANNULEE" ${param.statut eq 'ANNULEE' ? 'selected' : ''}>
                Annulées
            </option>
            <option value="TRAITEE" ${param.statut eq 'TRAITEE' ? 'selected' : ''}>
                Traitées
            </option>
            <option value="ACTIVE" ${param.statut eq 'ACTIVE' ? 'selected' : ''}>
                Actives
            </option>
        </select>

        <button type="submit" class="btn-filtrer">Filtrer</button>
    </form>
    <div class="notifications-history-card">

        <c:choose>
            <c:when test="${empty historiqueNotifications}">
                <p class="notification-empty">
                    Aucune notification enregistrée.
                </p>
            </c:when>

            <c:otherwise>
                <div class="table-responsive">
                    <table class="notifications-table">
                        <thead>
                        <tr>
                            <th>Message</th>
                            <th>Ticket</th>
                            <th>Date de notification</th>
                            <th>Date de traitement</th>
                            <th>Statut</th>
                        </tr>
                        </thead>

                        <tbody>
                        <c:forEach var="notification" items="${historiqueNotifications}">
                            <tr>
                                <td>
                                    <c:out value="${notification.message}"/>
                                </td>
                                <td>
                                    #<c:out value="${notification.ticket.id}"/>
                                </td>
                                <td>
                                        <c:out value="${notification.dateNotificationFormatee}"/>
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${not empty notification.dateTraitement}">
                                            <c:out value="${notification.dateTraitementFormatee}"/>

                                        </c:when>
                                        <c:otherwise>—</c:otherwise>
                                    </c:choose>
                                </td>
                                <td>
                                    <span class="notification-status
                                        ${notification.statut == 'TRAITEE' ? 'status-treated' : 'status-active'}">
                                        <c:out value="${notification.statut}"/>
                                    </span>
                                </td>
                            </tr>
                        </c:forEach>
                        </tbody>
                    </table>
                </div>
            </c:otherwise>
        </c:choose>

        <a href="<c:url value='/admin/dashboard'/>"
           class="back-dashboard-link">
            ← Retour au tableau de bord
        </a>

    </div>
</main>

</body>
</html>
