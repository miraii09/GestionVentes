/* =====================================================================================
   Données de test. À exécuter UNE SEULE FOIS, juste après 01_schema.sql
   (pour repartir de zéro : relancer 01_schema.sql puis ce fichier).

   Comptes de test : mot de passe de TOUS les comptes = Test1234!
     admin@gv.tn         ADMIN
     commercial@gv.tn    COMMERCIAL
     magasinier@gv.tn    MAGASINIER
     comptable@gv.tn     COMPTABLE
     polyvalent@gv.tn    les 4 rôles (pratique pour dérouler un scénario complet)
   ===================================================================================== */
USE GestionVentes;
GO

/* ---------- Membre A : référentiels ---------- */

-- Utilisateurs et rôles
INSERT INTO dbo.UTILISATEUR (nom, prenom, email, mot_de_passe, actif)
VALUES (N'Admin', N'Système', N'admin@gv.tn', N'badGcVblPp0VOgQgcH6lgw==:D4BUr6yC5NFZ3CHx9hmyTxdAlj7X3c/N3Z0L4BQMNrc=', 1);
INSERT INTO dbo.UTILISATEUR_ROLE (id_utilisateur, role) SELECT id_utilisateur, N'ADMIN' FROM dbo.UTILISATEUR WHERE email = N'admin@gv.tn';

INSERT INTO dbo.UTILISATEUR (nom, prenom, email, mot_de_passe, actif)
VALUES (N'Ben Salah', N'Karim', N'commercial@gv.tn', N'iAk4erxlAyxDWcqin2+Rbw==:exG0hL+Q1D/GEwNYvurj5g1DPprUTeLVJLVi/LFoetQ=', 1);
INSERT INTO dbo.UTILISATEUR_ROLE (id_utilisateur, role) SELECT id_utilisateur, N'COMMERCIAL' FROM dbo.UTILISATEUR WHERE email = N'commercial@gv.tn';

INSERT INTO dbo.UTILISATEUR (nom, prenom, email, mot_de_passe, actif)
VALUES (N'Trabelsi', N'Sonia', N'magasinier@gv.tn', N'NkTCNJGvQxRP8Ic95YwC3A==:FkZo92ivMhSTUpnECqm7OJ0uMrIXqbwjfOGbLq6B+tc=', 1);
INSERT INTO dbo.UTILISATEUR_ROLE (id_utilisateur, role) SELECT id_utilisateur, N'MAGASINIER' FROM dbo.UTILISATEUR WHERE email = N'magasinier@gv.tn';

INSERT INTO dbo.UTILISATEUR (nom, prenom, email, mot_de_passe, actif)
VALUES (N'Mansour', N'Hela', N'comptable@gv.tn', N'TPLYIzm0Hq9li1oXXSXQEQ==:g9y+FpgydbIUpjQ2Rns4ZP3VOSIUM0wFl3i7Y2ExNws=', 1);
INSERT INTO dbo.UTILISATEUR_ROLE (id_utilisateur, role) SELECT id_utilisateur, N'COMPTABLE' FROM dbo.UTILISATEUR WHERE email = N'comptable@gv.tn';

INSERT INTO dbo.UTILISATEUR (nom, prenom, email, mot_de_passe, actif)
VALUES (N'Polyvalent', N'Test', N'polyvalent@gv.tn', N'Sm2R4qc8Uu+vrg0+weABiw==:zuA0taz1jphdS4FukHVIwa6hFOWOoyj1MMLIRIGBe6o=', 1);
INSERT INTO dbo.UTILISATEUR_ROLE (id_utilisateur, role) SELECT id_utilisateur, N'ADMIN' FROM dbo.UTILISATEUR WHERE email = N'polyvalent@gv.tn';
INSERT INTO dbo.UTILISATEUR_ROLE (id_utilisateur, role) SELECT id_utilisateur, N'COMMERCIAL' FROM dbo.UTILISATEUR WHERE email = N'polyvalent@gv.tn';
INSERT INTO dbo.UTILISATEUR_ROLE (id_utilisateur, role) SELECT id_utilisateur, N'MAGASINIER' FROM dbo.UTILISATEUR WHERE email = N'polyvalent@gv.tn';
INSERT INTO dbo.UTILISATEUR_ROLE (id_utilisateur, role) SELECT id_utilisateur, N'COMPTABLE' FROM dbo.UTILISATEUR WHERE email = N'polyvalent@gv.tn';


