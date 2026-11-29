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
