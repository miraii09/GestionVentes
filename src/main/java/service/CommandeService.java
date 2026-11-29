package service;

/**
 * ============================================================================================
 * A RÉALISER PAR : MEMBRE B (Commandes et livraisons)
 * ============================================================================================
 * TÂCHE DANS CE FICHIER :
 * Règles métier des commandes (R1 à R4, R11) :
 *  - créer une commande (numéro via Numerotation, statut BROUILLON) avec plusieurs lignes ; prix et TVA copiés du produit
 *  - calculer HT / TVA / TTC : utiliser Commande.recalculerMontants() (déjà fourni dans le bean)
 *  - valider : refuser si aucune ligne, quantité <= 0 ou donnée incohérente (BROUILLON -> VALIDEE)
 *  - annuler : seulement si aucun BL n'existe (statut ANNULEE, jamais de suppression d'une commande validée)
 *  - lister / rechercher / détail ; recalculer le statut (PARTIELLEMENT_LIVREE / LIVREE) après un BL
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
public class CommandeService {
}
