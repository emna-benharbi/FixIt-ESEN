
package tn.esen.fixit.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.model.Batiment;
import tn.esen.fixit.service.BatimentService;
import tn.esen.fixit.service.SalleService;
import tn.esen.fixit.service.ValidationException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.List;
import java.util.UUID;

@WebServlet("/admin/salles/ajouter")
public class AjouterSalleServlet extends HttpServlet {

    private SalleService salleService;
    private BatimentService batimentService;

    @Override
    public void init() throws ServletException {
        salleService = new SalleService();
        batimentService = new BatimentService();
    }

    // GET : afficher le formulaire
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {

        afficherFormulaire(request, response);
    }

    // POST : enregistrer une salle
    @Override
    protected void doPost(HttpServletRequest request,
                          HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        // Vérification CSRF
        if (session == null) {
            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Session expirée. Veuillez recharger le formulaire."
            );
            return;
        }

        String tokenSession =
                (String) session.getAttribute("csrfTokenAjouterSalle");

        String tokenFormulaire = request.getParameter("csrfToken");

        if (tokenSession == null || tokenFormulaire == null
                || !MessageDigest.isEqual(
                tokenSession.getBytes(StandardCharsets.UTF_8),
                tokenFormulaire.getBytes(StandardCharsets.UTF_8))) {

            response.sendError(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Token CSRF invalide. Veuillez recharger le formulaire."
            );
            return;
        }

        // Token à usage unique
        session.removeAttribute("csrfTokenAjouterSalle");

        // Récupération des paramètres
        String batimentIdParam = request.getParameter("batimentId");
        String numero = request.getParameter("numero");
        String etageParam = request.getParameter("etage");

        // Conservation des valeurs saisies
        request.setAttribute("numero", numero);
        request.setAttribute("batimentId", batimentIdParam);
        request.setAttribute("etage", etageParam);

        try {

            // Conversion des paramètres numériques
            // Les validations métier sont effectuées dans le Service.

            Long batimentId = null;
            Integer etage = null;

            if (batimentIdParam != null && !batimentIdParam.isBlank()) {
                try {
                    batimentId = Long.parseLong(batimentIdParam);
                } catch (NumberFormatException e) {
                    request.setAttribute(
                            "erreurBatimentId",
                            "Veuillez sélectionner un bâtiment valide."
                    );
                    reafficherFormulaire(request, response);
                    return;
                }
            }

            if (etageParam != null && !etageParam.isBlank()) {
                try {
                    etage = Integer.parseInt(etageParam);
                } catch (NumberFormatException e) {
                    request.setAttribute(
                            "erreurEtage",
                            "Veuillez saisir un étage valide."
                    );
                    reafficherFormulaire(request, response);
                    return;
                }
            }

            // Appel du Service
            salleService.create(batimentId, numero, etage);

            // Message de succès
            session.setAttribute(
                    "succesSalles",
                    "La salle a été ajoutée avec succès."
            );

            // PRG : redirection après POST
            response.sendRedirect(
                    response.encodeRedirectURL(
                            request.getContextPath() + "/admin/salles"
                    )
            );

        } catch (ValidationException e) {

            // Afficher l'erreur correspondant au champ
            String champ = e.getChamp();

            if ("batimentId".equals(champ)) {
                request.setAttribute("erreurBatimentId", e.getMessage());

            } else if ("numero".equals(champ)) {
                request.setAttribute("erreurNumero", e.getMessage());

            } else if ("etage".equals(champ)) {
                request.setAttribute("erreurEtage", e.getMessage());

            } else {
                request.setAttribute("erreur", e.getMessage());
            }

            reafficherFormulaire(request, response);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors de l'ajout d'une salle.",
                    e
            );

            request.setAttribute(
                    "erreur",
                    "Une erreur technique est survenue. Veuillez réessayer."
            );

            reafficherFormulaire(request, response);
        }
    }

    // Préparer les données du formulaire
    private void afficherFormulaire(HttpServletRequest request,
                                    HttpServletResponse response)
            throws ServletException, IOException {

        try {

            List<Batiment> batiments = batimentService.findAll();

            request.setAttribute("batiments", batiments);

            HttpSession session = request.getSession();

            // Génération d'un nouveau token CSRF
            String csrfToken = UUID.randomUUID().toString();

            session.setAttribute("csrfTokenAjouterSalle", csrfToken);
            request.setAttribute("csrfToken", csrfToken);

            request.getRequestDispatcher(
                    "/WEB-INF/views/admin/ajouter-salle.jsp"
            ).forward(request, response);

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors du chargement du formulaire salle.",
                    e
            );

            if (!response.isCommitted()) {
                response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "Impossible de charger le formulaire."
                );
            }
        }
    }

    // Réafficher le formulaire après une erreur
    private void reafficherFormulaire(HttpServletRequest request,
                                      HttpServletResponse response)
            throws ServletException, IOException {

        afficherFormulaire(request, response);
    }
}
