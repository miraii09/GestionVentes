package dao;

/**
 * ============================================================================================
 * A RÉALISER PAR : MEMBRE B (Commandes et livraisons)
 * ============================================================================================
 * TÂCHE DANS CE FICHIER :
 * Accès SQL aux tables COMMANDE et LIGNE_COMMANDE (PreparedStatement uniquement ; chaque méthode reçoit la Connection) :
 *  - inserer(cnx, commande) / inserer ligne : copier prix_unitaire_ht et taux_tva du produit (règle R3)
 *  - trouverParId(cnx, id) avec ses lignes (+ quantité déjà livrée par ligne = SUM(LIGNE_BL.quantite_livree) des BL non annulés)
 *  - rechercher(cnx, idClient, dateDebut, dateFin, statut) : recherche par client, date ou statut
 *  - modifierStatut(cnx, id, statut) ; supprimer/modifier les lignes d'un BROUILLON
 *  - quantiteRestanteALivrer(cnx, idLigneCommande) : sert au contrôle de la règle R6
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
public class CommandeDao {
}
