package servlet;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Client;
import service.ClientService;
import util.MetierException;

/**
 * Gestion des clients (Membre A).
 *
 *  GET  /clients?action=liste (défaut) | nouveau | modifier&id= | detail&id=
 *  POST /clients  action=creer | modifier | desactiver | reactiver | supprimer
 *
 * Attributs transmis aux JSP : "liste", "client", "commandes", "factures", "erreur", "q", "inactifs".
 * Après une écriture réussie : redirection (PRG) + message flash en session.
 */
@WebServlet(name = "ClientServlet", urlPatterns = "/clients")
public class ClientServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VUE_LISTE = "/WEB-INF/jsp/clients/liste.jsp";
    private static final String VUE_FORM = "/WEB-INF/jsp/clients/form.jsp";
    private static final String VUE_DETAIL = "/WEB-INF/jsp/clients/detail.jsp";

    private final ClientService service = new ClientService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "liste";
        }
        try {
            switch (action) {
                case "nouveau":
                    req.setAttribute("client", new Client());
                    vue(req, resp, VUE_FORM);
                    break;
                case "modifier":
                    req.setAttribute("client", service.trouver(lireId(req)));
                    vue(req, resp, VUE_FORM);
                    break;
                case "detail": {
                    int id = lireId(req);
                    req.setAttribute("client", service.trouver(id));
                    req.setAttribute("commandes", service.historiqueCommandes(id));
                    req.setAttribute("factures", service.historiqueFactures(id));
                    vue(req, resp, VUE_DETAIL);
                    break;
                }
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
                    Client c = lireClient(req);
                    try {
                        int id = service.creer(c);
                        flash(req, "Client créé avec succès.");
                        resp.sendRedirect(ctx + "/clients?action=detail&id=" + id);
                    } catch (MetierException e) {
                        journaliser(e);
                        req.setAttribute("erreur", e.getMessage());
                        req.setAttribute("client", c);
                        vue(req, resp, VUE_FORM);
                    }
                    break;
                }
                case "modifier": {
                    Client c = lireClient(req);
                    c.setIdClient(lireId(req));
                    try {
                        service.modifier(c);
                        flash(req, "Client modifié.");
                        resp.sendRedirect(ctx + "/clients?action=detail&id=" + c.getIdClient());
                    } catch (MetierException e) {
                        journaliser(e);
                        req.setAttribute("erreur", e.getMessage());
                        req.setAttribute("client", c);
                        vue(req, resp, VUE_FORM);
                    }
                    break;
                }
                case "desactiver": {
                    int id = lireId(req);
                    service.desactiver(id);
                    flash(req, "Client désactivé (son historique est conservé).");
                    resp.sendRedirect(ctx + "/clients?action=detail&id=" + id);
                    break;
                }
                case "reactiver": {
                    int id = lireId(req);
                    service.reactiver(id);
                    flash(req, "Client réactivé.");
                    resp.sendRedirect(ctx + "/clients?action=detail&id=" + id);
                    break;
                }
                case "supprimer":
                    service.supprimer(lireId(req));
                    flash(req, "Client supprimé.");
                    resp.sendRedirect(ctx + "/clients");
                    break;
                default:
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue.");
            }
        } catch (MetierException e) {
            journaliser(e);
            flashErreur(req, e.getMessage());
            resp.sendRedirect(ctx + "/clients");
        }
    }

    private void afficherListe(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = texte(req.getParameter("q"));
        boolean inactifs = "1".equals(req.getParameter("inactifs"));
        List<Client> liste;
        try {
            liste = service.lister(q, inactifs);
        } catch (MetierException e) {
            journaliser(e);
            req.setAttribute("erreur", e.getMessage());
            liste = Collections.emptyList();
        }
        req.setAttribute("liste", liste);
        req.setAttribute("q", q);
        req.setAttribute("inactifs", inactifs);
        vue(req, resp, VUE_LISTE);
    }

    /** Construit un Client à partir des champs du formulaire (la validation est faite par le service). */
    private Client lireClient(HttpServletRequest req) {
        Client c = new Client();
        c.setRaisonSociale(req.getParameter("raisonSociale"));
        c.setAdresse(req.getParameter("adresse"));
        c.setTelephone(req.getParameter("telephone"));
        c.setEmail(req.getParameter("email"));
        c.setIdentifiantFiscal(req.getParameter("identifiantFiscal"));
        c.setActif(true);
        return c;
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
