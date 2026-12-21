
package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import com.fasterxml.jackson.databind.ObjectMapper;

import tn.esen.fixit.service.StatistiqueService;

import java.io.IOException;
import java.util.List;

@WebServlet("/admin/dashboard/*")
public class DashboardAdminServlet extends HttpServlet {

    private final StatistiqueService statistiqueService =
            new StatistiqueService();

    private final ObjectMapper objectMapper =
            new ObjectMapper();

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        String path = request.getPathInfo();

        if (path != null && !"/".equals(path)) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // ==============================
        // TICKETS
        // ==============================

        request.setAttribute("totalTickets",
                statistiqueService.getTotalTickets());

        request.setAttribute("ticketsEnRetard",
                statistiqueService.getTicketsEnRetard());

        List<Object[]> ticketsParStatut =
                statistiqueService.getTicketsParStatut();

        request.setAttribute("ticketsParStatut", ticketsParStatut);

        List<Object[]> ticketsParPriorite =
                statistiqueService.getTicketsParPriorite();

        request.setAttribute("ticketsParPriorite", ticketsParPriorite);

        // ==============================
        // ÉQUIPEMENTS
        // ==============================

        List<Object[]> equipementsParStatut =
                statistiqueService.getEquipementsParStatut();

        request.setAttribute("equipementsParStatut", equipementsParStatut);

        List<Object[]> top5Equipements =
                statistiqueService.getTop5Equipements();

        request.setAttribute("top5Equipements", top5Equipements);

        // ==============================
        // BÂTIMENTS
        // ==============================

        List<Object[]> top5Batiments =
                statistiqueService.getTop5Batiments();

        request.setAttribute("top5Batiments", top5Batiments);

        // ==============================
        // TECHNICIENS
        // ==============================

        List<Object[]> chargeTravailTechniciens =
                statistiqueService.getChargeTravailTechniciens();

        request.setAttribute(
                "chargeTravailTechniciens",
                chargeTravailTechniciens
        );

        // ==============================
        // PERFORMANCE
        // ==============================

        request.setAttribute("tauxRespectSLA",
                statistiqueService.getTauxRespectSLA());

        request.setAttribute("dureeMoyenneResolution",
                statistiqueService.getDureeMoyenneResolutionFormatee());

        // ==============================
        // INTERVENTIONS
        // ==============================

        request.setAttribute("totalInterventions",
                statistiqueService.getTotalInterventions());

        request.setAttribute("interventionsTerminees",
                statistiqueService.getInterventionsTerminees());

        request.setAttribute("interventionsEnCours",
                statistiqueService.getInterventionsEnCours());

        // ==============================
        // CONVERSION DES STATISTIQUES EN JSON
        // POUR CHART.JS
        // ==============================

        request.setAttribute("ticketsParStatutJson",
                objectMapper.writeValueAsString(ticketsParStatut));

        request.setAttribute("ticketsParPrioriteJson",
                objectMapper.writeValueAsString(ticketsParPriorite));

        request.setAttribute("equipementsParStatutJson",
                objectMapper.writeValueAsString(equipementsParStatut));

        request.setAttribute("top5EquipementsJson",
                objectMapper.writeValueAsString(top5Equipements));

        request.setAttribute("top5BatimentsJson",
                objectMapper.writeValueAsString(top5Batiments));

        request.setAttribute("chargeTravailTechniciensJson",
                objectMapper.writeValueAsString(chargeTravailTechniciens));

        // ==============================
        // AFFICHAGE DU DASHBOARD
        // ==============================

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/dashboard.jsp"
        ).forward(request, response);
    }
}
