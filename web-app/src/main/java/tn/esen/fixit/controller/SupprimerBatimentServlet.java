
package tn.esen.fixit.controller;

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

    private static final String CSRF_SESSION_KEY = "csrfTokenBatiments";

    @Override
    public void init() throws ServletException {
        batimentService = new BatimentService();
    }

    // POST : supprimer un bâtiment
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
                    "Session expirée. Veuillez vous reconnecter."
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
                    "Requête invalide. Veuillez recharger la page."
            );
            return;
        }

        // Jeton à usage unique
        session.removeAttribute(CSRF_SESSION_KEY);

        try {

            // Récupérer l'identifiant
            String idParam = request.getParameter("id");

            if (idParam == null || idParam.isBlank()) {
                throw new IllegalArgumentException(
                        "Identifiant du bâtiment manquant."
                );
            }

            Long id = Long.parseLong(idParam);

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "Identifiant du bâtiment invalide."
                );
            }

            // Suppression via le Service
            batimentService.delete(id);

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

            // Message de validation métier
            session.setAttribute(
                    "erreur",
                    e.getMessage()
            );

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors de la suppression du bâtiment.",
                    e
            );

            session.setAttribute(
                    "erreur",
                    "Une erreur technique est survenue. Veuillez réessayer."
            );
        }

        // PRG : retour à la liste
        response.sendRedirect(
                response.encodeRedirectURL(
                        request.getContextPath() + "/admin/batiments"
                )
        );
    }
}
