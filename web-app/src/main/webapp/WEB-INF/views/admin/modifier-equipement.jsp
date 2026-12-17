
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Modifier un équipement - FixIt ESEN</title>

    <link rel="stylesheet"
          href="<c:url value='/assets/css/fixit-admin.css'/>">
</head>

<body>

<%@ include file="/WEB-INF/views/includes/menu-admin.jspf" %>

<main class="page-content">

    <div class="page-title">
        <div>
            <h2>Modifier un équipement</h2>
            <h5>Mettre à jour les informations de l'équipement.</h5>
        </div>
    </div>

    <div class="breadcrumb">
        Administration /
        <a href="<c:url value='/admin/equipements'/>">Équipements</a> /
        <strong>Modifier</strong>
    </div>

    <section class="equipement-form-card">

        <div class="content-card">

            <div class="card-header">
                <h2 class="card-title">Informations de l'équipement</h2>
            </div>

            <form method="post"
                  action="<c:url value='/admin/equipements/modifier'/>"
                  novalidate>

                <!-- Identifiant -->
                <input type="hidden"
                       name="id"
                       value="<c:out value='${equipement.id}'/>">

                <!-- Protection CSRF -->
                <input type="hidden"
                       name="csrfToken"
                       value="<c:out value='${csrfToken}'/>">

                <!-- Salle -->
                <div class="form-group">

                    <label for="salleId" class="form-label">
                        Salle <span>*</span>
                    </label>

                    <select id="salleId"
                            name="salleId"
                            class="form-control">

                        <option value="">-- Sélectionner une salle --</option>

                        <c:forEach items="${salles}" var="salle">

                            <option value="<c:out value='${salle.id}'/>"
                                <c:choose>
                                    <c:when test="${not empty ancienSalleId}">
                                        <c:if test="${salle.id == ancienSalleId}">
                                            selected
                                        </c:if>
                                    </c:when>
                                    <c:otherwise>
                                        <c:if test="${salle.id == equipement.salle.id}">
                                            selected
                                        </c:if>
                                    </c:otherwise>
                                </c:choose>>

                                <c:out value="${salle.numero}"/> -
                                <c:out value="${salle.batiment.nom}"/>

                            </option>

                        </c:forEach>

                    </select>

                    <c:if test="${not empty erreurs.salleId}">
                        <span class="error-message">
                            <c:out value="${erreurs.salleId}"/>
                        </span>
                    </c:if>

                </div>

                <!-- Libellé -->
                <div class="form-group">

                    <label for="libelle" class="form-label">
                        Libellé <span>*</span>
                    </label>

                    <input type="text"
                           id="libelle"
                           name="libelle"
                           class="form-control"
                           maxlength="150"
                           value="<c:out value='${empty ancienLibelle ? equipement.libelle : ancienLibelle}'/>"
                           placeholder="Exemple : Vidéoprojecteur Epson">

                    <c:if test="${not empty erreurs.libelle}">
                        <span class="error-message">
                            <c:out value="${erreurs.libelle}"/>
                        </span>
                    </c:if>

                </div>

                <!-- Type -->
                <div class="form-group">

                    <label for="type" class="form-label">
                        Type d'équipement <span>*</span>
                    </label>

                    <select id="type"
                            name="type"
                            class="form-control">

                        <option value="">-- Sélectionner un type --</option>

                        <option value="PROJECTEUR"
                            <c:choose>
                                <c:when test="${not empty ancienType}">
                                    <c:if test="${ancienType == 'PROJECTEUR'}">
                                        selected
                                    </c:if>
                                </c:when>
                                <c:otherwise>
                                    <c:if test="${equipement.type == 'PROJECTEUR'}">
                                        selected
                                    </c:if>
                                </c:otherwise>
                            </c:choose>>
                            Projecteur
                        </option>

                        <option value="CLIMATISATION"
                            <c:choose>
                                <c:when test="${not empty ancienType}">
                                    <c:if test="${ancienType == 'CLIMATISATION'}">
                                        selected
                                    </c:if>
                                </c:when>
                                <c:otherwise>
                                    <c:if test="${equipement.type == 'CLIMATISATION'}">
                                        selected
                                    </c:if>
                                </c:otherwise>
                            </c:choose>>
                            Climatisation
                        </option>

                        <option value="PC"
                            <c:choose>
                                <c:when test="${not empty ancienType}">
                                    <c:if test="${ancienType == 'PC'}">
                                        selected
                                    </c:if>
                                </c:when>
                                <c:otherwise>
                                    <c:if test="${equipement.type == 'PC'}">
                                        selected
                                    </c:if>
                                </c:otherwise>
                            </c:choose>>
                            PC
                        </option>

                        <option value="AUTRE"
                            <c:choose>
                                <c:when test="${not empty ancienType}">
                                    <c:if test="${ancienType == 'AUTRE'}">
                                        selected
                                    </c:if>
                                </c:when>
                                <c:otherwise>
                                    <c:if test="${equipement.type == 'AUTRE'}">
                                        selected
                                    </c:if>
                                </c:otherwise>
                            </c:choose>>
                            Autre
                        </option>

                    </select>

                    <c:if test="${not empty erreurs.type}">
                        <span class="error-message">
                            <c:out value="${erreurs.type}"/>
                        </span>
                    </c:if>

                </div>

                <!-- Numéro de série -->
                <div class="form-group">

                    <label for="numeroSerie" class="form-label">
                        Numéro de série
                    </label>

                    <input type="text"
                           id="numeroSerie"
                           name="numeroSerie"
                           class="form-control"
                           maxlength="100"
                           value="<c:out value='${empty ancienNumeroSerie ? equipement.numeroSerie : ancienNumeroSerie}'/>"
                           placeholder="Numéro de série (facultatif)">

                    <c:if test="${not empty erreurs.numeroSerie}">
                        <span class="error-message">
                            <c:out value="${erreurs.numeroSerie}"/>
                        </span>
                    </c:if>

                </div>

                <!-- Boutons -->
                <div class="equipement-form-actions">

                    <a href="<c:url value='/admin/equipements'/>"
                       class="btn btn-secondary">
                        Annuler
                    </a>

                    <button type="submit" class="btn btn-primary">
                        Enregistrer les modifications
                    </button>

                </div>

            </form>

        </div>

    </section>

</main>

</body>
</html>
