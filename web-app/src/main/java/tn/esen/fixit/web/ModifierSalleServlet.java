package tn.esen.fixit.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.dao.BatimentDao;
import tn.esen.fixit.model.Batiment;
import tn.esen.fixit.model.Salle;
import tn.esen.fixit.service.SalleService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.UUID;

@WebServlet("/admin/salles/modifier")
public class ModifierSalleServlet extends HttpServlet {

    private SalleService salleService;
    private BatimentDao batimentDao;

    @Override
    public void init() {
        salleService = new SalleService();
        batimentDao = new BatimentDao();
    }
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String idParam = request.getParameter("id");

            if (idParam == null || idParam.isBlank()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant de salle manquant.");
                return;
            }

            Long id = Long.parseLong(idParam);

            Salle salle = salleService.find(id);
            List<Batiment> batiments = batimentDao.findAll();

            request.setAttribute("salle", salle);
            request.setAttribute("batiments", batiments);

            afficherFormulaire(request, response);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant de salle invalide.");

        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    e.getMessage());

        } catch (RuntimeException e) {
            log("Erreur lors de l'affichage du formulaire de modification.", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Une erreur interne est survenue.");
        }
    }
    private void afficherFormulaire(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {
            // Récupérer la liste des bâtiments
            List<Batiment> batiments = batimentDao.findAll();
            request.setAttribute("batiments", batiments);

            // Générer un token CSRF
            HttpSession session = request.getSession();

            String csrfToken = UUID.randomUUID().toString();

            session.setAttribute("csrfTokenSalles", csrfToken);
            request.setAttribute("csrfToken", csrfToken);

            // Afficher la page JSP
            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/modifier-salle.jsp"
            ).forward(request, response);

        } catch (RuntimeException e) {
            log("Erreur lors de l'affichage du formulaire de modification.", e);

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Impossible d'afficher le formulaire."
                );
            }
        }
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        // Vérifier la session
        if (session == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // Vérifier le token CSRF
        String tokenSession = (String) session.getAttribute("csrfTokenSalles");
        String tokenFormulaire = request.getParameter("csrfToken");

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

        session.removeAttribute("csrfTokenSalles");

        try {
            Long id = Long.parseLong(request.getParameter("id"));
            Long batimentId = Long.parseLong(request.getParameter("batimentId"));
            String numero = request.getParameter("numero");
            int etage = Integer.parseInt(request.getParameter("etage"));

            salleService.update(id, batimentId, numero, etage);

            session.setAttribute(
                    "succesSalles",
                    "La salle a été modifiée avec succès."
            );

            response.sendRedirect(
                    request.getContextPath() + "/admin/salles"
            );

        } catch (NumberFormatException e) {
            request.setAttribute("erreur",
                    "Veuillez saisir des valeurs numériques valides.");
            reafficherApresErreur(request, response);

        } catch (IllegalArgumentException e) {
            request.setAttribute("erreur", e.getMessage());
            reafficherApresErreur(request, response);

        } catch (RuntimeException e) {
            log("Erreur lors de la modification d'une salle.", e);
            request.setAttribute("erreur",
                    "Une erreur interne est survenue.");
            reafficherApresErreur(request, response);
        }
    }
    private void reafficherApresErreur(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {
            // Conserver les valeurs saisies
            request.setAttribute("id", request.getParameter("id"));
            request.setAttribute("numero", request.getParameter("numero"));
            request.setAttribute("batimentId", request.getParameter("batimentId"));
            request.setAttribute("etage", request.getParameter("etage"));

            // Récupérer la salle et les bâtiments
            Long id = Long.parseLong(request.getParameter("id"));

            Salle salle = salleService.find(id);
            request.setAttribute("salle", salle);

            afficherFormulaire(request, response);

        } catch (RuntimeException e) {
            log("Erreur lors du réaffichage du formulaire.", e);

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Impossible de réafficher le formulaire."
                );
            }
        }
    }
}