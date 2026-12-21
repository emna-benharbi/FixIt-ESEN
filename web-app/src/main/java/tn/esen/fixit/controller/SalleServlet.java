
package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.model.Salle;
import tn.esen.fixit.service.SalleService;
import tn.esen.fixit.service.BatimentService;
import tn.esen.fixit.service.EquipementService;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@WebServlet("/admin/salles")
public class SalleServlet extends HttpServlet {

    private SalleService salleService;
    private BatimentService batimentService;
    private EquipementService equipementService;

    @Override
    public void init() throws ServletException {
        salleService = new SalleService();
        batimentService = new BatimentService();
        equipementService = new EquipementService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // 1. Récupérer toutes les salles
            List<Salle> salles = salleService.findAll();

            // 2. Récupérer tous les bâtiments
            request.setAttribute(
                    "batiments",
                    batimentService.findAll()
            );

            // 3. Calculer le nombre d'équipements par salle
            Map<Long, Long> equipementsParSalle = new HashMap<>();

            for (Salle salle : salles) {
                long nombre = equipementService.countBySalle(
                        salle.getId()
                );

                equipementsParSalle.put(
                        salle.getId(),
                        nombre
                );
            }

            // 4. Préparer les données pour la JSP
            request.setAttribute("salles", salles);
            request.setAttribute("equipementsParSalle", equipementsParSalle);

            request.setAttribute(
                    "totalSalles",
                    salleService.count()
            );

            request.setAttribute(
                    "totalBatiments",
                    batimentService.count()
            );

            // 5. Récupérer les messages temporaires
            HttpSession session = request.getSession();

            request.setAttribute(
                    "succes",
                    session.getAttribute("succesSalles")
            );
            session.removeAttribute("succesSalles");

            request.setAttribute(
                    "erreur",
                    session.getAttribute("erreurSalles")
            );
            session.removeAttribute("erreurSalles");

            // 6. Générer les tokens CSRF indépendants

            // Token pour les opérations générales de la page
            String csrfToken = UUID.randomUUID().toString();
            session.setAttribute("csrfTokenSalles", csrfToken);
            request.setAttribute("csrfToken", csrfToken);

            // Token pour modifier une salle
            String csrfTokenModifier = UUID.randomUUID().toString();
            session.setAttribute("csrfTokenModifierSalle", csrfTokenModifier);
            request.setAttribute("csrfTokenModifierSalle", csrfTokenModifier);

            // Token pour supprimer une salle
            String csrfTokenSupprimer = UUID.randomUUID().toString();
            session.setAttribute("csrfTokenSupprimerSalle", csrfTokenSupprimer);
            request.setAttribute("csrfTokenSupprimerSalle", csrfTokenSupprimer);

            // 7. Afficher la JSP
            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/gestion-salles.jsp"
            ).forward(request, response);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors du chargement des salles.",
                    e
            );

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Impossible de charger les salles."
                );
            }
        }
    }
}
