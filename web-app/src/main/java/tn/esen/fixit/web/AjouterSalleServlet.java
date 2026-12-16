
package tn.esen.fixit.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.dao.BatimentDao;
import tn.esen.fixit.model.Batiment;
import tn.esen.fixit.service.SalleService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.UUID;

@WebServlet("/admin/salles/ajouter")
public class AjouterSalleServlet extends HttpServlet {

    private SalleService salleService;
    private BatimentDao batimentDao;

    @Override
    public void init() {
        salleService = new SalleService();
        batimentDao = new BatimentDao();
    }

    // GET : afficher le formulaire
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        afficherFormulaire(request, response);
    }

    // POST : enregistrer une salle
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String tokenSession =
                (String) session.getAttribute("csrfTokenSalles");

        String tokenFormulaire = request.getParameter("csrfToken");

        if (tokenSession == null || tokenFormulaire == null ||
                !MessageDigest.isEqual(
                        tokenSession.getBytes(StandardCharsets.UTF_8),
                        tokenFormulaire.getBytes(StandardCharsets.UTF_8))) {

            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "Token CSRF invalide.");
            return;
        }

        session.removeAttribute("csrfTokenSalles");

        try {
            Long batimentId = Long.parseLong(
                    request.getParameter("batimentId"));

            String numero = request.getParameter("numero");

            int etage = Integer.parseInt(
                    request.getParameter("etage"));

            salleService.create(batimentId, numero, etage);

            session.setAttribute(
                    "succesSalles",
                    "La salle a été ajoutée avec succès."
            );

            response.sendRedirect(
                    request.getContextPath() + "/admin/salles"
            );

        } catch (NumberFormatException e) {

            request.setAttribute(
                    "erreur",
                    "Veuillez saisir des valeurs numériques valides."
            );

            afficherFormulaire(request, response);

        } catch (IllegalArgumentException e) {

            request.setAttribute("erreur", e.getMessage());
            request.setAttribute("numero", request.getParameter("numero"));
            request.setAttribute("batimentId",
                    request.getParameter("batimentId"));
            request.setAttribute("etage", request.getParameter("etage"));

            afficherFormulaire(request, response);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors de l'ajout d'une salle", e);

            request.setAttribute(
                    "erreur",
                    "Une erreur technique est survenue."
            );

            afficherFormulaire(request, response);
        }
    }

    // Préparer les données du formulaire
    private void afficherFormulaire(HttpServletRequest request,
                                    HttpServletResponse response)
            throws ServletException, IOException {

        try {
            List<Batiment> batiments = batimentDao.findAll();

            request.setAttribute("batiments", batiments);

            HttpSession session = request.getSession();

            String csrfToken = UUID.randomUUID().toString();

            session.setAttribute("csrfTokenSalles", csrfToken);
            request.setAttribute("csrfToken", csrfToken);

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/ajouter-salle.jsp"
            ).forward(request, response);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors du chargement du formulaire salle", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger le formulaire."
            );
        }
    }
}
