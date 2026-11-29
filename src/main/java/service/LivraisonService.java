package service;

/**
 * ============================================================================================
 * A RÉALISER PAR : MEMBRE B (Commandes et livraisons)
 * ============================================================================================
 * TÂCHE DANS CE FICHIER :
 * Règles métier des bons de livraison (R5, R6, R7, D5, D8) EN TRANSACTION (setAutoCommit(false) / commit / rollback) :
 *  - créer un BL depuis une commande VALIDEE ou PARTIELLEMENT_LIVREE
 *  - refuser une quantité <= 0 ou supérieure au reste à livrer (CommandeDao.quantiteRestanteALivrer)
 *  - diminuer le stock (ProduitDao.decrementerStock : refuser le BL si le stock est insuffisant)
 *  - recalculer le statut de la commande ; numéro via Numerotation.BON_LIVRAISON
 *  - annuler un BL (si non facturé) : statut ANNULE + restitution du stock (ProduitDao.incrementerStock)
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
public class LivraisonService {
}
