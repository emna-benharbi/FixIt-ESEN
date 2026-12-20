package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.Map;
import tn.esen.fixit.model.TypeEquipement;
import tn.esen.fixit.service.AuthService;
import tn.esen.fixit.service.ValidationException;
import tn.esen.fixit.util.CsrfUtil;
import tn.esen.fixit.util.LoginAttemptLimiter;

/** Création d'un compte demandeur ou technicien. */
@WebServlet("/register")
public class RegisterServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (userId(req) != null) {
            redirect(req, resp, "/");
            return;
        }
        req.setAttribute("specialites", TypeEquipement.values());
        render(req, resp, "register.jsp");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (userId(req) != null) {
            redirect(req, resp, "/");
            return;
        }
        if (!CsrfUtil.isValid(req)) {
            erreur(req, resp, Map.of("general", "La page a expiré. Veuillez réessayer."));
            return;
        }
        String cle = "register|" + req.getRemoteAddr();
        if (LoginAttemptLimiter.isBlocked(cle)) {
            erreur(req, resp, Map.of("general", "Trop de tentatives. Réessayez dans 15 minutes."));
            return;
        }
        LoginAttemptLimiter.recordFailure(cle);

        try {
            authService.inscrire(req.getParameter("nom"), req.getParameter("email"),
                    req.getParameter("role"), req.getParameter("specialite"),
                    req.getParameter("motDePasse"), req.getParameter("confirmation"));
            flash(req, "Votre compte a été créé. Vous pouvez maintenant vous connecter.");
            redirect(req, resp, "/login");
        } catch (ValidationException e) {
            erreur(req, resp, e.getErrors());
        }
    }

    private void erreur(HttpServletRequest req, HttpServletResponse resp, Map<String, String> errors)
            throws ServletException, IOException {
        req.setAttribute("errors", errors);
        req.setAttribute("specialites", TypeEquipement.values());
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        render(req, resp, "register.jsp");
    }
}