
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

import tn.esen.fixit.model.Batiment;
import tn.esen.fixit.service.BatimentService;

@WebServlet("/admin/batiments/modifier")
public class ModifierBatimentServlet extends HttpServlet {

    private BatimentService batimentService;

    private static final String CSRF_SESSION_KEY =
            "csrfTokenModifierBatiment";

    @Override
    public void init() throws ServletException {
        batimentService = new BatimentService();
    }

    // GET : afficher le formulaire de modification
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String idParam = request.getParameter("id");

        if (idParam == null || idParam.isBlank()) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant du bâtiment manquant."
            );
            return;
        }

        try {
            Long id = Long.parseLong(idParam);

            if (id <= 0) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant invalide."
                );
                return;
            }

            Batiment batiment = batimentService.find(id);

            if (batiment == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Bâtiment introuvable."
                );
                return;
            }

            request.setAttribute("batiment", batiment);

            afficherFormulaire(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide."
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Bâtiment introuvable."
            );

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors de la récupération du bâtiment.",
                    e
            );

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Une erreur technique est survenue."
                );
            }
        }
    }

    // POST : enregistrer les modifications
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        // Vérification de la session
        if (session == null) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Session expirée. Veuillez recharger le formulaire."
            );
            return;
        }

        // Vérification CSRF
        String tokenSession =
                (String) session.getAttribute(CSRF_SESSION_KEY);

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

        String idParam = request.getParameter("id");
        String nom = request.getParameter("nom");
        String description = request.getParameter("description");

        try {

            // Validation de l'identifiant
            if (idParam == null || idParam.isBlank()) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant manquant."
                );
                return;
            }

            Long id = Long.parseLong(idParam);

            if (id <= 0) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant invalide."
                );
                return;
            }

            // Modification via le Service
            batimentService.update(id, nom, description);

            // Message de succès
            session.setAttribute(
                    "succes",
                    "Le bâtiment a été modifié avec succès."
            );

            // PRG : Post / Redirect / Get
            response.sendRedirect(
                    request.getContextPath() + "/admin/batiments"
            );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide."
            );

        } catch (IllegalArgumentException e) {

            String message = e.getMessage();

            if (message != null
                    && message.toLowerCase().contains("description")) {

                request.setAttribute("erreurDescription", message);

            } else {

                request.setAttribute("erreurNom", message);
            }

            reafficherFormulaire(request, response);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors de la modification du bâtiment.",
                    e
            );

            request.setAttribute(
                    "erreur",
                    "Une erreur technique est survenue. Veuillez réessayer."
            );

            reafficherFormulaire(request, response);
        }
    }

    // Préparer et afficher le formulaire
    private void afficherFormulaire(HttpServletRequest request,
                                    HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession();

        // Générer un nouveau token CSRF
        String csrfToken = UUID.randomUUID().toString();

        session.setAttribute(CSRF_SESSION_KEY, csrfToken);

        request.setAttribute("csrfToken", csrfToken);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/modifier-batiment.jsp"
        ).forward(request, response);
    }

    // Réafficher le formulaire après une erreur
    private void reafficherFormulaire(HttpServletRequest request,
                                      HttpServletResponse response)
            throws ServletException, IOException {

        try {

            String idParam = request.getParameter("id");

            if (idParam == null || idParam.isBlank()) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant invalide."
                );
                return;
            }

            Long id = Long.parseLong(idParam);

            if (id <= 0) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant invalide."
                );
                return;
            }

            // Recharger le bâtiment depuis le Service
            Batiment batiment = batimentService.find(id);

            if (batiment == null) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Bâtiment introuvable."
                );
                return;
            }

            // Conserver les valeurs saisies
            request.setAttribute("nom", request.getParameter("nom"));

            request.setAttribute(
                    "description",
                    request.getParameter("description")
            );

            request.setAttribute("batiment", batiment);

            // Générer un nouveau token et afficher le formulaire
            afficherFormulaire(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide."
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Bâtiment introuvable."
            );

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors du rechargement du formulaire de modification.",
                    e
            );

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Impossible de réafficher le formulaire."
                );
            }
        }
    }
}
