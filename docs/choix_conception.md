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

## Livraisons (Membre B)

- **D5** : le stock du produit diminue à la création du BL, pas à la validation de la commande.
- **D8** : un BL est refusé si la quantité livrée dépasse le stock disponible (le `UPDATE` ne s'applique que si `quantite_stock >= quantité`, sinon rollback de toute la transaction).
- **D7** : un document émis n'est jamais supprimé. Une commande sans BL peut passer à `ANNULEE`. Un BL non facturé peut passer à `ANNULE` : le stock est alors restitué et le statut de la commande recalculé.

### Comment le modèle gère les livraisons partielles

Chaque `LIGNE_BL` pointe vers une `LIGNE_COMMANDE` (`id_ligne_commande`) et porte une `quantite_livree` strictement positive. La quantité déjà livrée d'une ligne de commande est la somme des `quantite_livree` des BL dont le statut est `ETABLI`. Le reste à livrer vaut `quantite commandée - quantité déjà livrée`, et un nouveau BL est refusé s'il dépasse ce reste (règle R6). On peut donc établir autant de BL que nécessaire pour une même commande.

Après chaque BL ou annulation de BL, le statut de la commande est recalculé : `VALIDEE` si rien n'est livré, `PARTIELLEMENT_LIVREE` s'il reste à livrer, `LIVREE` si tout est livré (règle R7). Toute l'opération (BL, lignes, stock, statut) se fait dans une seule transaction JDBC, avec un verrou sur la commande pour éviter deux BL simultanés.
## A compléter par le Membre C (facturation)

- D4 : une facture peut regrouper un ou plusieurs BL d'un même client ; elle reprend uniquement les quantités livrées non encore facturées ;
  chaque ligne de facture garde le lien vers sa ligne de BL (facture → BL → commande).
- D6 : un règlement supérieur au reste à payer est refusé.
- Explication de l'anti-double facturation et des règlements partiels.
