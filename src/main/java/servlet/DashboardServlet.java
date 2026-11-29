package servlet;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * ============================================================================================
 * A RÉALISER PAR : MEMBRE C (Facturation, règlements, pilotage)
 * ============================================================================================
 * TÂCHE DANS CE FICHIER :
 * Contrôleur du tableau de bord ET du suivi d'une commande. URL : /dashboard
 *  GET  (défaut) tableau de bord | action=suivi&id= (suivi d'une commande)
 * Attributs vers les JSP : "stats", "suivi", "erreur".
 * Vues à créer : WEB-INF/jsp/dashboard.jsp, WEB-INF/jsp/commandes/suivi.jsp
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
@WebServlet(name = "DashboardServlet", urlPatterns = "/dashboard")
public class DashboardServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;

    /** Réponse provisoire : à REMPLACER par l'implémentation (doGet/doPost, voir la tâche ci-dessus). */
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.sendError(HttpServletResponse.SC_NOT_IMPLEMENTED, "Module non implémenté (MEMBRE C (Facturation, règlements, pilotage)).");
    }
}
