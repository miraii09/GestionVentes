# Choix de conception

Document exigé par l'énoncé. Toute décision modifiée en cours de route est notée ici.

## Décisions techniques (équipe)

| N° | Décision | Choix retenu |
|---|---|---|
| D1 | Serveur et JDK | Apache Tomcat **11**, JDK **26** (javac 26.0.2.1), compilation en `--release 17` |
| D2 | JSTL / EL | Non : scriptlets d'affichage + balises de beans (`jsp:useBean`, `jsp:getProperty`) |
| D3 | Contrôle d'accès | `AuthFilter` (Filter) accepté |
| D9 | Hachage des mots de passe | SHA-256 avec sel aléatoire (`MessageDigest`) |

Namespaces : Tomcat 11 = Servlet 6.1, Jakarta EE 11 → imports `jakarta.servlet.*` (pas de `javax.servlet.*`).

## Choix retenus par le socle (Membre A)

- Un utilisateur peut cumuler plusieurs rôles : table `UTILISATEUR_ROLE`.
- Un client ou un produit n'est jamais supprimé s'il a un historique : désactivation (`actif = 0`).
  Un client sans commande ni facture peut être supprimé.
- Le prix et la TVA d'un produit sont copiés dans chaque ligne de commande (le prix du catalogue peut changer sans effet sur l'historique).
- Taux de TVA stocké en pourcentage (`DECIMAL(5,2)`), montants en `DECIMAL(15,3)`.
- Dernier administrateur actif : impossible de le désactiver ou de lui retirer le rôle ADMIN.

## A compléter par le Membre B (livraisons)

- D5 : le stock diminue à la création du BL.  D8 : BL refusé si le stock est insuffisant.  D7 : annulation d'un document par statut.
- Explication du modèle pour les livraisons partielles (LIGNE_BL → LIGNE_COMMANDE, SUM des quantités livrées).

## A compléter par le Membre C (facturation)

- D4 : une facture peut regrouper un ou plusieurs BL d'un même client ; elle reprend uniquement les quantités livrées non encore facturées ;
  chaque ligne de facture garde le lien vers sa ligne de BL (facture → BL → commande).
- D6 : un règlement supérieur au reste à payer est refusé.
- Explication de l'anti-double facturation et des règlements partiels.
