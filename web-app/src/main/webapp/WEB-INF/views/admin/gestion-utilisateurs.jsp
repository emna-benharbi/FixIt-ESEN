<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">

    <title>Gestion des utilisateurs - FixIt ESEN</title>

    <link rel="stylesheet"
          href="<c:url value='/css/fixit-admin.css'/>">
</head>

<body>

<%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

<main class="page-content">

    <!-- En-tête -->
    <div class="card-header">
        <div>
            <h1 class="page-title">Gestion des utilisateurs</h1>
            <p class="breadcrumb">
                Administration / Gestion des utilisateurs
            </p>
        </div>
    </div>

    <!-- Messages -->
    <c:if test="${not empty succes}">
        <div class="alert alert-success" role="alert">
            <c:out value="${succes}"/>
        </div>
    </c:if>

    <c:if test="${not empty erreur}">
        <div class="alert alert-error" role="alert">
            <c:out value="${erreur}"/>
        </div>
    </c:if>

    <!-- Statistiques -->
    <section class="stats-container">

        <article class="content-card">
            <h3 class="card-title">Total utilisateurs</h3>
            <div class="card-body">
                <h2><c:out value="${totalUtilisateurs}"/></h2>
            </div>
        </article>

        <article class="content-card">
            <h3 class="card-title">Administrateurs</h3>
            <div class="card-body">
                <h2><c:out value="${totalAdmins}"/></h2>
            </div>
        </article>

        <article class="content-card">
            <h3 class="card-title">Techniciens</h3>
            <div class="card-body">
                <h2><c:out value="${totalTechniciens}"/></h2>
            </div>
        </article>

        <article class="content-card">
            <h3 class="card-title">Demandeurs</h3>
            <div class="card-body">
                <h2><c:out value="${totalDemandeurs}"/></h2>
            </div>
        </article>

    </section>

    <!-- Liste des utilisateurs -->
    <section class="content-card">

        <div class="card-header">
            <h2 class="card-title">Liste des utilisateurs</h2>
        </div>
        <!-- Recherche et filtre des utilisateurs -->
        <form method="get"
              action="<c:url value='/admin/utilisateurs'/>"
              class="search-form">

            <div>
                <label for="nom">Rechercher par nom</label>
                <input type="text"
                       id="nom"
                       name="nom"
                       placeholder="Exemple : Ahmed"
                       maxlength="100"
                       value="<c:out value='${nomRecherche}'/>">
            </div>

            <div>
                <label for="role">Filtrer par rôle</label>
                <select id="role" name="role">

                    <option value="TOUS"
                        ${empty roleRecherche or roleRecherche eq 'TOUS' ? 'selected' : ''}>
                        Tous les rôles
                    </option>

                    <option value="DEMANDEUR"
                        ${roleRecherche eq 'DEMANDEUR' ? 'selected' : ''}>
                        Demandeur
                    </option>

                    <option value="TECHNICIEN"
                        ${roleRecherche eq 'TECHNICIEN' ? 'selected' : ''}>
                        Technicien
                    </option>

                    <option value="ADMIN"
                        ${roleRecherche eq 'ADMIN' ? 'selected' : ''}>
                        Administrateur
                    </option>

                </select>
            </div>

            <button type="submit" class="btn btn-primary">
                Rechercher
            </button>

            <a href="<c:url value='/admin/utilisateurs'/>"
               class="btn btn-secondary">
                Réinitialiser
            </a>

        </form>
        <c:choose>

            <c:when test="${empty utilisateurs}">
                <p class="breadcrumb">
                    Aucun utilisateur enregistré.
                </p>
            </c:when>

            <c:otherwise>

                <div class="table-container">

                    <table class="data-table">

                        <thead>
                        <tr>
                            <th>Nom</th>
                            <th>Email</th>
                            <th>Rôle</th>
                            <th>Spécialité</th>
                            <th>État</th>
                            <th>Actions</th>
                        </tr>
                        </thead>

                        <tbody>

                        <c:forEach var="utilisateur" items="${utilisateurs}">

                            <tr>

                                <td>
                                    <c:out value="${utilisateur.nom}"/>
                                </td>

                                <td>
                                    <c:out value="${utilisateur.email}"/>
                                </td>

                                <td>
                                    <c:out value="${utilisateur.role}"/>
                                </td>

                                <td>
                                    <c:choose>
                                        <c:when test="${utilisateur.role eq 'TECHNICIEN'}">
                                            <c:out value="${utilisateur.specialite}"/>
                                        </c:when>
                                        <c:otherwise>
                                            -
                                        </c:otherwise>
                                    </c:choose>
                                </td>

                                <td>
                                    <c:choose>

                                        <c:when test="${utilisateur.etat eq 'ACTIF'}">
                                            <span class="equipement-status equipement-status-en-service">
                                                Actif
                                            </span>
                                        </c:when>

                                        <c:otherwise>
                                            <span class="equipement-status equipement-status-en-panne">
                                                Inactif
                                            </span>
                                        </c:otherwise>

                                    </c:choose>
                                </td>

                                <td>

                                    <div class="equipements-actions">

                                        <!-- Activation / Désactivation -->
                                        <c:if test="${utilisateur.role ne 'ADMIN' or utilisateur.etat eq 'ACTIF'}">

                                            <form method="post"
                                                  action="<c:url value='/admin/utilisateurs/etat'/>">

                                                <input type="hidden"
                                                       name="csrfToken"
                                                       value="<c:out value='${csrfToken}'/>">

                                                <input type="hidden"
                                                       name="id"
                                                       value="<c:out value='${utilisateur.id}'/>">

                                                <c:choose>

                                                    <c:when test="${utilisateur.etat eq 'ACTIF'}">

                                                        <input type="hidden"
                                                               name="etat"
                                                               value="INACTIF">

                                                        <button type="submit"
                                                                class="btn btn-danger"
                                                                onclick="return confirm('Désactiver ce compte ?');">
                                                            Désactiver
                                                        </button>

                                                    </c:when>

                                                    <c:otherwise>

                                                        <input type="hidden"
                                                               name="etat"
                                                               value="ACTIF">

                                                        <button type="submit"
                                                                class="btn btn-success">
                                                            Activer
                                                        </button>

                                                    </c:otherwise>

                                                </c:choose>

                                            </form>

                                        </c:if>
                                        <!-- Renvoyer l'invitation aux administrateurs inactifs -->
                                        <c:if test="${utilisateur.role eq 'ADMIN' and utilisateur.etat eq 'INACTIF'}">

                                            <form method="post"
                                                  action="<c:url value='/admin/utilisateurs/renvoyer-invitation'/>">

                                                <input type="hidden"
                                                       name="csrfToken"
                                                       value="<c:out value='${csrfToken}'/>">

                                                <input type="hidden"
                                                       name="id"
                                                       value="<c:out value='${utilisateur.id}'/>">

                                                <button type="submit" class="btn btn-primary">
                                                    Renvoyer l'invitation
                                                </button>

                                            </form>

                                        </c:if>

                                    </div>

                                </td>

                            </tr>

                        </c:forEach>

                        </tbody>

                    </table>

                </div>

            </c:otherwise>

        </c:choose>

    </section>

</main>

</body>
</html>
