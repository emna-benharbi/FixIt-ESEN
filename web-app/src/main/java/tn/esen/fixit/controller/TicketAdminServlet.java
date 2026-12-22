
package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.io.IOException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

import tn.esen.fixit.model.Ticket;
import tn.esen.fixit.model.StatutTicket;
import tn.esen.fixit.model.Priorite;
import tn.esen.fixit.service.TicketService;

import java.util.Map;
import java.util.HashMap;

import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.service.CommentaireService;
import tn.esen.fixit.service.UtilisateurService;
@WebServlet("/admin/tickets")
public class TicketAdminServlet extends HttpServlet {

    private TicketService ticketService;
    private CommentaireService commentaireService;
    private UtilisateurService utilisateurService;
    @Override
    public void init() throws ServletException {
        ticketService = new TicketService();
        commentaireService = new CommentaireService();
        utilisateurService = new UtilisateurService();
    }

    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            // 1. Récupérer tous les tickets
            List<Ticket> tickets = ticketService.getAll();
            // Calculer les commentaires non lus pour l'administrateur
            HttpSession session = request.getSession();

            Long userId = (Long) session.getAttribute("userId");

            if (userId == null) {
                response.sendError(HttpServletResponse.SC_UNAUTHORIZED);
                return;
            }

            Utilisateur utilisateur = utilisateurService.getById(userId);

            Map<Long, Long> nonLusParTicket = new HashMap<>();

            for (Ticket ticket : tickets) {
                long nombre = commentaireService.compterNonLus(
                        ticket.getId(),
                        utilisateur
                );

                nonLusParTicket.put(ticket.getId(), nombre);
            }

            request.setAttribute("nonLusParTicket", nonLusParTicket);
            // 2. Formater les dates de création
            DateTimeFormatter formatter =
                    DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

            for (Ticket ticket : tickets) {
                if (ticket.getDateCreation() != null) {
                    request.setAttribute(
                            "dateCreation_" + ticket.getId(),
                            ticket.getDateCreation().format(formatter)
                    );
                }
            }

            request.setAttribute("tickets", tickets);
            // 3. Récupérer les techniciens actifs
            request.setAttribute(
                    "techniciens",
                    ticketService.getTechniciensActifs()
            );

            // 4. Préparer les statuts et priorités pour les filtres
            request.setAttribute("statuts", StatutTicket.values());
            request.setAttribute("priorites", Priorite.values());

            // 5. Calculer les statistiques
            request.setAttribute("totalTickets", ticketService.count());

            request.setAttribute(
                    "ticketsOuverts",
                    ticketService.countByStatut(StatutTicket.OUVERT)
            );

            request.setAttribute(
                    "ticketsEnCours",
                    ticketService.countByStatut(StatutTicket.EN_COURS)
            );

            request.setAttribute(
                    "ticketsResolus",
                    ticketService.countByStatut(StatutTicket.RESOLU)
            );

            request.setAttribute(
                    "ticketsClotures",
                    ticketService.countByStatut(StatutTicket.CLOTURE)
            );

            request.setAttribute(
                    "ticketsCritiques",
                    ticketService.countByPriorite(Priorite.CRITIQUE)
            );

            // 6. Récupérer les messages temporaires
            request.setAttribute(
                    "succes",
                    session.getAttribute("succesTickets")
            );
            session.removeAttribute("succesTickets");

            request.setAttribute(
                    "erreur",
                    session.getAttribute("erreurTickets")
            );
            session.removeAttribute("erreurTickets");

            // 7. Générer le token CSRF pour les formulaires POST
            String csrfToken = UUID.randomUUID().toString();

            session.setAttribute("csrfTokenTickets", csrfToken);
            request.setAttribute("csrfToken", csrfToken);

            // 8. Afficher la JSP
            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/gestion-tickets.jsp"
            ).forward(request, response);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors du chargement des tickets.",
                    e
            );

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Impossible de charger les tickets."
                );
            }
        }
    }

    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        // 1. Vérifier la session et le token CSRF
        if (session == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String tokenSession =
                (String) session.getAttribute("csrfTokenTickets");

        String tokenFormulaire = request.getParameter("csrfToken");

        if (tokenSession == null || tokenFormulaire == null
                || !MessageDigest.isEqual(
                tokenSession.getBytes(StandardCharsets.UTF_8),
                tokenFormulaire.getBytes(StandardCharsets.UTF_8))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Requête invalide. Veuillez réessayer."
            );
            return;
        }

        // 2. Récupérer l'action demandée
        String action = request.getParameter("action");

        try {

            if ("affecter".equals(action)) {

                // Récupérer les identifiants
                Long ticketId =
                        Long.valueOf(request.getParameter("ticketId"));

                Long technicienId =
                        Long.valueOf(request.getParameter("technicienId"));

                // Affecter via le Service
                ticketService.affecterTechnicien(ticketId, technicienId);

                session.setAttribute(
                        "succesTickets",
                        "Technicien affecté avec succès."
                );

            } else if ("cloturer".equals(action)) {

                // Récupérer l'identifiant du ticket
                Long ticketId =
                        Long.valueOf(request.getParameter("ticketId"));

                // Clôturer via le Service
                ticketService.cloturerTicket(ticketId);

                session.setAttribute(
                        "succesTickets",
                        "Ticket clôturé avec succès."
                );

            } else {

                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Action invalide."
                );
                return;
            }

        } catch (NumberFormatException e) {

            session.setAttribute(
                    "erreurTickets",
                    "Identifiant de ticket ou de technicien invalide."
            );

        } catch (IllegalArgumentException e) {

            session.setAttribute("erreurTickets", e.getMessage());

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors du traitement du ticket.",
                    e
            );

            session.setAttribute(
                    "erreurTickets",
                    "Une erreur est survenue lors du traitement du ticket."
            );
        }

        // 3. Retourner à la liste des tickets (PRG)
        response.sendRedirect(
                response.encodeRedirectURL(
                        request.getContextPath() + "/admin/tickets"
                )
        );
    }
}
