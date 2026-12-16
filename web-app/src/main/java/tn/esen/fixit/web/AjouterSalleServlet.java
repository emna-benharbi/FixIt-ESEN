
package tn.esen.fixit.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.model.Batiment;
import tn.esen.fixit.service.BatimentService;
import tn.esen.fixit.service.SalleService;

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

        // Récupération des données
        String batimentIdParam = request.getParameter("batimentId");
        String numero = request.getParameter("numero");
        String etageParam = request.getParameter("etage");

        // Conserver les valeurs saisies
        request.setAttribute("numero", numero);
        request.setAttribute("batimentId", batimentIdParam);
        request.setAttribute("etage", etageParam);

        try {

            // Vérification du bâtiment
            if (batimentIdParam == null || batimentIdParam.isBlank()) {
                request.setAttribute(
                        "erreurBatimentId",
                        "Veuillez sélectionner un bâtiment."
                );
                reafficherFormulaire(request, response);
                return;
            }

            Long batimentId = Long.parseLong(batimentIdParam);

            // Vérification de l'étage
            if (etageParam == null || etageParam.isBlank()) {
                request.setAttribute(
                        "erreurEtage",
                        "Veuillez saisir l'étage."
                );
                reafficherFormulaire(request, response);
                return;
            }

            int etage = Integer.parseInt(etageParam);

            // Création via le Service
            salleService.create(batimentId, numero, etage);

            // Message de succès
            session.setAttribute(
                    "succesSalles",
                    "La salle a été ajoutée avec succès."
            );

            // PRG
            response.sendRedirect(
                    request.getContextPath() + "/admin/salles"
            );

        } catch (NumberFormatException e) {

            // Identifier le champ numérique invalide
            if (batimentIdParam == null || batimentIdParam.isBlank()) {
                request.setAttribute(
                        "erreurBatimentId",
                        "Veuillez sélectionner un bâtiment valide."
                );
            } else {
                request.setAttribute(
                        "erreurEtage",
                        "Veuillez saisir un étage valide."
                );
            }

            reafficherFormulaire(request, response);

        } catch (IllegalArgumentException e) {

        String message = e.getMessage();

        if (message != null) {
            String messageMinuscule = message.toLowerCase();

            // Vérifier le numéro en premier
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
                    "Les informations saisies sont invalides."
            );
        }

        reafficherFormulaire(request, response);
    }catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors de l'ajout d'une salle.", e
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
                    "Erreur lors du chargement du formulaire salle.", e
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

        request.removeAttribute("erreur");

        afficherFormulaire(request, response);
    }
}
