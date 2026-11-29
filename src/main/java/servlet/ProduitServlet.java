package servlet;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Produit;
import service.ProduitService;
import util.MetierException;

/**
 * Gestion des produits et du stock (Membre A).
 *
 *  GET  /produits?action=liste (défaut) | nouveau | modifier&id=
 *  POST /produits  action=creer | modifier | desactiver | reactiver
 *
 * Attributs transmis aux JSP : "liste", "produit", "erreur", "q", "inactifs".
 */
@WebServlet(name = "ProduitServlet", urlPatterns = "/produits")
public class ProduitServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VUE_LISTE = "/WEB-INF/jsp/produits/liste.jsp";
    private static final String VUE_FORM = "/WEB-INF/jsp/produits/form.jsp";

    private final ProduitService service = new ProduitService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "liste";
        }
        try {
            switch (action) {
                case "nouveau":
                    req.setAttribute("produit", new Produit());
                    vue(req, resp, VUE_FORM);
                    break;
                case "modifier":
                    req.setAttribute("produit", service.trouver(lireId(req)));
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
                case "creer":
                case "modifier": {
                    boolean creation = "creer".equals(action);
                    Produit p = new Produit();
                    String erreurSaisie = lireProduit(req, p);
                    if (!creation) {
                        p.setIdProduit(lireId(req));
                    }
                    try {
                        if (erreurSaisie != null) {
                            throw new MetierException(erreurSaisie);
                        }
                        if (creation) {
                            service.creer(p);
                            flash(req, "Produit créé avec succès.");
                        } else {
                            service.modifier(p);
                            flash(req, "Produit modifié.");
                        }
                        resp.sendRedirect(ctx + "/produits");
                    } catch (MetierException e) {
                        journaliser(e);
                        req.setAttribute("erreur", e.getMessage());
                        req.setAttribute("produit", p);
                        vue(req, resp, VUE_FORM);
                    }
                    break;
                }
                case "desactiver":
                    service.desactiver(lireId(req));
                    flash(req, "Produit désactivé : il n'apparaît plus dans les listes courantes.");
                    resp.sendRedirect(ctx + "/produits");
                    break;
                case "reactiver":
                    service.reactiver(lireId(req));
                    flash(req, "Produit réactivé.");
                    resp.sendRedirect(ctx + "/produits");
                    break;
                default:
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue.");
            }
        } catch (MetierException e) {
            journaliser(e);
            flashErreur(req, e.getMessage());
            resp.sendRedirect(ctx + "/produits");
        }
    }

    private void afficherListe(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String q = texte(req.getParameter("q"));
        boolean inactifs = "1".equals(req.getParameter("inactifs"));
        List<Produit> liste;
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

    /**
     * Remplit le produit à partir du formulaire. Les champs texte sont toujours remplis (pour réafficher la
     * saisie). Retourne un message d'erreur si un champ numérique est illisible, sinon null.
     */
    private String lireProduit(HttpServletRequest req, Produit p) {
        p.setReference(req.getParameter("reference"));
        p.setDesignation(req.getParameter("designation"));
        try {
            p.setPrixHt(lireDecimal(req, "prixHt", "Le prix unitaire HT"));
            p.setTauxTva(lireDecimal(req, "tauxTva", "Le taux de TVA"));
            p.setQuantiteStock(lireEntier(req, "quantiteStock", "La quantité en stock"));
        } catch (MetierException e) {
            return e.getMessage();
        }
        return null;
    }

    private static BigDecimal lireDecimal(HttpServletRequest req, String nom, String libelle) throws MetierException {
        String s = texte(req.getParameter(nom)).replace(',', '.');
        if (s.isEmpty()) {
            throw new MetierException(libelle + " est obligatoire.");
        }
        try {
            return new BigDecimal(s);
        } catch (NumberFormatException e) {
            throw new MetierException(libelle + " doit être un nombre (ex. 12.500).");
        }
    }

    private static int lireEntier(HttpServletRequest req, String nom, String libelle) throws MetierException {
        String s = texte(req.getParameter(nom));
        if (s.isEmpty()) {
            throw new MetierException(libelle + " est obligatoire.");
        }
        try {
            return Integer.parseInt(s);
        } catch (NumberFormatException e) {
            throw new MetierException(libelle + " doit être un nombre entier.");
        }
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
