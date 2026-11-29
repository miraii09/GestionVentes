# GestionVentes : application de gestion des ventes (Projet JEE)

Commande → Bon de livraison → Facture → Règlement. Java / Servlets / JSP / JavaBeans / JDBC / SQL Server / Tomcat 11.
Référence de l'équipe : le guide d'équipe (l'énoncé du projet prime sur le cours).

## 1. Prérequis (poste de chaque membre)

| Outil | Version | Remarque |
|---|---|---|
| JDK | 26 (javac 26.0.2.1) | Le projet compile avec `--release 17` : le bytecode tourne sur tout JRE 17 ou plus |
| Apache Tomcat | 11.x | Servlet 6.1 / Jakarta EE 11 : tous les imports sont en `jakarta.*` (jamais `javax.*`) |
| SQL Server Express + SSMS | version installée en cours | SSMS sert à exécuter les scripts SQL et à vérifier les données |
| Maven | 3.9.x récent | Construit le WAR et télécharge le pilote JDBC |
| Git | récent | |

## 2. Mise en route (à faire une fois)

1. **SQL Server** : dans *SQL Server Configuration Manager*, activer le protocole **TCP/IP** (port 1433), activer l'authentification
   **mixte** (SQL Server + Windows) dans les propriétés du serveur (SSMS), puis **redémarrer** le service SQL Server.
2. **Base** : dans SSMS, exécuter `database/01_schema.sql` puis `database/02_donnees_test.sql` (F5).
   Le script crée aussi le login `gv_user` utilisé par l'application.
3. **Configuration** : vérifier `src/main/resources/db.properties` (copié depuis `db.properties.example`, ignoré par Git).
   Instance nommée `SQLEXPRESS` sans port fixe : renseigner `db.instance=SQLEXPRESS` (service *SQL Server Browser* démarré).
4. **Construire** : `mvn clean package` → produit `target/GestionVentes.war`.
5. **Déployer** : copier le WAR dans `<TOMCAT>/webapps/`, démarrer Tomcat 11, ou utiliser le serveur configuré dans votre IDE.
6. **Test de démarrage** : ouvrir `http://localhost:8080/GestionVentes/ping` → doit afficher **OK**.
   Tant que ce test échoue chez l'un des 3 membres, personne ne code de fonctionnalité.
7. **Connexion** : `http://localhost:8080/GestionVentes/` avec un compte de test (mot de passe : `Test1234!`)

| Compte | Rôle(s) |
|---|---|
| admin@gv.tn | Administrateur |
| commercial@gv.tn | Commercial |
| magasinier@gv.tn | Gestionnaire / magasinier |
| comptable@gv.tn | Comptable |
| polyvalent@gv.tn | les 4 rôles (pratique pour un scénario complet) |

## 3. Qui fait quoi

| Membre | Périmètre | Fichiers (hors `model/` et `util/`, fournis) |
|---|---|---|
| **A** (implémenté) | Socle, sécurité, référentiels | `AuthFilter`, `Login/Logout/Ping/Client/Produit/UtilisateurServlet`, `AuthService`, `ClientService`, `ProduitService`, `UtilisateurDao`, `ClientDao`, `ProduitDao`, JSP `commun/`, `clients/`, `produits/`, `admin/`, `login.jsp`, `index.jsp`, `css/` |
| **B** (à faire) | Commandes et livraisons | `CommandeDao`, `BonLivraisonDao`, `CommandeService`, `LivraisonService`, `CommandeServlet`, `BonLivraisonServlet`, JSP `commandes/` (liste, form, detail), `bl/` |
| **C** (à faire) | Facturation, règlements, pilotage | `FactureDao`, `ReglementDao`, `StatsDao`, `FactureService`, `ReglementService`, `DashboardService`, `FactureServlet`, `ReglementServlet`, `DashboardServlet`, JSP `factures/`, `reglements/`, `dashboard.jsp`, `commandes/suivi.jsp`, `docs/choix_conception.md` |

Chaque fichier de B et de C commence par un commentaire **« A RÉALISER PAR »** qui décrit la tâche attendue.
Les beans (`model/`), le schéma SQL et les classes `util/` sont complets : ils font partie de la phase 0 commune.
Ils peuvent être enrichis, mais toute modification du schéma passe par `01_schema.sql` et doit être annoncée aux autres.

## 4. Conventions communes

- **Couches** : JSP (affichage) → Servlet (contrôle) → Service (règles métier + transactions) → DAO (JDBC) → SQL Server.
  Aucun SQL ni calcul métier dans les JSP. `PreparedStatement` partout. Ressources JDBC fermées (try-with-resources).
- **URL** : une servlet par ressource, paramètre `action` (`/clients?action=detail&id=3`). `doGet` = consulter / afficher un
  formulaire ; `doPost` = TOUTE modification. Après un POST réussi : `response.sendRedirect(...)` (PRG).
- **Attributs de requête** : `"liste"`, `"client"` / `"commande"` / ..., `"erreur"` (message d'erreur), `"message"` (succès).
  L'en-tête commun les affiche tout seul. `"titre"` = titre de la page (à fixer avant d'inclure l'en-tête).
- **Message après redirection** : `request.getSession().setAttribute("flash", "…")` (succès) ou `"flashErreur"` (erreur).
- **Session** : l'utilisateur connecté est sous la clé `"utilisateur"` (bean `Utilisateur`, avec `hasRole(...)`).
  Ne jamais utiliser ce nom pour un autre attribut (le formulaire des comptes utilise `"compte"`).
- **DAO** : reçoivent la `Connection` en paramètre. Le **service** ouvre la connexion et gère la transaction
  (`setAutoCommit(false)`, `commit`, `rollback`) pour livraison, facturation, règlement.
- **Erreurs métier** : `throw new MetierException("message lisible")` ; la servlet l'attrape et réaffiche le formulaire.
- **Montants** : `BigDecimal` en Java, `DECIMAL(15,3)` en SQL. TVA exprimée en pourcentage (19.00 = 19 %).
  Lignes : `LigneCommande/LigneFacture.getMontantHt()/getMontantTva()/getMontantTtc()` ; `Commande.recalculerMontants()`.
- **Affichage JSP** : toute valeur TEXTE passe par `HtmlUtil.esc(...)` (jsp:getProperty et `<%= %>` n'échappent pas le HTML ;
  réserver `jsp:getProperty` aux nombres / identifiants). Montants : `HtmlUtil.montant(...)`.
- **Droits** : matrice lecture / écriture dans `filter/AuthFilter.java` (à ajuster avec le Membre A). `GET` = lecture, `POST` = écriture,
  et `GET ?action=nouveau|modifier` (formulaires) = écriture. Dans les JSP :
  `AuthFilter.peutEcrire(utilConnecte, "commandes")` pour afficher ou masquer un bouton.
- **JSP : variables fournies par l'en-tête** : `ctx` (chemin de contexte) et `utilConnecte`. Ne pas les redéclarer.
- **Git** : `main` toujours stable ; une branche par fonctionnalité (`feature/b-bl`) ; relecture avant fusion.
  Ne jamais pousser `db.properties` (déjà dans `.gitignore`).

## 5. Structure

```
GestionVentes/
├── database/        01_schema.sql, 02_donnees_test.sql, 03_verifications.sql
├── docs/            choix_conception.md, plan_de_tests.md, RAPPORT_IA.md
├── pom.xml  .gitignore  README.md
└── src/main/
    ├── java/        model/ dao/ service/ servlet/ filter/ util/
    ├── resources/   db.properties (local, non versionné), db.properties.example
    └── webapp/      WEB-INF/{web.xml, jsp/…}, css/style.css, login.jsp, index.jsp
```

## 6. À supprimer ou vérifier avant le rendu

- `servlet/PingServlet.java` (page publique de test de connexion).
- Fichier `db.properties` : ne contient aucun mot de passe réel dans le dépôt.
- `docs/RAPPORT_IA.md` complété par chaque membre.
