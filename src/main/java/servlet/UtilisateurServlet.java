package servlet;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Utilisateur;
import service.AuthService;
import util.MetierException;

/**
 * Administration des comptes et des rôles (Membre A) : réservé au profil ADMIN (voir AuthFilter).
 *
 *  GET  /utilisateurs?action=liste (défaut) | nouveau | modifier&id=
 *  POST /utilisateurs  action=creer | modifier | motdepasse | activer | desactiver
 *
 * Attributs transmis aux JSP : "liste", "compte" (l'utilisateur édité), "erreur".
 * ("utilisateur" est réservé à l'utilisateur CONNECTÉ, stocké en session.)
 */
@WebServlet(name = "UtilisateurServlet", urlPatterns = "/utilisateurs")
public class UtilisateurServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VUE_LISTE = "/WEB-INF/jsp/admin/liste.jsp";
    private static final String VUE_FORM = "/WEB-INF/jsp/admin/form.jsp";

    private final AuthService service = new AuthService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "liste";
        }
        try {
            switch (action) {
                case "nouveau":
                    req.setAttribute("compte", new Utilisateur());
                    vue(req, resp, VUE_FORM);
                    break;
                case "modifier":
                    req.setAttribute("compte", service.trouverUtilisateur(lireId(req)));
                    vue(req, resp, VUE_FORM);
                    break;
                default:
                    afficherListe(req, resp);
            }
        } catch (MetierException e) {
            journaliser(e);
            req.setAttribute("erreur", e.getMessage());
            afficherListe(req, resp);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "";
        }
        String ctx = req.getContextPath();
        try {
            switch (action) {
                case "creer": {
                    Utilisateur u = lireUtilisateur(req);
                    List<String> roles = AuthService.versListe(req.getParameterValues("roles"));
                    u.setRoles(roles);
                    try {
                        service.creerUtilisateur(u, req.getParameter("motdepasse"), roles);
                        flash(req, "Compte créé avec succès.");
                        resp.sendRedirect(ctx + "/utilisateurs");
                    } catch (MetierException e) {
                        journaliser(e);
                        req.setAttribute("erreur", e.getMessage());
                        req.setAttribute("compte", u);
                        vue(req, resp, VUE_FORM);
                    }
                    break;
                }
                case "modifier": {
                    Utilisateur u = lireUtilisateur(req);
                    u.setIdUtilisateur(lireId(req));
                    List<String> roles = AuthService.versListe(req.getParameterValues("roles"));
                    u.setRoles(roles);
                    try {
                        service.modifierUtilisateur(u, roles);
                        flash(req, "Compte modifié.");
                        resp.sendRedirect(ctx + "/utilisateurs");
                    } catch (MetierException e) {
                        journaliser(e);
                        req.setAttribute("erreur", e.getMessage());
                        req.setAttribute("compte", u);
                        vue(req, resp, VUE_FORM);
                    }
                    break;
                }
                case "motdepasse": {
                    int id = lireId(req);
                    service.reinitialiserMotDePasse(id, req.getParameter("nouveau"));
                    flash(req, "Mot de passe réinitialisé.");
                    resp.sendRedirect(ctx + "/utilisateurs?action=modifier&id=" + id);
                    break;
                }
                case "activer":
                    service.changerEtat(lireId(req), true);
                    flash(req, "Compte activé.");
                    resp.sendRedirect(ctx + "/utilisateurs");
                    break;
                case "desactiver":
                    service.changerEtat(lireId(req), false);
                    flash(req, "Compte désactivé.");
                    resp.sendRedirect(ctx + "/utilisateurs");
                    break;
                default:
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue.");
            }
        } catch (MetierException e) {
            journaliser(e);
            flashErreur(req, e.getMessage());
            resp.sendRedirect(ctx + "/utilisateurs");
        }
    }

    private void afficherListe(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<Utilisateur> liste;
        try {
            liste = service.listerUtilisateurs();
        } catch (MetierException e) {
            journaliser(e);
            req.setAttribute("erreur", e.getMessage());
            liste = Collections.emptyList();
        }
        req.setAttribute("liste", liste);
        vue(req, resp, VUE_LISTE);
    }

    private Utilisateur lireUtilisateur(HttpServletRequest req) {
        Utilisateur u = new Utilisateur();
        u.setNom(req.getParameter("nom"));
        u.setPrenom(req.getParameter("prenom"));
        u.setEmail(req.getParameter("email"));
        return u;
    }

    private static int lireId(HttpServletRequest req) throws MetierException {
        try {
            return Integer.parseInt(req.getParameter("id").trim());
        } catch (NumberFormatException | NullPointerException e) {
            throw new MetierException("Identifiant invalide.");
        }
    }

    private static String texte(String valeur) {
        return valeur == null ? "" : valeur.trim();
    }

    private static void flash(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flash", message);
    }

    private static void flashErreur(HttpServletRequest req, String message) {
        req.getSession().setAttribute("flashErreur", message);
    }

    private void journaliser(MetierException e) {
        if (e.getCause() != null) {
            log("Erreur technique", e.getCause());
        }
    }

    private void vue(HttpServletRequest req, HttpServletResponse resp, String chemin) throws ServletException, IOException {
        req.getRequestDispatcher(chemin).forward(req, resp);
    }
}
