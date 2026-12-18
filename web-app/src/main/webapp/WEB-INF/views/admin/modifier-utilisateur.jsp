
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Modifier un utilisateur - FixIt ESEN</title>

    <link rel="stylesheet" href="<c:url value='/assets/css/fixit-admin.css'/>">
</head>

<body>

<%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

<main class="page-content">

    <div class="page-title">
        <h2>Modifier un utilisateur</h2>
        <p>Accueil / Utilisateurs / Modifier</p>
    </div>

    <div class="content-card add-building-card">

        <div class="card-header add-building-header">
            <h3>Informations de l'utilisateur</h3>
        </div>

        <div class="card-body add-building-body">

            <!-- Erreur générale -->
            <c:if test="${not empty erreur}">
                <div class="alert alert-danger" role="alert">
                    <c:out value="${erreur}"/>
                </div>
            </c:if>

            <form method="post"
                  action="<c:url value='/admin/utilisateurs/modifier'/>"
                  novalidate>

                <input type="hidden"
                       name="csrfToken"
                       value="<c:out value='${csrfToken}'/>">

                <input type="hidden"
                       name="id"
                       value="<c:out value='${utilisateur.id}'/>">

                <!-- Nom -->
                <div class="form-group">
                    <label for="nom">Nom complet</label>

                    <input type="text"
                           id="nom"
                           name="nom"
                           class="form-control"
                           maxlength="100"
                           required
                           value="<c:out value='${empty nom ? utilisateur.nom : nom}'/>">

                    <c:if test="${not empty erreurNom}">
                        <span class="error-message">
                            <c:out value="${erreurNom}"/>
                        </span>
                    </c:if>
                </div>

                <!-- Email -->
                <div class="form-group">
                    <label for="email">Adresse email</label>

                    <input type="email"
                           id="email"
                           name="email"
                           class="form-control"
                           maxlength="150"
                           required
                           value="<c:out value='${empty email ? utilisateur.email : email}'/>">

                    <c:if test="${not empty erreurEmail}">
                        <span class="error-message">
                            <c:out value="${erreurEmail}"/>
                        </span>
                    </c:if>
                </div>

                <!-- Rôle : affichage uniquement -->
                <div class="form-group">
                    <label for="role">Rôle</label>

                    <input type="text"
                           id="role"
                           class="form-control"
                           value="<c:out value='${utilisateur.role}'/>"
                           disabled>
                </div>

                <!-- Spécialité : uniquement pour un technicien -->
                <c:if test="${utilisateur.role == 'TECHNICIEN'}">
                    <div class="form-group">
                        <label for="specialite">Spécialité</label>

                        <select id="specialite"
                                name="specialite"
                                class="form-control"
                                required>

                            <option value="">-- Choisir une spécialité --</option>

                            <c:forEach var="specialiteItem" items="${specialites}">
                                <option value="<c:out value='${specialiteItem}'/>"
                                    <c:if test="${empty specialite
                                        ? specialiteItem == utilisateur.specialite
                                        : specialiteItem == specialite}">
                                        selected
                                    </c:if>>
                                    <c:out value="${specialiteItem}"/>
                                </option>
                            </c:forEach>

                        </select>

                        <c:if test="${not empty erreurSpecialite}">
                            <span class="error-message">
                                <c:out value="${erreurSpecialite}"/>
                            </span>
                        </c:if>
                    </div>
                </c:if>

                <div class="add-building-actions">

                    <a href="<c:url value='/admin/utilisateurs'/>"
                       class="btn btn-secondary">
                        Annuler
                    </a>

                    <button type="submit" class="btn btn-primary">
                        Enregistrer les modifications
                    </button>

                </div>

            </form>

        </div>
    </div>

</main>
</body>
</html>
