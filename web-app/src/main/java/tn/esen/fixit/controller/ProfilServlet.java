
package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import tn.esen.fixit.model.Utilisateur;
import tn.esen.fixit.service.AuthService;
import tn.esen.fixit.service.ValidationException;
import tn.esen.fixit.util.CsrfUtil;

/**
 * Profil de tous les rôles :
 * - consultation et modification des informations ;
 * - changement du mot de passe ;
 * - désactivation du compte.
 */
@WebServlet(urlPatterns = {
        "/profil",
        "/profil/mot-de-passe",
        "/profil/desactiver",
        "/admin/profil",
        "/admin/profil/mot-de-passe",
        "/admin/profil/desactiver"
})
public class ProfilServlet extends BaseServlet {

    private final AuthService authService = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req,
                         HttpServletResponse resp)
            throws ServletException, IOException {

        String chemin = req.getServletPath();

        if (!"/profil".equals(chemin)
                && !"/admin/profil".equals(chemin)) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        afficher(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        if (csrfInvalide(req, resp)) {
            return;
        }

        switch (req.getServletPath()) {

            case "/profil", "/admin/profil" ->
                    modifier(req, resp);

            case "/profil/mot-de-passe",
                 "/admin/profil/mot-de-passe" ->
                    motDePasse(req, resp);

            case "/profil/desactiver",
                 "/admin/profil/desactiver" ->
                    desactiver(req, resp);

            default ->
                    resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void modifier(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            Utilisateur utilisateur = authService.modifierProfil(
                    userId(req),
                    req.getParameter("nom"),
                    req.getParameter("email"),
                    req.getParameter("motDePasse")
            );

            req.getSession().setAttribute(
                    "userNom",
                    utilisateur.getNom()
            );

            flash(req, "Vos informations ont été mises à jour.");
            redirect(req, resp, cheminProfil(req));

        } catch (ValidationException e) {

        Map<String, String> erreurs = new HashMap<>(e.getErreurs());

        if (req.getServletPath().startsWith("/admin/profil")) {
            String erreurMotDePasse = erreurs.remove("motDePasse");

            if (erreurMotDePasse != null) {
                erreurs.put("motDePasseProfil", erreurMotDePasse);
            }
        }

        erreur(req, resp, erreurs);
    }
    }

    private void motDePasse(HttpServletRequest req,
                            HttpServletResponse resp)
            throws ServletException, IOException {

        try {
            authService.changerMotDePasse(
                    userId(req),
                    req.getParameter("ancien"),
                    req.getParameter("nouveau"),
                    req.getParameter("confirmation")
            );

            req.changeSessionId();
            CsrfUtil.regenerate(req.getSession());

            flash(req, "Votre mot de passe a été modifié.");
            redirect(req, resp, cheminProfil(req));

        } catch (ValidationException e) {
            erreur(req, resp, e.getErreurs());
        }
    }

    private void desactiver(HttpServletRequest req,
                            HttpServletResponse resp)
            throws ServletException, IOException {

        if (!"oui".equals(req.getParameter("confirmer"))) {
            erreur(
                    req,
                    resp,
                    Map.of(
                            "desactivation",
                            "Cochez la case pour confirmer la désactivation."
                    )
            );
            return;
        }

        try {
            authService.desactiver(
                    userId(req),
                    req.getParameter("motDePasse")
            );

            HttpSession session = req.getSession(false);

            if (session != null) {
                session.invalidate();
            }

            flash(req, "Votre compte a été désactivé. Vous êtes déconnecté.");
            redirect(req, resp, "/login");

        } catch (ValidationException e) {
            erreur(req, resp, e.getErreurs());
        }
    }

    private void afficher(HttpServletRequest req,
                          HttpServletResponse resp)
            throws ServletException, IOException {

        req.setAttribute(
                "utilisateur",
                authService.chargerProfil(userId(req))
        );

        if (estProfilAdmin(req)) {
            render(req, resp, "admin/profil-admin.jsp");
        } else {
            render(req, resp, "profil.jsp");
        }
    }

    private void erreur(HttpServletRequest req,
                        HttpServletResponse resp,
                        Map<String, String> errors)
            throws ServletException, IOException {

        req.setAttribute("errors", errors);
        resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
        afficher(req, resp);
    }

    private boolean estProfilAdmin(HttpServletRequest req) {
        return req.getServletPath().startsWith("/admin/profil");
    }

    private String cheminProfil(HttpServletRequest req) {
        return estProfilAdmin(req) ? "/admin/profil" : "/profil";
    }
}
