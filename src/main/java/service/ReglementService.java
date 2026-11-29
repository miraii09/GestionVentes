package service;

/**
 * ============================================================================================
 * A RÉALISER PAR : MEMBRE C (Facturation, règlements, pilotage)
 * ============================================================================================
 * TÂCHE DANS CE FICHIER :
 * Règles métier des règlements (R9, R10, D6) EN TRANSACTION :
 *  - refuser un montant <= 0 ou supérieur au reste à payer
 *  - enregistrer le règlement puis recalculer le statut de la facture (NON_REGLEE / PARTIELLEMENT_REGLEE / REGLEE)
 *  - calculer le reste à payer = montant TTC - total des règlements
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
public class ReglementService {
}
