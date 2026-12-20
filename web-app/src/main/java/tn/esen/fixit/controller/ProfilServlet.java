package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Map;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.service.AuthService;
import tn.esen.fixit.service.ValidationException;
import tn.esen.fixit.util.CsrfUtil;

/** Profil (tous les rôles) : modifier nom et e-mail, mot de passe, désactiver le compte. */
@WebServlet(urlPatterns = {"/profil", "/profil/mot-de-passe", "/profil/desactiver"})
public class ProfilServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"/profil".equals(req.getServletPath())) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        afficher(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (csrfInvalide(req, resp)) return;
        switch (req.getServletPath()) {
            case "/profil" -> modifier(req, resp);
            case "/profil/mot-de-passe" -> motDePasse(req, resp);
            case "/profil/desactiver" -> desactiver(req, resp);
            default -> resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void modifier(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            Utilisateur u = authService.modifierProfil(userId(req), req.getParameter("nom"),
                    req.getParameter("email"), req.getParameter("motDePasse"));
            req.getSession().setAttribute("userNom", u.getNom());
            flash(req, "Vos informations ont été mises à jour.");
            redirect(req, resp, "/profil");
        } catch (ValidationException e) {
            erreur(req, resp, e.getErrors());
        }
    }

    private void motDePasse(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            authService.changerMotDePasse(userId(req), req.getParameter("ancien"),
                    req.getParameter("nouveau"), req.getParameter("confirmation"));
            req.changeSessionId();
            CsrfUtil.regenerate(req.getSession());
            flash(req, "Votre mot de passe a été modifié.");
            redirect(req, resp, "/profil");
        } catch (ValidationException e) {
            erreur(req, resp, e.getErrors());
        }
    }

    private void desactiver(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!"oui".equals(req.getParameter("confirmer"))) {
            erreur(req, resp, Map.of("desactivation", "Cochez la case pour confirmer la désactivation."));
            return;
        }
        try {
            authService.desactiver(userId(req), req.getParameter("motDePasse"));
            HttpSession s = req.getSession(false);
            if (s != null) s.invalidate();
            flash(req, "Votre compte a été désactivé. Vous êtes déconnecté.");
            redirect(req, resp, "/login");
        } catch (ValidationException e) {
            erreur(req, resp, e.getErrors());
        }
    }

    private void afficher(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setAttribute("utilisateur", authService.chargerProfil(userId(req)));
        render(req, resp, "profil.jsp");
    }

    private void erreur(HttpServletRequest req, HttpServletResponse resp, Map<String, String> errors)
            throws ServletException, IOException {
        req.setAttribute("errors", errors);
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        afficher(req, resp);
    }
}