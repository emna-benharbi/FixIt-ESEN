<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Gestion des interventions - FixIt ESEN</title>

    <link rel="stylesheet"
          href="<c:url value='/assets/css/fixit-admin.css'/>">
</head>

<body class="inter" style="background: #f5f7fb">
    <%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>
<main class="interventions-page">

    <!-- En-tête -->
    <header class="interventions-header">
        <div>
            <h1>Gestion des interventions</h1>
            <p class="interventions-subtitle">
                FixIt ESEN · Administration
            </p>
        </div>
    </header>

    <!-- Informations du ticket -->
    <section class="interventions-ticket-info">
        <h2><c:out value="${ticket.titre}"/></h2>

        <p>
            <strong>Description :</strong>
            <c:out value="${ticket.description}"/>
        </p>
    </section>

    <!-- Statistiques -->
    <section class="interventions-stats">

        <div class="interventions-stat-card">
            <p>Total des interventions</p>
            <h2><c:out value="${fn:length(interventions)}"/></h2>
        </div>
    </section>

    <!-- Historique -->
    <section class="interventions-history">

        <div class="interventions-section-title">
            <h2>Historique des interventions</h2>

            <span class="interventions-count">
                <c:out value="${fn:length(interventions)}"/>
                intervention(s)
            </span>
        </div>

        <c:choose>

            <c:when test="${empty interventions}">
                <div class="interventions-empty-state">
                    <h3>Aucune intervention</h3>
                    <p>
                        Aucune intervention n'a encore été enregistrée
                        pour ce ticket.
                    </p>
                </div>
            </c:when>

            <c:otherwise>

                <c:forEach var="intervention" items="${interventions}">

                    <article class="intervention-card">

                        <!-- Informations principales -->
                        <div class="intervention-details">

                            <h3>
                                Intervention #
                                <c:out value="${intervention.id}"/>
                            </h3>

                            <p>
                                <strong>Début :</strong>
                                <c:out value="${requestScope['dateDebut_'.concat(intervention.id)]}"/>
                            </p>

                            <p>
                                <strong>Fin :</strong>

                                <c:choose>
                                    <c:when test="${intervention.dateFin != null}">
                                        <c:out value="${requestScope['dateFin_'.concat(intervention.id)]}"/>
                                    </c:when>

                                    <c:otherwise>
                                        Non terminée
                                    </c:otherwise>
                                </c:choose>
                            </p>

                            <p>
                                <strong>Technicien :</strong>
                                <c:out value="${intervention.technicien.nom}"/>
                            </p>

                        </div>

                        <!-- Rapport -->
                        <div class="intervention-report">

                            <strong>Rapport :</strong>

                            <c:choose>
                                <c:when test="${not empty intervention.rapport}">
                                    <p>
                                        <c:out value="${intervention.rapport}"/>
                                    </p>
                                </c:when>

                                <c:otherwise>
                                    <p>Aucun rapport enregistré.</p>
                                </c:otherwise>
                            </c:choose>

                        </div>

                        <!-- État calculé à partir de dateFin -->
                        <div class="intervention-status-container">

                            <c:choose>
                                <c:when test="${intervention.dateFin != null}">
                                    <span class="intervention-status intervention-status-done">
                                        Terminée
                                    </span>
                                </c:when>

                                <c:otherwise>
                                    <span class="intervention-status intervention-status-progress">
                                        En cours
                                    </span>
                                </c:otherwise>
                            </c:choose>

                        </div>

                    </article>

                </c:forEach>

            </c:otherwise>

        </c:choose>

    </section>

    <!-- Retour aux tickets -->
    <c:url var="ticketsUrl" value="/admin/tickets"/>

    <a href="<c:out value='${ticketsUrl}'/>"
       class="interventions-back-button">
        ← Retour aux tickets
    </a>

    <footer class="interventions-footer">
        FixIt ESEN - Administration
    </footer>

</main>

</body>
</html>
