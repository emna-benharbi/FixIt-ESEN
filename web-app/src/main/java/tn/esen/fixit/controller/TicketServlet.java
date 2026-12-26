package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;
import java.util.Map;
import tn.esen.fixit.model.Ticket;
import tn.esen.fixit.service.DemandeurTicketService;
import tn.esen.fixit.service.ValidationException;
import tn.esen.fixit.util.Validator;
import java.util.HashMap;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.service.CommentaireService;
import tn.esen.fixit.service.UtilisateurService;
@WebServlet(urlPatterns = {
        "/demandeur/tickets",
        "/demandeur/tickets/nouveau",
        "/demandeur/tickets/details",
        "/demandeur/tickets/modifier",
        "/demandeur/tickets/commentaire"})
public class TicketServlet extends BaseServlet {

    private final DemandeurTicketService ticketService = new DemandeurTicketService();
    private final CommentaireService commentaireService =
            new CommentaireService();

    private final UtilisateurService utilisateurService =
            new UtilisateurService();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = userId(req);
        switch (req.getServletPath()) {
            case "/demandeur/tickets" -> {
                List<Ticket> tous = ticketService.listerParDemandeur(userId);

                String statut = req.getParameter("statut");
                List<Ticket> tickets = ticketService.filtrer(tous, statut);

                req.setAttribute("tickets", tickets);
                req.setAttribute("modifiables", ticketService.idsModifiables(tickets));
                req.setAttribute("statutFiltre", statut);

                // Calculer les commentaires non lus pour chaque ticket.
                Utilisateur utilisateur = utilisateurService.getById(userId);

                Map<Long, Long> nonLusParTicket = new HashMap<>();

                for (Ticket ticket : tickets) {
                    long nombre = commentaireService.compterNonLus(
                            ticket.getId(),
                            utilisateur
                    );

                    nonLusParTicket.put(ticket.getId(), nombre);
                }

                req.setAttribute("nonLusParTicket", nonLusParTicket);

                render(req, resp, "demandeur/mes-tickets.jsp");
            }
            case "/demandeur/tickets/nouveau" -> {
                req.setAttribute("equipements", ticketService.listerEquipements());
                render(req, resp, "demandeur/nouveau-ticket.jsp");
            }
            case "/demandeur/tickets/details" -> {
                Ticket t = ticketDuDemandeur(req, userId, "id");
                if (t == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                afficherDetails(req, resp, t);
            }
            case "/demandeur/tickets/modifier" -> {
                Ticket t = ticketDuDemandeur(req, userId, "id");
                if (t == null) {
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                if (!ticketService.peutEtreModifie(t)) {
                    req.setAttribute("errors", Map.of("general", DemandeurTicketService.MSG_NON_MODIFIABLE));
                    resp.setStatus(HttpServletResponse.SC_CONFLICT);
                    afficherDetails(req, resp, t);
                    return;
                }
                afficherFormulaireModification(req, resp, t);
            }
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (csrfInvalide(req, resp)) return;
        switch (req.getServletPath()) {
            case "/demandeur/tickets/nouveau" -> creer(req, resp);
            case "/demandeur/tickets/modifier" -> modifier(req, resp);
            case "/demandeur/tickets/commentaire" -> commenter(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private Ticket ticketDuDemandeur(HttpServletRequest req, Long userId, String param) {
        Long id = Validator.parseId(req.getParameter(param));
        return (id == null) ? null : ticketService.detailsPourDemandeur(id, userId);
    }

    private void afficherDetails(HttpServletRequest req, HttpServletResponse resp, Ticket t)
            throws ServletException, IOException {
        req.setAttribute("ticket", t);
        req.setAttribute("peutModifier", ticketService.peutEtreModifie(t));
        req.setAttribute("interventions", ticketService.listerInterventions(t.getId()));
        req.setAttribute("commentaires", ticketService.listerCommentaires(t.getId()));
        render(req, resp, "demandeur/details-ticket.jsp");
    }

    private void afficherFormulaireModification(
            HttpServletRequest req, HttpServletResponse resp, Ticket t)
            throws ServletException, IOException {

        req.setAttribute("ticket", t);
        req.setAttribute("urgenceActuelle",
                ticketService.urgenceDepuis(t.getPriorite()));
        req.setAttribute("equipements",
                ticketService.listerEquipements());

        String dateLimiteSaisie = req.getParameter("dateLimite");

        if (dateLimiteSaisie == null) {
            dateLimiteSaisie = t.getDateLimite() == null
                    ? ""
                    : t.getDateLimite().format(
                    java.time.format.DateTimeFormatter
                            .ofPattern("yyyy-MM-dd'T'HH:mm"));
        }

        req.setAttribute("dateLimiteSaisie", dateLimiteSaisie);
        render(req, resp, "demandeur/modifier-ticket.jsp");
    }

    private void creer(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Ticket t = ticketService.creer(
                    userId(req),
                    req.getParameter("equipement"),
                    req.getParameter("urgence"),
                    req.getParameter("titre"),
                    req.getParameter("description"),
                    req.getParameter("dateLimite")
            );
            flash(req, "Votre signalement n° " + t.getId() + " a bien été enregistré.");
            redirect(req, resp, "/demandeur/tickets");
        } catch (ValidationException e) {
            req.setAttribute("errors", e.getErreurs());
            req.setAttribute("equipements", ticketService.listerEquipements());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            render(req, resp, "demandeur/nouveau-ticket.jsp");
        }
    }

    private void modifier(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = userId(req);
        Long ticketId = Validator.parseId(req.getParameter("ticketId"));
        if (ticketId == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            ticketService.modifier(
                    ticketId,
                    userId,
                    req.getParameter("equipement"),
                    req.getParameter("urgence"),
                    req.getParameter("titre"),
                    req.getParameter("description"),
                    req.getParameter("dateLimite")
            );
            flash(req, "Le ticket n° " + ticketId + " a été modifié.");
            redirect(req, resp, "/demandeur/tickets/details?id=" + ticketId);
        } catch (ValidationException e) {
            Ticket t = ticketService.detailsPourDemandeur(ticketId, userId);
            if (t == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("errors", e.getErreurs());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            afficherFormulaireModification(req, resp, t);
        }
    }

    private void commenter(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Long userId = userId(req);
        Long ticketId = Validator.parseId(req.getParameter("ticketId"));
        if (ticketId == null) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        try {
            ticketService.commenter(ticketId, userId, req.getParameter("contenu"));
            flash(req, "Votre commentaire a été ajouté.");
            redirect(req, resp, "/demandeur/tickets/details?id=" + ticketId);
        } catch (ValidationException e) {
            Ticket t = ticketService.detailsPourDemandeur(ticketId, userId);
            if (t == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            req.setAttribute("errors", e.getErreurs());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            afficherDetails(req, resp, t);
        }
    }
}
