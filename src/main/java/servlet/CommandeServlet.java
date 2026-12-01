package servlet;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Collections;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Client;
import model.Commande;
import model.LigneCommande;
import model.Produit;
import model.Utilisateur;
import service.ClientService;
import service.CommandeService;
import service.ProduitService;
import util.MetierException;

/**
 * Contrôleur des commandes (Membre 2).
 *
 *  GET  /commandes?action=liste (défaut) | nouveau | modifier&id= | detail&id=
 *  POST /commandes  action=creer | modifier | valider | annuler
 *
 * Attributs transmis aux JSP : "liste", "commande", "clients", "produits", "nbLignes", "erreur", "filtre...".
 * Après une écriture réussie : redirection (PRG) + message flash en session.
 */
@WebServlet(name = "CommandeServlet", urlPatterns = "/commandes")
public class CommandeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String VUE_LISTE = "/WEB-INF/jsp/commandes/liste.jsp";
    private static final String VUE_FORM = "/WEB-INF/jsp/commandes/form.jsp";
    private static final String VUE_DETAIL = "/WEB-INF/jsp/commandes/detail.jsp";
    /** Nombre de lignes de produit proposées dans le formulaire. */
    private static final int NB_LIGNES = 8;

    private final CommandeService service = new CommandeService();
    private final ClientService clientService = new ClientService();
    private final ProduitService produitService = new ProduitService();

    // ------------------------------------------------------------------ GET : consulter / afficher un formulaire

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "liste";
        }
        try {
            switch (action) {
                case "nouveau": {
                    Commande c = new Commande();
                    c.setDateCommande(LocalDate.now());
                    req.setAttribute("commande", c);
                    preparerFormulaire(req);
                    vue(req, resp, VUE_FORM);
                    break;
                }
                case "modifier": {
                    Commande c = service.trouver(lireId(req));
                    if (!Commande.BROUILLON.equals(c.getStatut())) {
                        throw new MetierException("Seule une commande en brouillon peut être modifiée.");
                    }
                    req.setAttribute("commande", c);
                    preparerFormulaire(req);
                    vue(req, resp, VUE_FORM);
                    break;
                }
                case "detail":
                    req.setAttribute("commande", service.trouver(lireId(req)));
                    vue(req, resp, VUE_DETAIL);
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

    // ------------------------------------------------------------------ POST : toute modification

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String action = req.getParameter("action");
        if (action == null) {
            action = "";
        }
        String ctx = req.getContextPath();
        try {
            switch (action){
case "creer": {
                    Commande c = lireCommande(req);
                    try {
                        int id = service.creer(c);
                        flash(req, "Commande " + c.getNumero() + " créée en brouillon.");
                        resp.sendRedirect(ctx + "/commandes?action=detail&id=" + id);
                    } catch (MetierException e) {
                        journaliser(e);
                        req.setAttribute("erreur", e.getMessage());
                        req.setAttribute("commande", c);
                        preparerFormulaire(req);
                        vue(req, resp, VUE_FORM);
                    }
                    break;
                }
                case "modifier": {
                    Commande c = lireCommande(req);
                    c.setIdCommande(lireId(req));
                    try {
                        service.modifierBrouillon(c);
                        flash(req, "Commande modifiée.");
                        resp.sendRedirect(ctx + "/commandes?action=detail&id=" + c.getIdCommande());
                    } catch (MetierException e) {
                        journaliser(e);
                        req.setAttribute("erreur", e.getMessage());
                        req.setAttribute("commande", c);
                        preparerFormulaire(req);
                        vue(req, resp, VUE_FORM);
                    }
                    break;
                }
                case "valider": {
                    int id = lireId(req);
                    service.valider(id);
                    flash(req, "Commande validée.");
                    resp.sendRedirect(ctx + "/commandes?action=detail&id=" + id);
                    break;
                }
                case "annuler": {
                    int id = lireId(req);
                    service.annuler(id);
                    flash(req, "Commande annulée.");
                    resp.sendRedirect(ctx + "/commandes?action=detail&id=" + id);
                    break;
                }
                default:
                    resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action inconnue.");
            }
        } catch (MetierException e) {
            // Erreur de règle de gestion (ex. validation refusée) : on revient sur la commande avec un message rouge.
            journaliser(e);
            flashErreur(req, e.getMessage());
            String id = req.getParameter("id");
            boolean idValide = id != null && id.matches("\\d+");
            resp.sendRedirect(ctx + "/commandes" + (idValide ? "?action=detail&id=" + id : ""));
        }
    }

    // ------------------------------------------------------------------ outils

    /** Affiche la liste avec les filtres de recherche (client, période, statut). */
    private void afficherListe(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        int idClient = entier(req.getParameter("client"));
        String du = texte(req.getParameter("du"));
        String au = texte(req.getParameter("au"));
        String statut = texte(req.getParameter("statut"));
        List<Commande> liste = Collections.emptyList();
        try {
            liste = service.lister(idClient, lireDate(du), lireDate(au), statut);
        } catch (MetierException e) {
            journaliser(e);
            req.setAttribute("erreur", e.getMessage());
        }
        req.setAttribute("liste", liste);
        req.setAttribute("filtreClient", idClient);
        req.setAttribute("filtreDu", du);
        req.setAttribute("filtreAu", au);
        req.setAttribute("filtreStatut", statut);
        try {
            req.setAttribute("clients", clientService.lister("", true));
        } catch (MetierException e) {
            journaliser(e);
            req.setAttribute("clients", Collections.emptyList());
        }
        vue(req, resp, VUE_LISTE);
    }

    /** Fournit au formulaire la liste des clients actifs et des produits actifs. */
    private void preparerFormulaire(HttpServletRequest req) {
        List<Client> clients = Collections.emptyList();
        List<Produit> produits = Collections.emptyList();
        try {
            clients = clientService.lister("", false);
            produits = produitService.lister("", false);
        } catch (MetierException e) {
            journaliser(e);
            req.setAttribute("erreur", e.getMessage());
        }
        req.setAttribute("clients", clients);
        req.setAttribute("produits", produits);
        req.setAttribute("nbLignes", NB_LIGNES);
    }

    /**
     * Construit une Commande à partir du formulaire. Les lignes arrivent sous forme de deux listes parallèles
     * (idProduit[i] et quantite[i]). Une ligne sans produit est ignorée. Les contrôles sont faits par le service.
     */
    private Commande lireCommande(HttpServletRequest req) throws MetierException {
        Commande c = new Commande();
        c.setIdClient(entier(req.getParameter("idClient")));
        c.setDateCommande(lireDate(texte(req.getParameter("dateCommande"))));
        Utilisateur u = (Utilisateur) req.getSession().getAttribute("utilisateur");
        if (u != null) {
            c.setIdUtilisateur(u.getIdUtilisateur());
        }
        String[] produits = req.getParameterValues("idProduit");
        String[] quantites = req.getParameterValues("quantite");
        if (produits != null) {
            for (int i = 0; i < produits.length; i++) {
                int idProduit = entier(produits[i]);
                if (idProduit <= 0) {
                    continue;
                }
                LigneCommande l = new LigneCommande();
                l.setIdProduit(idProduit);
                l.setQuantite(quantites != null && i < quantites.length ? entier(quantites[i]) : 0);
                c.getLignes().add(l);
            }
        }
        return c;
    }

    /** Date au format AAAA-MM-JJ (champ date HTML) ; vide = null. */
    private static LocalDate lireDate(String valeur) throws MetierException {
        if (valeur == null || valeur.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(valeur.trim());
        } catch (DateTimeParseException e) {
            throw new MetierException("Date invalide : " + valeur);
        }
    }

    /** Entier tolérant : vide ou non numérique = 0 (le service refusera alors la valeur si elle est obligatoire). */
    private static int entier(String valeur) {
        try {
            return Integer.parseInt(valeur.trim());
        } catch (NumberFormatException | NullPointerException e) {
            return 0;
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
