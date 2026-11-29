package dao;

/**
 * ============================================================================================
 * A RÉALISER PAR : MEMBRE C (Facturation, règlements, pilotage)
 * ============================================================================================
 * TÂCHE DANS CE FICHIER :
 * Requêtes d'agrégation du tableau de bord (lecture seule) :
 *  - nombre de commandes, montant des ventes, factures non réglées, règlements enregistrés
 *  - données du « suivi » d'une commande : reste à livrer, reste à facturer, reste à payer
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
public class StatsDao {
}