-- Clients
INSERT INTO dbo.CLIENT (raison_sociale, adresse, telephone, email, identifiant_fiscal, actif) VALUES
(N'Société Atlas SARL',   N'12 rue de la Liberté, Tunis',   N'71 123 456', N'contact@atlas.tn',   N'1234567/A/M/000', 1),
(N'Boutique El Medina',   N'5 avenue Habib Bourguiba, Sfax', N'74 987 654', N'elmedina@example.tn', N'7654321/B/M/000', 1),
(N'Ahmed Gharbi',         N'8 rue des Orangers, Bizerte',    N'22 333 444', N'ahmed.gharbi@example.tn', NULL, 1),
(N'Ancienne Entreprise Zied', N'Zone industrielle, Sousse',  N'73 555 666', NULL, N'1112223/C/M/000', 0);

-- Produits (taux de TVA en %, prix HT en dinars)
INSERT INTO dbo.PRODUIT (reference, designation, prix_ht, taux_tva, quantite_stock, actif) VALUES
(N'PRD-001', N'Ordinateur portable 15"',        1850.000, 19.00,  25, 1),
(N'PRD-002', N'Souris sans fil',                  25.500, 19.00, 120, 1),
(N'PRD-003', N'Clavier mécanique',                89.900, 19.00,  60, 1),
(N'PRD-004', N'Ramette papier A4 (500 feuilles)',  9.750, 13.00, 300, 1),
(N'PRD-005', N'Livre de comptabilité',            14.000,  7.00,  40, 1),
(N'PRD-006', N'Imprimante laser (rupture)',      620.000, 19.00,   0, 1),
(N'PRD-007', N'Ancien modèle de scanner',        150.000, 19.00,   5, 0);
GO


/* ---------- Membre B : commandes et BL fictifs ---------- */
-- CMD-2026-0001 : VALIDEE, 1 BL partiel (2 portables commandes, 1 livre ; 20 ramettes, 5 livrees)
INSERT INTO dbo.COMMANDE (numero, date_commande, statut, id_client, id_utilisateur)
SELECT N'CMD-2026-0001', '2026-11-20', N'PARTIELLEMENT_LIVREE',
       (SELECT id_client FROM dbo.CLIENT WHERE raison_sociale = N'Société Atlas SARL'),
       (SELECT id_utilisateur FROM dbo.UTILISATEUR WHERE email = N'commercial@gv.tn');
INSERT INTO dbo.LIGNE_COMMANDE (id_commande, id_produit, quantite, prix_unitaire_ht, taux_tva)
SELECT c.id_commande, p.id_produit, v.q, p.prix_ht, p.taux_tva
FROM dbo.COMMANDE c
JOIN (VALUES (N'PRD-001', 2), (N'PRD-004', 20)) AS v(ref, q) ON 1 = 1
JOIN dbo.PRODUIT p ON p.reference = v.ref
WHERE c.numero = N'CMD-2026-0001';
INSERT INTO dbo.BON_LIVRAISON (numero, date_bl, statut, id_commande)
SELECT N'BL-2026-0001', '2026-11-22', N'ETABLI', id_commande FROM dbo.COMMANDE WHERE numero = N'CMD-2026-0001';
INSERT INTO dbo.LIGNE_BL (id_bl, id_ligne_commande, quantite_livree)
SELECT b.id_bl, lc.id_ligne, CASE p.reference WHEN N'PRD-001' THEN 1 ELSE 5 END
FROM dbo.BON_LIVRAISON b
JOIN dbo.LIGNE_COMMANDE lc ON lc.id_commande = b.id_commande
JOIN dbo.PRODUIT p ON p.id_produit = lc.id_produit
WHERE b.numero = N'BL-2026-0001';
UPDATE dbo.PRODUIT SET quantite_stock = quantite_stock - 1 WHERE reference = N'PRD-001';
UPDATE dbo.PRODUIT SET quantite_stock = quantite_stock - 5 WHERE reference = N'PRD-004';
GO
/* ---------- Membre C : AJOUTER ICI des factures (avec lignes) et des règlements fictifs ----------
   Insérer par exemple : 1 facture non réglée, 1 facture partiellement réglée, 1 facture réglée.
   Numéros au format FAC-2026-0001.
*/
GO
