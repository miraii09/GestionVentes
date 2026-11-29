package service;

/**
 * ============================================================================================
 * A RÉALISER PAR : MEMBRE C (Facturation, règlements, pilotage)
 * ============================================================================================
 * TÂCHE DANS CE FICHIER :
 * Règles métier de la facturation (R8, R11, D4) EN TRANSACTION :
 *  - créer une facture depuis un ou plusieurs BL d'un MÊME client (choix de conception D4 à documenter dans docs/choix_conception.md)
 *  - refuser toute quantité > reste à facturer (anti-double facturation) ; numéro via Numerotation.FACTURE
 *  - calculer HT / TVA / TTC à partir des lignes facturées (prix et TVA copiés de la ligne de commande)
 *  - annuler une facture (seulement si aucun règlement) ; lister / rechercher / détail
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
public class FactureService {
}
