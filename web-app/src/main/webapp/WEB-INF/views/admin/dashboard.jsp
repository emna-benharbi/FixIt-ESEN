<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Dashboard - FixIt ESEN</title>

    <!-- Bibliothèque Chart.js -->
    <script src="<c:url value='/assets/js/vendor/chart.umd.min.js'/>"></script>

    <!-- CSS -->
    <link rel="stylesheet"
          href="<c:url value='/assets/css/fixit-admin.css'/>">
</head>


   <%@ include file="/WEB-INF/jspf/nav_admin.jspf" %>
    <main class="main-content">

        <!-- En-tête -->
        <div class="dashboard-header">
            <div>
               <c:if test="${not empty sessionScope.userNom}">
                   <h1 class="dashboard-welcome">
                       Bienvenue,
                       <span><c:out value="${sessionScope.userNom}"/></span>
                   </h1>
               </c:if>

                <h2>Tableau de bord</h2>
                <p>Vue générale de la maintenance au sein de l'ESEN.</p>
            </div>
            <div class="dashboard-notification">
                <button type="button"
                        class="notification-button notification-toggle"
                        aria-label="Afficher les notifications">

                    <span class="notification-bell">🔔</span>

                    <c:if test="${not empty notifications}">
                        <span class="notification-badge">
                            <c:out value="${notifications.size()}"/>
                        </span>
                    </c:if>
                </button>

                <div class="notification-dropdown">

                    <div class="notification-header">
                        Notifications
                    </div>

                    <c:choose>
                        <c:when test="${empty notifications}">
                            <p class="notification-empty">
                                Aucune notification active
                            </p>
                        </c:when>

                        <c:otherwise>
                            <c:forEach var="notification" items="${notifications}">
                                <div class="notification-item">
                                    <span class="notification-item-icon">🔔</span>

                                    <div class="notification-content">
                                        <p><c:out value="${notification.message}"/></p>

                                        <small class="notification-time"
                                               data-date="${notification.dateNotification}">
                                            Maintenant
                                        </small>
                                    </div>
                                </div>
                            </c:forEach>
                        </c:otherwise>
                    </c:choose>

                    <a href="<c:url value='/admin/notifications'/>"
                       class="notification-history">
                        Consulter l'historique des notifications
                    </a>

                </div>
            </div>
     </div>
        <!-- ==============================
             INDICATEURS PRINCIPAUX
        =============================== -->

        <section class="dashboard-kpis">

            <div class="kpi-card">
                <h3>Total des tickets</h3>
                <p class="kpi-value">
                    <c:out value="${totalTickets}"/>
                </p>
            </div>

            <div class="kpi-card">
                <h3>Tickets en retard</h3>
                <p class="kpi-value">
                    <c:out value="${ticketsEnRetard}"/>
                </p>
            </div>

            <div class="kpi-card">
                <h3>Respect du SLA</h3>
                <p class="kpi-value">
                    <c:out value="${tauxRespectSLA}"/> %
                </p>
            </div>

            <div class="kpi-card">
                <h3>Durée moyenne de résolution</h3>
                <p class="kpi-value">
                    <c:out value="${dureeMoyenneResolution}"/> h
                </p>
            </div>

        </section>


        <!-- ==============================
             STATISTIQUES DES INTERVENTIONS
        =============================== -->

        <section class="dashboard-kpis">

            <div class="kpi-card">
                <h3>Total des interventions</h3>
                <p class="kpi-value">
                    <c:out value="${totalInterventions}"/>
                </p>
            </div>

            <div class="kpi-card">
                <h3>Interventions terminées</h3>
                <p class="kpi-value">
                    <c:out value="${interventionsTerminees}"/>
                </p>
            </div>

            <div class="kpi-card">
                <h3>Interventions en cours</h3>
                <p class="kpi-value">
                    <c:out value="${interventionsEnCours}"/>
                </p>
            </div>

        </section>


        <!-- ==============================
             GRAPHIQUES
        =============================== -->

        <section class="dashboard-charts">

            <div class="chart-card">
                <h3>Répartition des tickets par statut</h3>
                <canvas id="ticketsStatutChart"></canvas>
            </div>

            <div class="chart-card">
                <h3>Répartition des tickets par priorité</h3>
                <canvas id="ticketsPrioriteChart"></canvas>
            </div>

            <div class="chart-card">
                <h3>État des équipements</h3>
                <canvas id="equipementsStatutChart"></canvas>
            </div>

            <div class="chart-card">
                <h3>Top 5 des équipements les plus signalés</h3>
                <canvas id="topEquipementsChart"></canvas>
            </div>

            <div class="chart-card">
                <h3>Top 5 des bâtiments les plus affectés</h3>
                <canvas id="topBatimentsChart"></canvas>
            </div>

            <div class="chart-card">
                <h3>Charge de travail des techniciens</h3>
                <canvas id="techniciensChart"></canvas>
            </div>

        </section>


        <!-- ==============================
             DONNÉES JSON POUR CHART.JS
        =============================== -->

        <div id="dashboard-data" hidden>

            <textarea id="data-tickets-statut"><c:out value="${ticketsParStatutJson}"/></textarea>

            <textarea id="data-tickets-priorite"><c:out value="${ticketsParPrioriteJson}"/></textarea>

            <textarea id="data-equipements-statut"><c:out value="${equipementsParStatutJson}"/></textarea>

            <textarea id="data-top-equipements"><c:out value="${top5EquipementsJson}"/></textarea>

            <textarea id="data-top-batiments"><c:out value="${top5BatimentsJson}"/></textarea>

            <textarea id="data-techniciens"><c:out value="${chargeTravailTechniciensJson}"/></textarea>

        </div>

    </main>
<script src="<c:url value='/assets/js/dashboard.js'/>"></script>
<script src="<c:url value='/assets/js/notifications.js'/>" defer></script>

</body>
</html>
