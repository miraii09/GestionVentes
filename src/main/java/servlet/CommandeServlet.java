package servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * ============================================================================================
 * A RÉALISER PAR : MEMBRE B (Commandes et livraisons)
 * ============================================================================================
 * TÂCHE DANS CE FICHIER :
 * Contrôleur des commandes. URL : /commandes
 *  GET  action=liste (recherche client/date/statut) | nouveau | detail&id=
 *  POST action=creer | valider | annuler (ajout des lignes : à vous de choisir, ex. action=ajouterLigne)
 * Attributs vers les JSP : "liste", "commande", "erreur", "message". Après POST réussi : redirection (PRG).
 * Vues à créer : WEB-INF/jsp/commandes/liste.jsp, form.jsp, detail.jsp
 *
 * FOURNI PAR LE MEMBRE A (voir README.md, section "Conventions") :
 *  - util.DBConnection.getConnection()  (toujours en try-with-resources), util.MetierException
 *  - util.Numerotation.prochainNumero(cnx, Numerotation.COMMANDE | BON_LIVRAISON | FACTURE)
 *  - util.HtmlUtil.esc(...) et HtmlUtil.montant(...) pour l'affichage dans les JSP
 *  - dao.ProduitDao : trouverParId, decrementerStock, incrementerStock
 *  - filter.AuthFilter : contrôle d'accès déjà en place (matrice lecture/écriture par URL)
 *  - gabarit JSP : header.jsp / footer.jsp, messages flash (session) et attribut "erreur"
 * ============================================================================================
 */
@WebServlet(name = "CommandeServlet", urlPatterns = "/commandes")
public class CommandeServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** Réponse provisoire : à REMPLACER par l'implémentation (doGet/doPost, voir la tâche ci-dessus). */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendError(HttpServletResponse.SC_NOT_IMPLEMENTED, "Module non implémenté (MEMBRE B (Commandes et livraisons)).");
    }
}
