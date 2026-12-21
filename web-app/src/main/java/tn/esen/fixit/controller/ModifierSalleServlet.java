package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.model.Batiment;
import tn.esen.fixit.model.Salle;
import tn.esen.fixit.service.BatimentService;
import tn.esen.fixit.service.SalleService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.UUID;

@WebServlet("/admin/salles/modifier")
public class ModifierSalleServlet extends HttpServlet {

    private SalleService salleService;
    private BatimentService batimentService;

    private static final String CSRF_SESSION_KEY =
            "csrfTokenModifierSalle";

    @Override
    public void init() throws ServletException {
        salleService = new SalleService();
        batimentService = new BatimentService();
    }

    // =========================
    // GET : Afficher le formulaire
    // =========================
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String idParam = request.getParameter("id");

            if (idParam == null || idParam.isBlank()) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant de salle manquant."
                );
                return;
            }

            Long id = Long.parseLong(idParam);

            Salle salle = salleService.find(id);

            request.setAttribute("salle", salle);

            afficherFormulaire(request, response);

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant de salle invalide."
            );

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_NOT_FOUND,
                    "Salle introuvable."
            );

        } catch (RuntimeException e) {

            log("Erreur lors de l'affichage du formulaire.", e);

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Une erreur interne est survenue."
                );
            }
        }
    }

    // =========================
    // Afficher le formulaire
    // =========================
    private void afficherFormulaire(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        List<Batiment> batiments = batimentService.findAll();

        request.setAttribute("batiments", batiments);

        HttpSession session = request.getSession();

        String csrfToken = UUID.randomUUID().toString();

        session.setAttribute(CSRF_SESSION_KEY, csrfToken);
        request.setAttribute("csrfToken", csrfToken);

        request.getRequestDispatcher(
                "/WEB-INF/views/admin/modifier-salle.jsp"
        ).forward(request, response);
    }

    // =========================
    // POST : Modifier une salle
    // =========================
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        if (session == null) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Session expirée."
            );
            return;
        }

        // Vérification CSRF
        String tokenSession =
                (String) session.getAttribute(CSRF_SESSION_KEY);

        String tokenFormulaire =
                request.getParameter("csrfToken");

        if (tokenSession == null || tokenFormulaire == null ||
                !MessageDigest.isEqual(
                        tokenSession.getBytes(StandardCharsets.UTF_8),
                        tokenFormulaire.getBytes(StandardCharsets.UTF_8))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Token CSRF invalide."
            );
            return;
        }

        // Token à usage unique
        session.removeAttribute(CSRF_SESSION_KEY);

        try {
            String idParam = request.getParameter("id");
            String batimentIdParam = request.getParameter("batimentId");
            String numero = request.getParameter("numero");
            String etageParam = request.getParameter("etage");

            // Conserver les valeurs saisies
            request.setAttribute("numero", numero);
            request.setAttribute("batimentId", batimentIdParam);
            request.setAttribute("etage", etageParam);

            // Vérifier l'identifiant de la salle
            if (idParam == null || idParam.isBlank()) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant de salle manquant."
                );
                return;
            }

            Long id = Long.parseLong(idParam);

            // Vérifier le bâtiment
            if (batimentIdParam == null || batimentIdParam.isBlank()) {
                request.setAttribute(
                        "erreurBatimentId",
                        "Veuillez sélectionner un bâtiment."
                );
                reafficherApresErreur(request, response);
                return;
            }

            Long batimentId;

            try {
                batimentId = Long.parseLong(batimentIdParam);
            } catch (NumberFormatException e) {
                request.setAttribute(
                        "erreurBatimentId",
                        "Veuillez sélectionner un bâtiment valide."
                );
                reafficherApresErreur(request, response);
                return;
            }

            // Vérifier le numéro
            if (numero == null || numero.isBlank()) {
                request.setAttribute(
                        "erreurNumero",
                        "Le numéro de la salle est obligatoire."
                );
                reafficherApresErreur(request, response);
                return;
            }

            // Vérifier l'étage
            if (etageParam == null || etageParam.isBlank()) {
                request.setAttribute(
                        "erreurEtage",
                        "Veuillez saisir l'étage."
                );
                reafficherApresErreur(request, response);
                return;
            }

            int etage;

            try {
                etage = Integer.parseInt(etageParam);
            } catch (NumberFormatException e) {
                request.setAttribute(
                        "erreurEtage",
                        "Veuillez saisir un étage valide."
                );
                reafficherApresErreur(request, response);
                return;
            }

            // Appeler le Service
            salleService.update(id, batimentId, numero, etage);

            // Message de succès
            session.setAttribute(
                    "succesSalles",
                    "La salle a été modifiée avec succès."
            );

            // PRG : redirection après modification
            response.sendRedirect(
                    request.getContextPath() + "/admin/salles"
            );

        } catch (NumberFormatException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Identifiant de salle invalide."
            );

        } catch (IllegalArgumentException e) {

            // Répartir les erreurs selon le champ concerné
            String message = e.getMessage();

            if (message != null) {
                String messageMinuscule = message.toLowerCase();

                if (messageMinuscule.contains("numéro")
                        || messageMinuscule.contains("numero")) {

                    request.setAttribute("erreurNumero", message);

                } else if (messageMinuscule.contains("bâtiment")
                        || messageMinuscule.contains("batiment")) {

                    request.setAttribute("erreurBatimentId", message);

                } else if (messageMinuscule.contains("étage")
                        || messageMinuscule.contains("etage")) {

                    request.setAttribute("erreurEtage", message);

                } else {
                    request.setAttribute("erreur", message);
                }
            } else {
                request.setAttribute(
                        "erreur",
                        "Les données saisies sont invalides."
                );
            }

            reafficherApresErreur(request, response);

        } catch (RuntimeException e) {

            log("Erreur lors de la modification d'une salle.", e);

            request.setAttribute(
                    "erreur",
                    "Une erreur interne est survenue."
            );

            reafficherApresErreur(request, response);
        }
    }

    // =========================
    // Réafficher le formulaire après erreur
    // =========================
    private void reafficherApresErreur(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        try {
            String idParam = request.getParameter("id");

            if (idParam == null || idParam.isBlank()) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant de salle manquant."
                );
                return;
            }

            Long id = Long.parseLong(idParam);

            // Récupérer la salle existante
            Salle salle = salleService.find(id);

            request.setAttribute("salle", salle);

            // Recharger les bâtiments et générer un nouveau token
            afficherFormulaire(request, response);

        } catch (NumberFormatException e) {

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_BAD_REQUEST,
                        "Identifiant de salle invalide."
                );
            }

        } catch (IllegalArgumentException e) {

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_NOT_FOUND,
                        "Salle introuvable."
                );
            }

        } catch (RuntimeException e) {

            log("Erreur lors du réaffichage du formulaire.", e);

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Impossible de réafficher le formulaire."
                );
            }
        }
    }
}