package dao;

/**
 * ============================================================================================
 * A RÉALISER PAR : MEMBRE C (Facturation, règlements, pilotage)
 * ============================================================================================
 * TÂCHE DANS CE FICHIER :
 * Accès SQL aux tables FACTURE et LIGNE_FACTURE :
 *  - inserer(cnx, facture) + lignes (retourner l'identifiant) ; modifierStatut(cnx, id, statut)
 *  - trouverParId(cnx, id) avec lignes et total réglé (Facture.montantRegle)
 *  - rechercher(cnx, numero, idClient, statut) : recherche par numéro, client ou statut de règlement
 *  - lignes de BL facturables : quantite_livree - SUM(quantite_facturee) des factures non annulées (règle R8)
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
public class FactureDao {
}
