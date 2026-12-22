package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import tn.esen.fixit.model.Commentaire;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.service.CommentaireService;
import tn.esen.fixit.service.UtilisateurService;
import tn.esen.fixit.service.ValidationException;

import java.io.IOException;
import java.util.List;

@WebServlet(urlPatterns = {
        "/commentaires",
        "/commentaires/envoyer"
})
public class CommentaireServlet extends BaseServlet {

    private final CommentaireService commentaireService = new CommentaireService();
    private final UtilisateurService utilisateurService = new UtilisateurService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        Long userId = userId(req);

        if (userId == null) {
            redirect(req, resp, "/login");
            return;
        }

        Long ticketId = lireTicketId(req, resp);
        if (ticketId == null) return;

        try {
            Utilisateur utilisateur = utilisateurService.getById(userId);

            // Compter avant de marquer les commentaires comme lus.
            long nonLus = commentaireService.compterNonLus(ticketId, utilisateur);

            List<Commentaire> commentaires =
                    commentaireService.consulterCommentaires(ticketId, utilisateur);

            commentaireService.marquerCommeLus(ticketId, utilisateur);

            req.setAttribute("commentaires", commentaires);
            req.setAttribute("ticketId", ticketId);
            req.setAttribute("nonLus", nonLus);
            req.setAttribute("utilisateur", utilisateur);

            render(req, resp, "commentaires/chat.jsp");

        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
        } catch (ValidationException e) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        if (csrfInvalide(req, resp)) return;

        Long userId = userId(req);

        if (userId == null) {
            redirect(req, resp, "/login");
            return;
        }

        Long ticketId = lireTicketId(req, resp);
        if (ticketId == null) return;

        try {
            Utilisateur utilisateur = utilisateurService.getById(userId);

            String contenu = req.getParameter("contenu");

            commentaireService.ajouterCommentaire(
                    ticketId,
                    utilisateur,
                    contenu
            );

            flash(req, "Commentaire envoyé avec succès.");
            redirect(req, resp, "/commentaires?ticketId=" + ticketId);

        } catch (IllegalArgumentException e) {
            resp.sendError(HttpServletResponse.SC_UNAUTHORIZED);
        } catch (ValidationException e) {
            flash(req, e.getMessage());
            redirect(req, resp, "/commentaires?ticketId=" + ticketId);
        }
    }

    /**
     * Lire et valider l'identifiant du ticket.
     */
    private Long lireTicketId(HttpServletRequest req, HttpServletResponse resp)
            throws IOException {

        String valeur = req.getParameter("ticketId");

        if (valeur == null || !valeur.matches("[1-9][0-9]{0,18}")) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }

        try {
            return Long.valueOf(valeur);
        } catch (NumberFormatException e) {
            resp.sendError(HttpServletResponse.SC_BAD_REQUEST);
            return null;
        }
    }
}
