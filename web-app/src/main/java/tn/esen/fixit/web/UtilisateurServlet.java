package tn.esen.fixit.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.model.EtatUtilisateur;
import tn.esen.fixit.model.Role;
import tn.esen.fixit.service.UtilisateurService;

@WebServlet("/admin/utilisateurs/*")
public class UtilisateurServlet extends HttpServlet {

    private UtilisateurService utilisateurService;

    private static final String CSRF_SESSION_KEY =
            "csrfTokenUtilisateurs";

    @Override
    public void init() throws ServletException {
        utilisateurService = new UtilisateurService();
    }

    // =========================
    // GET : Affichage
    // =========================

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        // Afficher la liste des utilisateurs
        if (path != null && !path.equals("/")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {

            // Récupérer les critères de recherche
            String nomRecherche = request.getParameter("nom");
            String roleRecherche = request.getParameter("role");

            // Rechercher les utilisateurs
            request.setAttribute(
                    "utilisateurs",
                    utilisateurService.rechercher(nomRecherche, roleRecherche)
            );

            // Conserver les critères dans le formulaire
            request.setAttribute("nomRecherche", nomRecherche);
            request.setAttribute("roleRecherche", roleRecherche);

            // Statistiques
            request.setAttribute(
                    "totalUtilisateurs",
                    utilisateurService.count()
            );

            request.setAttribute(
                    "totalAdmins",
                    utilisateurService.getByRole(Role.ADMIN).size()
            );

            request.setAttribute(
                    "totalTechniciens",
                    utilisateurService.getByRole(Role.TECHNICIEN).size()
            );

            request.setAttribute(
                    "totalDemandeurs",
                    utilisateurService.getByRole(Role.DEMANDEUR).size()
            );

            // Messages flash
            HttpSession session = request.getSession();

            String succes = (String) session.getAttribute(
                    "succesUtilisateurs"
            );

            if (succes != null) {
                request.setAttribute("succes", succes);
                session.removeAttribute("succesUtilisateurs");
            }

            String erreur = (String) session.getAttribute(
                    "erreurUtilisateurs"
            );

            if (erreur != null) {
                request.setAttribute("erreur", erreur);
                session.removeAttribute("erreurUtilisateurs");
            }

            // Token CSRF
            preparerTokenCsrf(request);

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/gestion-utilisateurs.jsp"
            ).forward(request, response);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors du chargement des utilisateurs.",
                    e
            );

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Impossible de charger les utilisateurs."
                );
            }
        }
    }

    // =========================
    // POST : Gestion des actions
    // =========================

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        // Vérification de la session
        if (session == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Vérification CSRF
        String tokenSession =
                (String) session.getAttribute(CSRF_SESSION_KEY);

        String tokenFormulaire =
                request.getParameter("csrfToken");

        if (tokenSession == null
                || tokenFormulaire == null
                || !MessageDigest.isEqual(
                tokenSession.getBytes(StandardCharsets.UTF_8),
                tokenFormulaire.getBytes(StandardCharsets.UTF_8))) {

            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String path = request.getPathInfo();

        // =========================================
        // VÉRIFIER UN UTILISATEUR POUR L'ACCÈS ADMIN
        // =========================================

        if ("/verifier".equals(path)) {

            try {
                String email = request.getParameter("email");

                if (email == null || email.isBlank()) {
                    throw new IllegalArgumentException("Email obligatoire.");
                }

                var utilisateur = utilisateurService.getByEmail(email.trim());

                if (utilisateur == null
                        || utilisateur.getRole() != Role.DEMANDEUR
                        || utilisateur.isAdmin()) {

                    request.setAttribute(
                            "erreur",
                            "Compte introuvable, non éligible ou déjà administrateur."
                    );

                } else {
                    request.setAttribute("utilisateur", utilisateur);
                }

                request.setAttribute("csrfToken", tokenSession);

                request.getRequestDispatcher(
                        "/WEB-INF/views/admin/attribuer-acces-resultat.jsp"
                ).forward(request, response);

            } catch (IllegalArgumentException e) {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Adresse email invalide."
                );

            } catch (RuntimeException e) {

                getServletContext().log(
                        "Erreur lors de la vérification du compte.",
                        e
                );

                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR
                );
            }

            return;
        }

// =========================================
// ATTRIBUER L'ACCÈS ADMIN
// =========================================


        if ("/attribuer".equals(path)) {

            String messageErreur = null;
            String messageSucces = null;

            try {

                Long id = lireId(request.getParameter("id"));

                utilisateurService.accorderAccesAdmin(id);

                messageSucces = "L'accès administrateur a été accordé avec succès.";

            } catch (IllegalArgumentException e) {

                messageErreur = e.getMessage();

            } catch (RuntimeException e) {

                getServletContext().log(
                        "Erreur lors de l'attribution de l'accès administrateur.",
                        e
                );

                messageErreur = "Une erreur est survenue. Veuillez réessayer.";
            }

            request.setAttribute("succes", messageSucces);
            request.setAttribute("erreur", messageErreur);

            request.setAttribute("csrfToken", tokenSession);

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/attribuer-acces-resultat.jsp"
            ).forward(request, response);

            return;
        }


        // =========================================
        // ACTIVER / DÉSACTIVER UN UTILISATEUR
        // =========================================

        if (!"/etat".equals(path)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {

            Long id = lireId(request.getParameter("id"));

            EtatUtilisateur etat = lireEtat(
                    request.getParameter("etat")
            );

            utilisateurService.updateEtat(id, etat);

            session.setAttribute(
                    "succesUtilisateurs",
                    etat == EtatUtilisateur.ACTIF
                            ? "Le compte a été activé avec succès."
                            : "Le compte a été désactivé avec succès."
            );

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                    "erreurUtilisateurs",
                    "Les informations fournies sont invalides."
            );

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors du changement de l'état du compte.",
                    e
            );

            session.setAttribute(
                    "erreurUtilisateurs",
                    "Une erreur est survenue. Veuillez réessayer."
            );
        }

        response.sendRedirect(
                request.getContextPath() + "/admin/utilisateurs"
        );
    }

    // =========================
    // Préparation du token CSRF
    // =========================

    private void preparerTokenCsrf(HttpServletRequest request) {

        HttpSession session = request.getSession();

        String csrfToken = (String) session.getAttribute(
                CSRF_SESSION_KEY
        );

        if (csrfToken == null) {
            csrfToken = UUID.randomUUID().toString();

            session.setAttribute(
                    CSRF_SESSION_KEY,
                    csrfToken
            );
        }

        request.setAttribute("csrfToken", csrfToken);
    }

    // =========================
    // Lecture sécurisée des paramètres
    // =========================

    private Long lireId(String valeur) {

        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                    "Identifiant obligatoire."
            );
        }

        try {

            Long id = Long.parseLong(valeur);

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "Identifiant invalide."
                );
            }

            return id;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Identifiant invalide."
            );
        }
    }

    private EtatUtilisateur lireEtat(String valeur) {

        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                    "État obligatoire."
            );
        }

        try {

            return EtatUtilisateur.valueOf(valeur);

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "État invalide."
            );
        }
    }
}
