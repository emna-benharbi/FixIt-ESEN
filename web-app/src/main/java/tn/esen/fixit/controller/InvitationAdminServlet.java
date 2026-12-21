
package tn.esen.fixit.controller;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.service.UtilisateurService;
import tn.esen.fixit.service.ValidationException;

@WebServlet("/admin/activer-compte")
public class InvitationAdminServlet extends HttpServlet {

    private UtilisateurService utilisateurService;

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Override
    public void init() {
        utilisateurService = new UtilisateurService();
    }

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");
        System.out.println(">>> INVITATION ADMIN DOGET APPELE <<<");

        String token = request.getParameter("token");

        if (!utilisateurService.invitationValide(token)) {

            request.setAttribute(
                    "erreur",
                    "Ce lien d'invitation est invalide ou a expiré."
            );

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/activer-compte.jsp"
            ).forward(request, response);

            return;
        }

        preparerTokenCsrf(request);

        request.setAttribute("token", token);
        request.setAttribute("afficherFormulaire", true);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/activer-compte.jsp"
        ).forward(request, response);
    }

    private void preparerTokenCsrf(HttpServletRequest request) {

        HttpSession session = request.getSession(true);

        if (session.getAttribute("csrfTokenInvitationAdmin") == null) {

            byte[] aleatoire = new byte[32];
            SECURE_RANDOM.nextBytes(aleatoire);

            String csrfToken = Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(aleatoire);

            session.setAttribute(
                    "csrfTokenInvitationAdmin",
                    csrfToken
            );
        }
    }

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String tokenSession = (String) session.getAttribute(
                "csrfTokenInvitationAdmin"
        );

        String tokenFormulaire = request.getParameter("csrfToken");

        if (tokenSession == null
                || tokenFormulaire == null
                || !MessageDigest.isEqual(
                tokenSession.getBytes(StandardCharsets.UTF_8),
                tokenFormulaire.getBytes(StandardCharsets.UTF_8)
        )) {

            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String token = request.getParameter("token");
        String motDePasse = request.getParameter("motDePasse");
        String confirmation = request.getParameter("confirmation");

        try {

            boolean active = utilisateurService.definirMotDePasseAvecInvitation(
                    token,
                    motDePasse,
                    confirmation
            );

            if (!active) {

                session.removeAttribute("csrfTokenInvitationAdmin");

                request.setAttribute(
                        "erreur",
                        "Ce lien d'invitation est invalide, expiré ou déjà utilisé."
                );

                request.getRequestDispatcher(
                        "/WEB-INF/views/admin/activer-compte.jsp"
                ).forward(request, response);

                return;
            }

            session.removeAttribute("csrfTokenInvitationAdmin");

            session.setAttribute(
                    "succesActivationAdmin",
                    "Votre compte administrateur est activé. Vous pouvez vous connecter."
            );

            response.sendRedirect(
                    request.getContextPath() + "/login"
            );

        } catch (ValidationException e) {

            request.setAttribute("erreur", e.getMessage());
            request.setAttribute("token", token);
            request.setAttribute("afficherFormulaire", true);

            preparerTokenCsrf(request);

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/activer-compte.jsp"
            ).forward(request, response);
        }
    }
}
