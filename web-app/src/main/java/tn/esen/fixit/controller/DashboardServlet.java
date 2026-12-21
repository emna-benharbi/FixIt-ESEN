package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import tn.esen.fixit.model.Ticket;
import tn.esen.fixit.service.DemandeurTicketService;

@WebServlet("/demandeur/dashboard")
public class DashboardServlet extends BaseServlet {

    private final DemandeurTicketService ticketService = new DemandeurTicketService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Ticket> tickets = ticketService.listerParDemandeur(userId(req));
        req.setAttribute("stats", ticketService.statistiques(tickets));
        req.setAttribute("recents", tickets.stream().limit(5).toList());
        render(req, resp, "demandeur/dashboard.jsp");
    }
}