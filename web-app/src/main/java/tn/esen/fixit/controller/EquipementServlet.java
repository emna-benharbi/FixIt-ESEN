
package tn.esen.fixit.controller;

import java.io.IOException;
import java.util.UUID;
import java.util.HashMap;
import java.util.Map;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import tn.esen.fixit.model.Equipement;
import tn.esen.fixit.model.StatutEquipement;
import tn.esen.fixit.model.TypeEquipement;

import tn.esen.fixit.service.EquipementService;
import tn.esen.fixit.service.SalleService;
import tn.esen.fixit.service.ValidationException;

@WebServlet("/admin/equipements/*")
public class EquipementServlet extends HttpServlet {

    private EquipementService equipementService;
    private SalleService salleService;

    @Override
    public void init() throws ServletException {
        equipementService = new EquipementService();
        salleService = new SalleService();
    }

    // ==========================================
    // AFFICHER LES PAGES
    // ==========================================

    @Override
    protected void doGet(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        String chemin = request.getPathInfo();

        try {
            HttpSession session = request.getSession();

            // Générer ou récupérer le token CSRF
            String csrfToken =
                    (String) session.getAttribute("csrfTokenEquipements");

            if (csrfToken == null) {
                csrfToken = UUID.randomUUID().toString();
                session.setAttribute("csrfTokenEquipements", csrfToken);
            }

            request.setAttribute("csrfToken", csrfToken);

            // Liste des équipements
            if (chemin == null || "/".equals(chemin)) {

                request.setAttribute(
                        "equipements",
                        equipementService.getAll()
                );

                request.setAttribute(
                        "salles",
                        salleService.findAll()
                );

                request.setAttribute(
                        "totalEquipements",
                        equipementService.count()
                );

                request.setAttribute(
                        "totalEnService",
                        equipementService.countByStatut(
                                StatutEquipement.EN_SERVICE
                        )
                );

                request.setAttribute(
                        "totalEnPanne",
                        equipementService.countByStatut(
                                StatutEquipement.EN_PANNE
                        )
                );

                request.setAttribute(
                        "totalARemplacer",
                        equipementService.countByStatut(
                                StatutEquipement.A_REMPLACER
                        )
                );

                // Messages temporaires
                request.setAttribute(
                        "succes",
                        session.getAttribute("succesEquipements")
                );
                session.removeAttribute("succesEquipements");

                request.setAttribute(
                        "erreur",
                        session.getAttribute("erreurEquipements")
                );
                session.removeAttribute("erreurEquipements");

                request.getRequestDispatcher(
                        "/WEB-INF/views/admin/gestion-equipements.jsp"
                ).forward(request, response);

                return;
            }

            // Page d'ajout
            if ("/ajouter".equals(chemin)) {

                request.setAttribute(
                        "salles",
                        salleService.findAll()
                );

                request.getRequestDispatcher(
                        "/WEB-INF/views/admin/ajouter-equipement.jsp"
                ).forward(request, response);

                return;
            }

            // Page de modification
            if ("/modifier".equals(chemin)) {

                Long id = lireId(request.getParameter("id"));

                Equipement equipement =
                        equipementService.getById(id);

                request.setAttribute("equipement", equipement);

                request.setAttribute(
                        "salles",
                        salleService.findAll()
                );

                request.getRequestDispatcher(
                        "/WEB-INF/views/admin/modifier-equipement.jsp"
                ).forward(request, response);

                return;
            }

            response.sendError(HttpServletResponse.SC_NOT_FOUND);

        } catch (IllegalArgumentException e) {

            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "Paramètres invalides."
            );

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors du chargement des équipements.",
                    e
            );

            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Impossible de charger les équipements."
            );
        }
    }

    // ==========================================
    // TRAITER LES ACTIONS
    // ==========================================

    @Override
    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response
    ) throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        HttpSession session = request.getSession(false);

        // 1. Vérification de la session
        if (session == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        // 2. Vérification CSRF
        String tokenSession =
                (String) session.getAttribute("csrfTokenEquipements");

        String tokenRequete = request.getParameter("csrfToken");

        if (tokenSession == null ||
                !tokenSession.equals(tokenRequete)) {

            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String chemin = request.getPathInfo();

        if (chemin == null) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        try {

            switch (chemin) {

                // =====================================
                // AJOUTER UN ÉQUIPEMENT
                // =====================================

                case "/ajouter": {

                    String salleIdBrut =
                            request.getParameter("salleId");

                    String libelle =
                            request.getParameter("libelle");

                    String typeBrut =
                            request.getParameter("type");

                    String numeroSerie =
                            request.getParameter("numeroSerie");

                    Map<String, String> erreurs = new HashMap<>();

                    Long salleId = null;
                    TypeEquipement type = null;

                    // Conversion de l'identifiant de salle
                    try {
                        salleId = lireId(salleIdBrut);

                    } catch (IllegalArgumentException e) {
                        erreurs.put(
                                "salleId",
                                "Veuillez sélectionner une salle valide."
                        );
                    }

                    // Conversion du type
                    try {
                        type = lireType(typeBrut);

                    } catch (IllegalArgumentException e) {
                        erreurs.put("type", e.getMessage());
                    }

                    // Les règles métier sont vérifiées par le Service
                    if (erreurs.isEmpty()) {

                        try {

                            equipementService.create(
                                    salleId,
                                    libelle,
                                    type,
                                    numeroSerie
                            );

                        } catch (ValidationException e) {

                            erreurs.put(
                                    e.getChamp(),
                                    e.getMessage()
                            );
                        }
                    }

                    // Retour au formulaire si erreurs
                    if (!erreurs.isEmpty()) {

                        request.setAttribute("erreurs", erreurs);

                        request.setAttribute(
                                "ancienSalleId",
                                salleIdBrut
                        );

                        request.setAttribute(
                                "ancienLibelle",
                                libelle
                        );

                        request.setAttribute(
                                "ancienType",
                                typeBrut
                        );

                        request.setAttribute(
                                "ancienNumeroSerie",
                                numeroSerie
                        );

                        request.setAttribute(
                                "salles",
                                salleService.findAll()
                        );

                        request.setAttribute(
                                "csrfToken",
                                tokenSession
                        );

                        request.getRequestDispatcher(
                                "/WEB-INF/views/admin/ajouter-equipement.jsp"
                        ).forward(request, response);

                        return;
                    }

                    session.setAttribute(
                            "succesEquipements",
                            "Équipement ajouté avec succès."
                    );

                    break;
                }

                // =====================================
                // MODIFIER UN ÉQUIPEMENT
                // =====================================

                case "/modifier": {

                    String idBrut =
                            request.getParameter("id");

                    String salleIdBrut =
                            request.getParameter("salleId");

                    String libelle =
                            request.getParameter("libelle");

                    String typeBrut =
                            request.getParameter("type");

                    String numeroSerie =
                            request.getParameter("numeroSerie");

                    Map<String, String> erreurs = new HashMap<>();

                    Long id;
                    Long salleId = null;
                    TypeEquipement type = null;

                    Equipement equipement;

                    // Vérifier l'identifiant et l'existence
                    try {

                        id = lireId(idBrut);

                        equipement = equipementService.getById(id);

                    } catch (IllegalArgumentException e) {

                        response.sendError(
                                HttpServletResponse.SC_BAD_REQUEST,
                                "Équipement invalide."
                        );

                        return;
                    }

                    // Conversion de l'identifiant de salle
                    try {

                        salleId = lireId(salleIdBrut);

                    } catch (IllegalArgumentException e) {

                        erreurs.put(
                                "salleId",
                                "Veuillez sélectionner une salle valide."
                        );
                    }

                    // Conversion du type
                    try {

                        type = lireType(typeBrut);

                    } catch (IllegalArgumentException e) {

                        erreurs.put("type", e.getMessage());
                    }

                    // Les règles métier sont vérifiées par le Service
                    if (erreurs.isEmpty()) {

                        try {

                            equipementService.update(
                                    id,
                                    salleId,
                                    libelle,
                                    type,
                                    numeroSerie
                            );

                        } catch (ValidationException e) {

                            erreurs.put(
                                    e.getChamp(),
                                    e.getMessage()
                            );
                        }
                    }

                    // Réafficher le formulaire en cas d'erreurs
                    if (!erreurs.isEmpty()) {

                        request.setAttribute("erreurs", erreurs);

                        request.setAttribute(
                                "ancienId",
                                idBrut
                        );

                        request.setAttribute(
                                "ancienSalleId",
                                salleIdBrut
                        );

                        request.setAttribute(
                                "ancienLibelle",
                                libelle
                        );

                        request.setAttribute(
                                "ancienType",
                                typeBrut
                        );

                        request.setAttribute(
                                "ancienNumeroSerie",
                                numeroSerie
                        );

                        request.setAttribute(
                                "equipement",
                                equipement
                        );

                        request.setAttribute(
                                "salles",
                                salleService.findAll()
                        );

                        request.setAttribute(
                                "csrfToken",
                                tokenSession
                        );

                        request.getRequestDispatcher(
                                "/WEB-INF/views/admin/modifier-equipement.jsp"
                        ).forward(request, response);

                        return;
                    }

                    session.setAttribute(
                            "succesEquipements",
                            "Équipement modifié avec succès."
                    );

                    break;
                }

                // =====================================
                // CHANGER LE STATUT
                // =====================================

                case "/statut": {

                    Long id = lireId(
                            request.getParameter("id")
                    );

                    StatutEquipement statut = lireStatut(
                            request.getParameter("statut")
                    );

                    equipementService.updateStatut(id, statut);

                    session.setAttribute(
                            "succesEquipements",
                            "Statut de l'équipement modifié avec succès."
                    );

                    break;
                }

                // =====================================
                // SUPPRIMER UN ÉQUIPEMENT
                // =====================================

                case "/supprimer": {

                    Long id = lireId(
                            request.getParameter("id")
                    );

                    equipementService.delete(id);

                    session.setAttribute(
                            "succesEquipements",
                            "Équipement supprimé avec succès."
                    );

                    break;
                }

                default:

                    response.sendError(
                            HttpServletResponse.SC_NOT_FOUND
                    );

                    return;
            }

        } catch (IllegalArgumentException e) {

            session.setAttribute(
                    "erreurEquipements",
                    e.getMessage()
            );

        } catch (RuntimeException e) {

            getServletContext().log(
                    "Erreur lors de la gestion des équipements.",
                    e
            );

            session.setAttribute(
                    "erreurEquipements",
                    "Une erreur est survenue. Veuillez réessayer."
            );
        }

        // Redirection après traitement
        response.sendRedirect(
                request.getContextPath() + "/admin/equipements"
        );
    }

    // ==========================================
    // CONVERSION DES PARAMÈTRES HTTP
    // ==========================================

    private Long lireId(String valeur) {

        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                    "Identifiant manquant."
            );
        }

        try {

            Long id = Long.parseLong(valeur);

            if (id <= 0) {
                throw new IllegalArgumentException(
                        "Identifiant invalide."
                );
            }

            return id;

        } catch (NumberFormatException e) {

            throw new IllegalArgumentException(
                    "Identifiant invalide."
            );
        }
    }

    private TypeEquipement lireType(String valeur) {

        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                    "Le type est obligatoire."
            );
        }

        try {

            return TypeEquipement.valueOf(valeur);

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Type d'équipement invalide."
            );
        }
    }

    private StatutEquipement lireStatut(String valeur) {

        if (valeur == null || valeur.isBlank()) {
            throw new IllegalArgumentException(
                    "Le statut est obligatoire."
            );
        }

        try {

            return StatutEquipement.valueOf(valeur);

        } catch (IllegalArgumentException e) {

            throw new IllegalArgumentException(
                    "Statut invalide."
            );
        }
    }
}
