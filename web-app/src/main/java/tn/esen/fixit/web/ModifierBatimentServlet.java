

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

import tn.esen.fixit.model.Batiment;
import tn.esen.fixit.service.BatimentService;

@WebServlet("/admin/batiments/modifier")
public class ModifierBatimentServlet extends HttpServlet {

    private BatimentService batimentService;

    @Override
    public void init() throws ServletException {
        batimentService = new BatimentService();
    }

    // Afficher le formulaire de modification
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            Long id = Long.parseLong(request.getParameter("id"));

            Batiment batiment = batimentService.find(id);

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
                    e.getMessage()
            );

        } catch (RuntimeException e) {
            getServletContext().log(
                    "Erreur lors de la récupération du bâtiment.", e
            );

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Une erreur technique est survenue."
            );
        }
    }

    // Enregistrer les modifications
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        // Vérification CSRF
        String tokenSession = session == null
                ? null
                : (String) session.getAttribute("csrfToken");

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
        session.removeAttribute("csrfToken");

        try {
            Long id = Long.parseLong(request.getParameter("id"));

            String nom = request.getParameter("nom");
            String description = request.getParameter("description");

            // Modification via le Service
            batimentService.update(id, nom, description);

            // Message de succès temporaire
            session.setAttribute(
                    "succes",
                    "Le bâtiment a été modifié avec succès."
            );

            // Redirection vers la liste
            response.sendRedirect(
                    request.getContextPath() + "/admin/batiments"
            );

        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant invalide."
            );

        } catch (IllegalArgumentException e) {
            request.setAttribute("erreur", e.getMessage());
            reafficherFormulaire(request, response);

        } catch (RuntimeException e) {
            getServletContext().log(
                    "Erreur lors de la modification du bâtiment.", e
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

        String csrfToken = UUID.randomUUID().toString();

        session.setAttribute("csrfToken", csrfToken);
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
            Long id = Long.parseLong(request.getParameter("id"));

            Batiment batiment = batimentService.find(id);

            // Conserver les valeurs saisies
            batiment.setNom(request.getParameter("nom"));
            batiment.setDescription(request.getParameter("description"));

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
                    e.getMessage()
            );
        }
    }
}
