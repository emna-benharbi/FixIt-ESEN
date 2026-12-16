
package tn.esen.fixit.web;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.service.BatimentService;

@WebServlet("/admin/batiments/supprimer")
public class SupprimerBatimentServlet extends HttpServlet {

    private BatimentService batimentService;

    @Override
    public void init() throws ServletException {
        batimentService = new BatimentService();
    }

    // Supprimer un bâtiment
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
                    "Requête invalide. Veuillez recharger la page."
            );
            return;
        }

        // Jeton à usage unique
        session.removeAttribute("csrfToken");

        try {
            // Récupérer l'identifiant
            Long id = Long.parseLong(request.getParameter("id"));

            // Suppression via le Service
            batimentService.delete(id);

            // Message de succès
            session.setAttribute(
                    "succes",
                    "Le bâtiment a été supprimé avec succès."
            );

        } catch (NumberFormatException e) {

            session.setAttribute(
                    "erreur",
                    "Identifiant du bâtiment invalide."
            );

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                    "erreur",
                    e.getMessage()
            );

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors de la suppression du bâtiment.", e
            );

            session.setAttribute(
                    "erreur",
                    "Une erreur technique est survenue. Veuillez réessayer."
            );
        }

        // Retour à la liste
        response.sendRedirect(
                request.getContextPath() + "/admin/batiments"
        );
    }
}
