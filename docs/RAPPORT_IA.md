# Déclaration d'utilisation des outils d'IA

Exigence de l'énoncé (section 10). Chaque membre complète sa partie. Si aucun outil d'IA n'a été utilisé, l'écrire explicitement.
Rappel : chaque étudiant reste responsable de son code et doit pouvoir l'expliquer.

## Membre A

| Rubrique | Contenu |
|---|---|
| Outil | Claude (Anthropic) |
| Tâches | Cadrage du projet (guide d'équipe) ; génération du squelette du dépôt, du schéma SQL, des beans, des classes `util/` ; première version du code du Membre A (filtre, servlets, services, DAO, JSP, CSS, scripts SQL de test) ; fichiers de tâches des Membres B et C |
| Exemples de prompts | « Génère un fichier .zip respectant l'arborescence du guide ; le Membre A implémente intégralement sa partie, B et C ont des fichiers avec un commentaire décrivant leur tâche. » · « Dresse la liste des technologies, vérifie la compatibilité avec Tomcat 11 (jakarta.*) et javac 26. » |
| Éléments conservés / modifiés | _à compléter par le Membre A après relecture_ |
| Vérifications effectuées | _à compléter_ (compilation sur votre poste, exécution des scripts SQL dans SSMS, déploiement sur Tomcat 11, scénarios 1 et 8) |

## Membre B

| Rubrique | Contenu |
|---|---|
| Outil | Claude (Anthropic) |
| Tâches | Module bons de livraison : beans `BonLivraison` et `LigneBL`, `BonLivraisonDao`, `LivraisonService` (transaction JDBC, règles R5, R6, R7, R11, D8), `BonLivraisonServlet`, JSP `bl/liste`, `nouveau`, `detail` ; aide au débogage (page blanche due à une JSP compilée en cache dans le dossier `work` de Tomcat) ; aide à Git |
| Exemples de prompts | « on passe au bon de livraison » · « comment retourner le curseur dans PowerShell » · « comment faire une branche et envoyer mon travail sur GitHub » |
| Éléments conservés / modifiés | Code conservé après adaptation au `header.jsp` / `footer.jsp` communs et à `AuthFilter` ; lignes de test temporaires de la servlet retirées |
| Vérifications effectuées | Compilation Maven, déploiement Tomcat 11, scénarios 3, 4 et 8 testés à la main, requêtes de `03_verifications.sql` |

## Membre C

_à compléter_
