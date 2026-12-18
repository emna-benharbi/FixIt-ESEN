
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - FixIt ESEN</title>
    <link rel="stylesheet" href="<c:url value='/assets/css/fixit-admin.css'/>">
</head>

<body class="dashboard-page">

    <aside class="sidebar">

        <!-- Logo -->
        <div class="logo">
            <img src="<c:url value='/assets/image/logo-esen.png'/>"
                 alt="Logo ESEN">
            <span>FixIt ESEN</span>
        </div>

        <!-- Menu -->
        <nav class="menu">

            <a href="<c:url value='/admin/dashboard'/>" class="active">
                <span class="menu-icon">▦</span>
                Dashboard
            </a>



            <div class="menu-section">Gestion</div>

            <a href="<c:url value='/admin/batiments'/>">
                <span class="menu-icon">▤</span>
                Bâtiments
            </a>

            <a href="<c:url value='/admin/salles'/>">
                <span class="menu-icon">▣</span>
                Salles
            </a>

            <a href="<c:url value='/admin/equipements'/>">
                <span class="menu-icon">⚙</span>
                Équipements
            </a>

            <a href="<c:url value='/admin/utilisateurs'/>">
                <span class="menu-icon">♙</span>
                Utilisateurs
            </a>
            <a href="<c:url value='/admin/tickets'/>">
                <span class="menu-icon">◈</span>
                Tickets
            </a>
            <!-- Bouton accès administration -->
            <a href="<c:url value='/admin/dashboard/attribuer-droits'/>" class="admin-access">
                + Donner accès à l'administration
            </a>

        </nav>

        <!-- Profil en bas -->
        <div class="sidebar-bottom">
            <div class="profile">
                <div class="profile-avatar">👤</div>
                <span>Mon compte</span>
            </div>
        </div>

    </aside>

    <!-- Partie droite : contenu à ajouter plus tard -->
    <main class="main-content">
    </main>

</body>
</html>
