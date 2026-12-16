
package tn.esen.fixit.web;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.service.BatimentService;
import tn.esen.fixit.service.SalleService;

@WebServlet("/admin/batiments")
public class BatimentServlet extends HttpServlet {

    private BatimentService batimentService;
    private SalleService salleService;

    @Override
    public void init() throws ServletException {
        batimentService = new BatimentService();
        salleService = new SalleService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {

            // 1. Récupérer tous les bâtiments
            request.setAttribute(
                    "batiments",
                    batimentService.findAll()
            );

            // 2. Récupérer le nombre total de bâtiments
            request.setAttribute(
                    "totalBatiments",
                    batimentService.count()
            );

            // 3. Récupérer le nombre total de salles
            request.setAttribute(
                    "totalSalles",
                    salleService.count()
            );

            // 4. Récupérer le nombre de salles par bâtiment
            Map<Long, Long> sallesParBatiment = new HashMap<>();

            for (Object[] resultat :
                    batimentService.countSallesByBatiment()) {

                Long batimentId = (Long) resultat[0];
                Long nombreSalles = (Long) resultat[1];

                sallesParBatiment.put(
                        batimentId,
                        nombreSalles
                );
            }

            request.setAttribute(
                    "sallesParBatiment",
                    sallesParBatiment
            );

            // 5. Récupérer les messages depuis la session
            HttpSession session = request.getSession();

            // Message de succès
            String succes = (String) session.getAttribute("succes");

            if (succes != null) {
                request.setAttribute("succes", succes);
                session.removeAttribute("succes");
            }

            // Message d'erreur
            String erreur = (String) session.getAttribute("erreur");

            if (erreur != null) {
                request.setAttribute("erreur", erreur);
                session.removeAttribute("erreur");
            }

            // 6. Générer un jeton CSRF pour les formulaires
            String csrfToken = UUID.randomUUID().toString();

            session.setAttribute("csrfToken", csrfToken);
            request.setAttribute("csrfToken", csrfToken);

            // 7. Transmettre les données à la JSP
            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/gestion-batiments.jsp"
            ).forward(request, response);

        } catch (RuntimeException e) {

            // Journaliser l'erreur sans exposer les détails techniques
            getServletContext().log(
                    "Erreur lors du chargement des bâtiments.",
                    e
            );

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger les bâtiments."
            );
        }
    }
}
