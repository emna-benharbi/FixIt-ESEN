
package tn.esen.fixit.controller;

import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tn.esen.fixit.model.Intervention;
import tn.esen.fixit.service.InterventionService;
import tn.esen.fixit.service.TicketService;

@WebServlet("/admin/interventions")
public class InterventionServlet extends HttpServlet {

    private static final Logger LOGGER =
            Logger.getLogger(InterventionServlet.class.getName());

    private static final DateTimeFormatter FORMATTER =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private InterventionService interventionService;
    private TicketService ticketService;

    @Override
    public void init() {
        interventionService = new InterventionService();
        ticketService = new TicketService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String ticketIdParam = request.getParameter("ticketId");

            if (ticketIdParam == null || ticketIdParam.isBlank()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST);
                return;
            }

            Long ticketId = Long.parseLong(ticketIdParam);

            // Vérifier que le ticket existe.
            request.setAttribute("ticket", ticketService.getById(ticketId));

            // Récupérer les interventions du ticket.
            List<Intervention> interventions =
                    interventionService.getByTicket(ticketId);

            request.setAttribute("interventions", interventions);

            // Formater les dates pour leur affichage dans la JSP.
            for (Intervention intervention : interventions) {

                if (intervention.getDateDebut() != null) {
                    request.setAttribute(
                            "dateDebut_" + intervention.getId(),
                            intervention.getDateDebut().format(FORMATTER)
                    );
                }

                if (intervention.getDateFin() != null) {
                    request.setAttribute(
                            "dateFin_" + intervention.getId(),
                            intervention.getDateFin().format(FORMATTER)
                    );
                }
            }

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/gestion-interventions.jsp"
            ).forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST);

        } catch (IllegalArgumentException e) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);

        } catch (RuntimeException e) {
            LOGGER.log(Level.SEVERE,
                    "Erreur lors du chargement des interventions.", e);

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR
            );
        }
    }
}
