
package tn.esen.fixit.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.service.SalleService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@WebServlet("/admin/salles/supprimer")
public class SupprimerSalleServlet extends HttpServlet {

    private SalleService salleService;

    @Override
    public void init() {
        salleService = new SalleService();
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        // Récupérer la session existante
        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Session invalide."
            );
            return;
        }

        // Vérifier le token CSRF
        String tokenSession =
                (String) session.getAttribute("csrfTokenSalles");

        String tokenFormulaire =
                request.getParameter("csrfToken");

        if (tokenSession == null || tokenFormulaire == null ||
                !MessageDigest.isEqual(
                        tokenSession.getBytes(StandardCharsets.UTF_8),
                        tokenFormulaire.getBytes(StandardCharsets.UTF_8))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Token CSRF invalide."
            );
            return;
        }

        // Consommer le token
        session.removeAttribute("csrfTokenSalles");

        try {
            // Récupérer et vérifier l'identifiant
            String idParam = request.getParameter("id");

            if (idParam == null || idParam.isBlank()) {
                throw new IllegalArgumentException(
                        "Identifiant de salle manquant."
                );
            }

            Long id = Long.parseLong(idParam);

            // Supprimer la salle
            salleService.delete(id);

            session.setAttribute(
                    "succesSalles",
                    "La salle a été supprimée avec succès."
            );

        } catch (NumberFormatException e) {

            session.setAttribute(
                    "erreurSalles",
                    "Identifiant de salle invalide."
            );

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                    "erreurSalles",
                    e.getMessage()
            );

        } catch (RuntimeException e) {

            log("Erreur lors de la suppression d'une salle.", e);

            session.setAttribute(
                    "erreurSalles",
                    "Une erreur interne est survenue lors de la suppression."
            );
        }

        // Retourner à la gestion des salles
        response.sendRedirect(
                request.getContextPath() + "/admin/salles"
        );
    }
}
