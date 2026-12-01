/* =====================================================================================
   Requêtes de vérification : elles prouvent la cohérence des données PAR LA BASE
   (l'énoncé demande que les opérations soient "vérifiables à travers la base de données").
   Exécuter après chaque scénario de test et coller le résultat dans docs/plan_de_tests.md.
   ===================================================================================== */
USE GestionVentes;
GO

/* ---------- Membre A : référentiels et comptes ---------- */

-- Comptes et rôles
SELECT u.id_utilisateur, u.email, u.actif, STRING_AGG(r.role, ', ') AS roles
FROM dbo.UTILISATEUR u LEFT JOIN dbo.UTILISATEUR_ROLE r ON r.id_utilisateur = u.id_utilisateur
GROUP BY u.id_utilisateur, u.email, u.actif;

-- Anomalie attendue : 0 ligne (un compte actif doit avoir au moins un rôle)
SELECT u.email FROM dbo.UTILISATEUR u
WHERE u.actif = 1 AND NOT EXISTS (SELECT 1 FROM dbo.UTILISATEUR_ROLE r WHERE r.id_utilisateur = u.id_utilisateur);

-- Clients et produits (scénario 1)
SELECT * FROM dbo.CLIENT ORDER BY id_client;
SELECT id_produit, reference, designation, prix_ht, taux_tva, quantite_stock, actif FROM dbo.PRODUIT ORDER BY id_produit;
GO

/* ---------- Membre B : AJOUTER ICI ----------
   - Montants HT / TVA / TTC par commande (scénario 2)
   - Quantité commandée / livrée / reste à livrer par ligne de commande (scénarios 3 et 4)
   - Anomalie attendue 0 ligne : lignes où SUM(quantite_livree) des BL non annulés > quantite commandée
   - Stock des produits avant / après livraison
*/

/* ---------- Membre C : AJOUTER ICI ----------
   - Quantité livrée / facturée / reste à facturer par ligne de BL (scénario 5)
   - Anomalie attendue 0 ligne : lignes de BL dont SUM(quantite_facturee) des factures non annulées > quantite_livree
   - Montant TTC / total réglé / reste à payer / statut par facture (scénarios 6 et 7)
   - Anomalie attendue 0 ligne : factures dont le total des règlements > montant_ttc
*/
GO

/* ---------- Membre B : bons de livraison ---------- */

-- Quantité commandée / livrée / reste à livrer par ligne de commande (scénarios 3 et 4)
SELECT lc.id_ligne, c.numero, p.reference, lc.quantite AS commande,
       ISNULL(SUM(CASE WHEN b.statut <> 'ANNULE' THEN lb.quantite_livree END), 0) AS livre,
       lc.quantite - ISNULL(SUM(CASE WHEN b.statut <> 'ANNULE' THEN lb.quantite_livree END), 0) AS reste_a_livrer
FROM dbo.LIGNE_COMMANDE lc
JOIN dbo.COMMANDE c ON c.id_commande = lc.id_commande
JOIN dbo.PRODUIT p ON p.id_produit = lc.id_produit
LEFT JOIN dbo.LIGNE_BL lb ON lb.id_ligne_commande = lc.id_ligne
LEFT JOIN dbo.BON_LIVRAISON b ON b.id_bl = lb.id_bl
GROUP BY lc.id_ligne, c.numero, p.reference, lc.quantite;

-- Anomalie attendue : 0 ligne (livré > commandé)
SELECT lc.id_ligne
FROM dbo.LIGNE_COMMANDE lc
LEFT JOIN dbo.LIGNE_BL lb ON lb.id_ligne_commande = lc.id_ligne
LEFT JOIN dbo.BON_LIVRAISON b ON b.id_bl = lb.id_bl
GROUP BY lc.id_ligne, lc.quantite
HAVING ISNULL(SUM(CASE WHEN b.statut <> 'ANNULE' THEN lb.quantite_livree END), 0) > lc.quantite;

-- Stock des produits après livraison
SELECT id_produit, reference, designation, quantite_stock FROM dbo.PRODUIT ORDER BY id_produit;
GO