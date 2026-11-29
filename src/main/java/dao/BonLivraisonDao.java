package dao;

/**
 * ============================================================================================
 * A RÉALISER PAR : MEMBRE B (Commandes et livraisons)
 * ============================================================================================
 * TÂCHE DANS CE FICHIER :
 * Accès SQL aux tables BON_LIVRAISON et LIGNE_BL :
 *  - inserer(cnx, bl) + ses lignes (retourner l'identifiant généré)
 *  - trouverParId(cnx, id) avec ses lignes (+ quantité déjà facturée par ligne : utile au Membre C)
 *  - lister / rechercher les BL (par commande, client, date)
 *  - modifierStatut(cnx, id, statut) pour l'annulation (statut ANNULE)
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
public class BonLivraisonDao {
}
