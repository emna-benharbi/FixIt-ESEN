
package tn.esen.fixit.controller;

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

import tn.esen.fixit.service.BatimentService;

@WebServlet("/admin/batiments/ajouter")
public class AjouterBatimentServlet extends HttpServlet {

    private BatimentService batimentService;

    private static final String CSRF_SESSION_KEY =
            "csrfTokenAjouterBatiment";

    @Override
    public void init() throws ServletException {
        batimentService = new BatimentService();
    }

    // Afficher le formulaire
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        afficherFormulaire(request, response);
    }

    // Enregistrer un bâtiment
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        // Vérification CSRF
        String tokenSession = session == null
                ? null
                : (String) session.getAttribute(CSRF_SESSION_KEY);

        String tokenRecu = request.getParameter("csrfToken");

        if (tokenSession == null || tokenRecu == null
                || !MessageDigest.isEqual(
                tokenSession.getBytes(StandardCharsets.UTF_8),
                tokenRecu.getBytes(StandardCharsets.UTF_8))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Requête invalide. Veuillez recharger le formulaire."
            );
            return;
        }

        // Jeton à usage unique
        session.removeAttribute(CSRF_SESSION_KEY);

        // Récupération des données
        String nom = request.getParameter("nom");
        String description = request.getParameter("description");

        // Conservation des valeurs en cas d'erreur
        request.setAttribute("nom", nom);
        request.setAttribute("description", description);

        try {

            // Enregistrement via le Service
            batimentService.create(nom, description);

            // Message de succès temporaire
            session.setAttribute(
                    "succes",
                    "Le bâtiment a été ajouté avec succès."
            );

            // Redirection après POST
            response.sendRedirect(
                    response.encodeRedirectURL(
                            request.getContextPath() + "/admin/batiments"
                    )
            );

        } catch (IllegalArgumentException e) {

            // Distinguer les erreurs selon le champ concerné
            String message = e.getMessage();

            if (message != null &&
                    message.toLowerCase().contains("description")) {

                request.setAttribute("erreurDescription", message);

            } else {
                request.setAttribute("erreurNom", message);
            }

            afficherFormulaire(request, response);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors de l'ajout d'un bâtiment.",
                    e
            );

            request.setAttribute(
                    "erreur",
                    "Une erreur technique est survenue. Veuillez réessayer."
            );

            afficherFormulaire(request, response);
        }
    }

    // Afficher le formulaire avec un nouveau jeton CSRF
    private void afficherFormulaire(HttpServletRequest request,
                                    HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        String csrfToken = UUID.randomUUID().toString();

        session.setAttribute(CSRF_SESSION_KEY, csrfToken);
        request.setAttribute("csrfToken", csrfToken);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/ajouter-batiment.jsp"
        ).forward(request, response);
    }
}
