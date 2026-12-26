<%@ include file="/WEB-INF/jspf/taglibs.jspf" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Discussion - FixIt ESEN</title>
    <link rel="stylesheet"
          href="<c:url value='/assets/css/chat.css'/>">
</head>

<body class="chat-page">
<%@ include file="/WEB-INF/jspf/header.jspf" %>
<div class="chat-container">

    <header class="chat-header">
        <div>
            <h1>Discussion</h1>
            <p>
                Ticket #<c:out value="${ticketId}"/>
            </p>
        </div>
        <span class="chat-header-icon">💬</span>
    </header>

    <c:if test="${not empty flash}">
        <div class="chat-flash">
            <c:out value="${flash}"/>
        </div>
    </c:if>

    <main class="chat-messages">

        <c:choose>
            <c:when test="${not empty commentaires}">

                <c:forEach var="commentaire" items="${commentaires}">

                    <div class="message-row ${not empty sessionScope.userId and commentaire.auteur.id eq sessionScope.userId ? 'message-own' : ''}">

                        <div class="message-author">

                            <c:choose>
                                <c:when test="${commentaire.auteur.role eq 'ADMIN'}">
                                    <div class="message-avatar avatar-admin">A</div>
                                </c:when>

                                <c:when test="${commentaire.auteur.role eq 'TECHNICIEN'}">
                                    <div class="message-avatar avatar-technicien">T</div>
                                </c:when>

                                <c:otherwise>
                                    <div class="message-avatar avatar-demandeur">D</div>
                                </c:otherwise>
                            </c:choose>

                        </div>

                        <div class="message-content">

                            <div class="message-author-name">
                                <c:out value="${commentaire.auteur.nom}"/>
                                ·
                                <c:choose>
                                    <c:when test="${commentaire.auteur.role eq 'ADMIN'}">
                                        Administrateur
                                    </c:when>
                                    <c:when test="${commentaire.auteur.role eq 'TECHNICIEN'}">
                                        Technicien
                                    </c:when>
                                    <c:otherwise>
                                        Demandeur
                                    </c:otherwise>
                                </c:choose>
                            </div>

                            <div class="message-bubble">
                                <c:out value="${commentaire.contenu}"/>
                            </div>

                            <div class="message-date">
                                <fx:dateHeure valeur="${commentaire.dateCreation}"/>
                            </div>

                        </div>
                    </div>

                </c:forEach>

            </c:when>

            <c:otherwise>
                <div class="chat-empty">
                    <span>💬</span>
                    <p>Aucun message pour le moment.</p>
                    <small>Commencez la discussion !</small>
                </div>
            </c:otherwise>
        </c:choose>

    </main>

    <form class="chat-form"
          action="<c:url value='/commentaires/envoyer'/>"
          method="post">

        <input type="hidden" name="_csrf"
               value="<c:out value='${sessionScope.csrfToken}'/>">

        <input type="hidden" name="ticketId"
               value="<c:out value='${ticketId}'/>">

        <textarea name="contenu"
                  placeholder="Écrire un message..."
                  maxlength="5000"
                  rows="2"
                  required></textarea>

        <button type="submit" aria-label="Envoyer le message">
            Envoyer
        </button>

    </form>

</div>
<%@ include file="/WEB-INF/jspf/footer.jspf" %>
</body>
</html>
