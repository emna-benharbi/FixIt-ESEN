
package tn.esen.fixit.web.admin;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.dao.BatimentDao;
import tn.esen.fixit.dao.EquipementDao;
import tn.esen.fixit.model.Salle;
import tn.esen.fixit.service.SalleService;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@WebServlet("/admin/salles")
public class SalleServlet extends HttpServlet {

    private SalleService salleService;
    private BatimentDao batimentDao;
    private EquipementDao equipementDao;

    @Override
    public void init() {
        salleService = new SalleService();
        batimentDao = new BatimentDao();
        equipementDao = new EquipementDao();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // 1. Récupérer toutes les salles
            List<Salle> salles = salleService.findAll();

            // 2. Récupérer tous les bâtiments
            request.setAttribute("batiments", batimentDao.findAll());

            // 3. Calculer le nombre d'équipements par salle
            Map<Long, Long> equipementsParSalle = new HashMap<>();

            for (Salle salle : salles) {
                long nombre = equipementDao.countBySalle(salle.getId());
                equipementsParSalle.put(salle.getId(), nombre);
            }

            // 4. Préparer les données pour la JSP
            request.setAttribute("salles", salles);
            request.setAttribute("equipementsParSalle", equipementsParSalle);
            request.setAttribute("totalSalles", salleService.count());
            request.setAttribute("totalBatiments", batimentDao.count());

            // 5. Récupérer les messages temporaires
            HttpSession session = request.getSession();

            request.setAttribute("succes",
                    session.getAttribute("succesSalles"));
            session.removeAttribute("succesSalles");

            request.setAttribute("erreur",
                    session.getAttribute("erreurSalles"));
            session.removeAttribute("erreurSalles");

            // 6. Générer un token CSRF réservé à la gestion des salles
            String csrfToken = UUID.randomUUID().toString();
            session.setAttribute("csrfTokenSalles", csrfToken);
            request.setAttribute("csrfToken", csrfToken);

            // 7. Afficher la page
            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/gestion-salles.jsp"
            ).forward(request, response);

        } catch (RuntimeException e) {
            getServletContext().log(
                    "Erreur lors du chargement des salles", e);
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger les salles."
            );
        }
    }
}
