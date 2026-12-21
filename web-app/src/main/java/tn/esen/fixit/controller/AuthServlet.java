package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.util.Locale;
import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.service.AuthService;
import tn.esen.fixit.util.CsrfUtil;
import tn.esen.fixit.util.LoginAttemptLimiter;
import tn.esen.fixit.util.Validator;

@WebServlet(urlPatterns = {"", "/login", "/logout"})
public class AuthServlet extends BaseServlet {

    private static final String ERREUR_IDENTIFIANTS = "Adresse e-mail ou mot de passe incorrect.";
    private static final String ERREUR_INACTIF =
            "Votre compte est désactivé. Contactez l'administrateur pour le réactiver.";
    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/login".equals(req.getServletPath()) && userId(req) == null) {
            render(req, resp, "login.jsp");
        } else if (userId(req) != null) {
            redirect(req, resp, accueilSelonRole((String) req.getSession().getAttribute("userRole")));
        } else {
            redirect(req, resp, "/login");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if ("/logout".equals(req.getServletPath())) {
            if (csrfInvalide(req, resp)) return;
            HttpSession s = req.getSession(false);
            if (s != null) s.invalidate();
            redirect(req, resp, "/login");
            return;
        }
        connecter(req, resp);
    }

    private void connecter(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!CsrfUtil.isValid(req)) {
            req.setAttribute("erreur", "La page a expiré. Veuillez réessayer.");
            render(req, resp, "login.jsp");
            return;
        }
        String email = Validator.clean(req.getParameter("email")).toLowerCase(Locale.ROOT);
        String motDePasse = req.getParameter("motDePasse");
        String cle = email + "|" + req.getRemoteAddr();

        if (LoginAttemptLimiter.isBlocked(cle)) {
            req.setAttribute("erreur", "Trop de tentatives. Réessayez dans 15 minutes.");
            resp.setStatus(429);
            render(req, resp, "login.jsp");
            return;
        }

        boolean formatOk = Validator.isEmail(email) && Validator.between(motDePasse, 1, 72);
        Utilisateur u = formatOk ? authService.authentifier(email, motDePasse) : null;

        if (u == null) {
            LoginAttemptLimiter.recordFailure(cle);
            req.setAttribute("erreur", ERREUR_IDENTIFIANTS);
            resp.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            render(req, resp, "login.jsp");
            return;
        }

        if (!authService.estActif(u)) {
            req.setAttribute("erreur", ERREUR_INACTIF);
            resp.setStatus(HttpServletResponse.SC_FORBIDDEN);
            render(req, resp, "login.jsp");
            return;
        }

        LoginAttemptLimiter.reset(cle);
        req.changeSessionId();
        HttpSession s = req.getSession();
        s.setAttribute("userId", u.getId());
        s.setAttribute("userNom", u.getNom());
        s.setAttribute("userRole", String.valueOf(u.getRole()));
        CsrfUtil.regenerate(s);
        redirect(req, resp, accueilSelonRole(String.valueOf(u.getRole())));
    }

    /** En attendant l'espace technicien/admin, ils arrivent sur leur profil. */
    private String accueilSelonRole(String role) {
        switch (role) {
            case "DEMANDEUR":
                return "/demandeur/dashboard";
            case "TECHNICIEN":
                return "/technicien/dashboard";
            case "ADMIN":
                return "/admin/dashboard";
            default:
                return "/login";
        }
    }
}