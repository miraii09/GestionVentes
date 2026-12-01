# Plan de tests (scénarios obligatoires de l'énoncé)

Pour chaque scénario : données de départ, action, résultat attendu, résultat obtenu, capture d'écran, requête SQL de preuve
(`database/03_verifications.sql`). Comptes : voir README (mot de passe `Test1234!`).

| N° | Scénario | Resp. | Statut |
|---|---|---|---|
| 1 | Créer un client et plusieurs produits, vérifier leur présence dans les listes | A | à faire |
| 2 | Créer une commande avec au moins 2 produits, vérifier HT, TVA, TTC | B | à faire |
| 3 | Valider la commande, créer un premier BL partiel | B | à faire |
| 4 | Deuxième BL pour le solde ; quantité supérieure au commandé refusée | B | à faire |
| 5 | Facture depuis les quantités livrées ; absence de double facturation | C | à faire |
| 6 | Premier règlement partiel : reste à payer et statut | C | à faire |
| 7 | Règlement du solde : facture « réglée » | C | à faire |
| 8 | Opérations interdites (accès sans droit, quantité négative, livraison excessive, règlement > solde) | A, B, C | à faire |

## Scénario 1 (Membre A) : procédure

1. Se connecter avec `commercial@gv.tn`, ouvrir **Clients**, créer un client (raison sociale obligatoire).
2. Vérifier qu'il apparaît dans la liste et dans la recherche (par nom, téléphone, email).
3. Se connecter avec `magasinier@gv.tn`, ouvrir **Produits**, créer 3 produits (référence unique, prix, TVA, stock).
4. Vérifier leur présence dans la liste, la recherche par référence / désignation, la colonne Disponibilité.
5. Preuve SQL : requêtes « Clients et produits » de `03_verifications.sql`.

Résultat obtenu : _à compléter_ · Captures : _à joindre_

## Scénario 8 (partie Membre A) : interdits

- Connecté en `comptable@gv.tn`, ouvrir `/utilisateurs` ou `/produits?action=nouveau` en écriture → **403**.
- Sans connexion, ouvrir `/clients` → redirection vers la page de connexion.
- Produit avec stock négatif, prix négatif, référence déjà utilisée → refusé avec un message clair.
- Désactiver le dernier administrateur actif → refusé.

Résultat obtenu : _à compléter_


## Scénarios 3 et 4 (Membre B) : bons de livraison

1. Valider `CMD-2026-0001` (2 ordinateurs, 20 ramettes), ouvrir **Créer un bon de livraison**.
2. Livrer 1 ordinateur et 5 ramettes : `BL-2026-0001` créé, commande `PARTIELLEMENT_LIVREE`, colonnes Livré et Reste à livrer mises à jour, stock diminué.
3. Saisir une quantité supérieure au reste (16 ramettes pour un reste de 15) : refus, message « Quantité trop élevée pour PRD-004 : reste à livrer = 15. », aucun BL créé.
4. Livrer le solde : commande `LIVREE`. Annuler un BL : stock restitué, statut de la commande recalculé.
5. Preuve SQL : requêtes « Membre B » de `03_verifications.sql`.

Résultat obtenu : conforme · Captures : `docs/captures/`

## Scénario 8 (partie Membre B) : interdits

- Quantité supérieure au reste à livrer : refusée avec message.
- 0 partout dans le formulaire : « Saisissez au moins une quantité à livrer. »
- BL sur une commande `BROUILLON` : refusé (statut actuel : BROUILLON).
- Compte sans droit d'écriture sur `bl` : accès refusé.

Résultat obtenu : _à compléter avec ce que tu as réellement vu_ · Captures : `docs/captures/`