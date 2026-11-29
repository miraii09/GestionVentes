/* =====================================================================================
   GestionVentes : schéma SQL Server (SQL Server Express + SSMS)
   Exécution : ouvrir ce fichier dans SSMS (connecté en administrateur), puis F5.
   ATTENTION : ce script SUPPRIME puis recrée toutes les tables (les données sont perdues).
   Conventions : montants DECIMAL(15,3) ; taux de TVA en pourcentage (19.00 = 19 %) ;
                 textes en NVARCHAR (accents) ; statuts contrôlés par CHECK.
   ===================================================================================== */

IF DB_ID(N'GestionVentes') IS NULL
    CREATE DATABASE GestionVentes;
GO

USE GestionVentes;
GO

/* ---------- 1. Suppression (ordre inverse des clés étrangères) ---------- */
DROP TABLE IF EXISTS dbo.REGLEMENT;
DROP TABLE IF EXISTS dbo.LIGNE_FACTURE;
DROP TABLE IF EXISTS dbo.FACTURE;
DROP TABLE IF EXISTS dbo.LIGNE_BL;
DROP TABLE IF EXISTS dbo.BON_LIVRAISON;
DROP TABLE IF EXISTS dbo.LIGNE_COMMANDE;
DROP TABLE IF EXISTS dbo.COMMANDE;
DROP TABLE IF EXISTS dbo.PRODUIT;
DROP TABLE IF EXISTS dbo.CLIENT;
DROP TABLE IF EXISTS dbo.UTILISATEUR_ROLE;
DROP TABLE IF EXISTS dbo.UTILISATEUR;
GO

/* ---------- 2. Création des tables ---------- */
CREATE TABLE dbo.UTILISATEUR (
    id_utilisateur  INT IDENTITY(1,1) NOT NULL,
    nom             NVARCHAR(100)     NOT NULL,
    prenom          NVARCHAR(100)     NOT NULL,
    email           NVARCHAR(150)     NOT NULL,
    mot_de_passe    NVARCHAR(200)     NOT NULL,   -- hash SHA-256 + sel (voir util.PasswordUtil)
    actif           BIT               NOT NULL CONSTRAINT DF_UTILISATEUR_actif DEFAULT 1,
    CONSTRAINT PK_UTILISATEUR PRIMARY KEY (id_utilisateur),
    CONSTRAINT UQ_UTILISATEUR_email UNIQUE (email)
);

CREATE TABLE dbo.UTILISATEUR_ROLE (
    id_utilisateur  INT          NOT NULL,
    role            NVARCHAR(30) NOT NULL,
    CONSTRAINT PK_UTILISATEUR_ROLE PRIMARY KEY (id_utilisateur, role),
    CONSTRAINT FK_UTILISATEUR_ROLE_utilisateur FOREIGN KEY (id_utilisateur) REFERENCES dbo.UTILISATEUR (id_utilisateur),
    CONSTRAINT CK_UTILISATEUR_ROLE_role CHECK (role IN (N'ADMIN', N'COMMERCIAL', N'MAGASINIER', N'COMPTABLE'))
);

CREATE TABLE dbo.CLIENT (
    id_client           INT IDENTITY(1,1) NOT NULL,
    raison_sociale      NVARCHAR(150)     NOT NULL,
    adresse             NVARCHAR(255)     NULL,
    telephone           NVARCHAR(30)      NULL,
    email               NVARCHAR(150)     NULL,
    identifiant_fiscal  NVARCHAR(50)      NULL,
    actif               BIT               NOT NULL CONSTRAINT DF_CLIENT_actif DEFAULT 1,
    CONSTRAINT PK_CLIENT PRIMARY KEY (id_client)
);

CREATE TABLE dbo.PRODUIT (
    id_produit      INT IDENTITY(1,1) NOT NULL,
    reference       NVARCHAR(50)      NOT NULL,
    designation     NVARCHAR(200)     NOT NULL,
    prix_ht         DECIMAL(15,3)     NOT NULL,
    taux_tva        DECIMAL(5,2)      NOT NULL,
    quantite_stock  INT               NOT NULL CONSTRAINT DF_PRODUIT_stock DEFAULT 0,
    actif           BIT               NOT NULL CONSTRAINT DF_PRODUIT_actif DEFAULT 1,
    CONSTRAINT PK_PRODUIT PRIMARY KEY (id_produit),
    CONSTRAINT UQ_PRODUIT_reference UNIQUE (reference),
    CONSTRAINT CK_PRODUIT_prix CHECK (prix_ht >= 0),
    CONSTRAINT CK_PRODUIT_tva CHECK (taux_tva >= 0 AND taux_tva <= 100),
    CONSTRAINT CK_PRODUIT_stock CHECK (quantite_stock >= 0)
);

CREATE TABLE dbo.COMMANDE (
    id_commande     INT IDENTITY(1,1) NOT NULL,
    numero          NVARCHAR(30)      NOT NULL,
    date_commande   DATE              NOT NULL CONSTRAINT DF_COMMANDE_date DEFAULT (CONVERT(date, GETDATE())),
    statut          NVARCHAR(30)      NOT NULL CONSTRAINT DF_COMMANDE_statut DEFAULT N'BROUILLON',
    id_client       INT               NOT NULL,
    id_utilisateur  INT               NOT NULL,
    CONSTRAINT PK_COMMANDE PRIMARY KEY (id_commande),
    CONSTRAINT UQ_COMMANDE_numero UNIQUE (numero),
    CONSTRAINT FK_COMMANDE_client FOREIGN KEY (id_client) REFERENCES dbo.CLIENT (id_client),
    CONSTRAINT FK_COMMANDE_utilisateur FOREIGN KEY (id_utilisateur) REFERENCES dbo.UTILISATEUR (id_utilisateur),
    CONSTRAINT CK_COMMANDE_statut CHECK (statut IN (N'BROUILLON', N'VALIDEE', N'PARTIELLEMENT_LIVREE', N'LIVREE', N'ANNULEE'))
);

CREATE TABLE dbo.LIGNE_COMMANDE (
    id_ligne          INT IDENTITY(1,1) NOT NULL,
    id_commande       INT               NOT NULL,
    id_produit        INT               NOT NULL,
    quantite          INT               NOT NULL,
    prix_unitaire_ht  DECIMAL(15,3)     NOT NULL,   -- COPIE du prix du produit (règle R3)
    taux_tva          DECIMAL(5,2)      NOT NULL,   -- COPIE de la TVA du produit
    CONSTRAINT PK_LIGNE_COMMANDE PRIMARY KEY (id_ligne),
    CONSTRAINT FK_LIGNE_COMMANDE_commande FOREIGN KEY (id_commande) REFERENCES dbo.COMMANDE (id_commande),
    CONSTRAINT FK_LIGNE_COMMANDE_produit FOREIGN KEY (id_produit) REFERENCES dbo.PRODUIT (id_produit),
    CONSTRAINT CK_LIGNE_COMMANDE_quantite CHECK (quantite > 0),
    CONSTRAINT CK_LIGNE_COMMANDE_prix CHECK (prix_unitaire_ht >= 0),
    CONSTRAINT CK_LIGNE_COMMANDE_tva CHECK (taux_tva >= 0 AND taux_tva <= 100)
);

CREATE TABLE dbo.BON_LIVRAISON (
    id_bl        INT IDENTITY(1,1) NOT NULL,
    numero       NVARCHAR(30)      NOT NULL,
    date_bl      DATE              NOT NULL CONSTRAINT DF_BL_date DEFAULT (CONVERT(date, GETDATE())),
    statut       NVARCHAR(20)      NOT NULL CONSTRAINT DF_BL_statut DEFAULT N'ETABLI',
    id_commande  INT               NOT NULL,
    CONSTRAINT PK_BON_LIVRAISON PRIMARY KEY (id_bl),
    CONSTRAINT UQ_BON_LIVRAISON_numero UNIQUE (numero),
    CONSTRAINT FK_BON_LIVRAISON_commande FOREIGN KEY (id_commande) REFERENCES dbo.COMMANDE (id_commande),
    CONSTRAINT CK_BON_LIVRAISON_statut CHECK (statut IN (N'ETABLI', N'ANNULE'))
);

CREATE TABLE dbo.LIGNE_BL (
    id_ligne_bl        INT IDENTITY(1,1) NOT NULL,
    id_bl              INT               NOT NULL,
    id_ligne_commande  INT               NOT NULL,
    quantite_livree    INT               NOT NULL,
    CONSTRAINT PK_LIGNE_BL PRIMARY KEY (id_ligne_bl),
    CONSTRAINT FK_LIGNE_BL_bl FOREIGN KEY (id_bl) REFERENCES dbo.BON_LIVRAISON (id_bl),
    CONSTRAINT FK_LIGNE_BL_ligne_commande FOREIGN KEY (id_ligne_commande) REFERENCES dbo.LIGNE_COMMANDE (id_ligne),
    CONSTRAINT CK_LIGNE_BL_quantite CHECK (quantite_livree > 0)
);

CREATE TABLE dbo.FACTURE (
    id_facture    INT IDENTITY(1,1) NOT NULL,
    numero        NVARCHAR(30)      NOT NULL,
    date_facture  DATE              NOT NULL CONSTRAINT DF_FACTURE_date DEFAULT (CONVERT(date, GETDATE())),
    montant_ht    DECIMAL(15,3)     NOT NULL,
    montant_tva   DECIMAL(15,3)     NOT NULL,
    montant_ttc   DECIMAL(15,3)     NOT NULL,
    statut        NVARCHAR(30)      NOT NULL CONSTRAINT DF_FACTURE_statut DEFAULT N'NON_REGLEE',
    id_client     INT               NOT NULL,
    CONSTRAINT PK_FACTURE PRIMARY KEY (id_facture),
    CONSTRAINT UQ_FACTURE_numero UNIQUE (numero),
    CONSTRAINT FK_FACTURE_client FOREIGN KEY (id_client) REFERENCES dbo.CLIENT (id_client),
    CONSTRAINT CK_FACTURE_montants CHECK (montant_ht >= 0 AND montant_tva >= 0 AND montant_ttc >= 0),
    CONSTRAINT CK_FACTURE_statut CHECK (statut IN (N'NON_REGLEE', N'PARTIELLEMENT_REGLEE', N'REGLEE', N'ANNULEE'))
);

CREATE TABLE dbo.LIGNE_FACTURE (
    id_ligne_facture  INT IDENTITY(1,1) NOT NULL,
    id_facture        INT               NOT NULL,
    id_ligne_bl       INT               NOT NULL,
    quantite_facturee INT               NOT NULL,
    prix_unitaire_ht  DECIMAL(15,3)     NOT NULL,
    taux_tva          DECIMAL(5,2)      NOT NULL,
    CONSTRAINT PK_LIGNE_FACTURE PRIMARY KEY (id_ligne_facture),
    CONSTRAINT FK_LIGNE_FACTURE_facture FOREIGN KEY (id_facture) REFERENCES dbo.FACTURE (id_facture),
    CONSTRAINT FK_LIGNE_FACTURE_ligne_bl FOREIGN KEY (id_ligne_bl) REFERENCES dbo.LIGNE_BL (id_ligne_bl),
    CONSTRAINT CK_LIGNE_FACTURE_quantite CHECK (quantite_facturee > 0),
    CONSTRAINT CK_LIGNE_FACTURE_prix CHECK (prix_unitaire_ht >= 0),
    CONSTRAINT CK_LIGNE_FACTURE_tva CHECK (taux_tva >= 0 AND taux_tva <= 100)
);

CREATE TABLE dbo.REGLEMENT (
    id_reglement    INT IDENTITY(1,1) NOT NULL,
    date_reglement  DATE              NOT NULL CONSTRAINT DF_REGLEMENT_date DEFAULT (CONVERT(date, GETDATE())),
    montant         DECIMAL(15,3)     NOT NULL,
    mode_reglement  NVARCHAR(20)      NOT NULL,
    reference       NVARCHAR(100)     NULL,
    id_facture      INT               NOT NULL,
    CONSTRAINT PK_REGLEMENT PRIMARY KEY (id_reglement),
    CONSTRAINT FK_REGLEMENT_facture FOREIGN KEY (id_facture) REFERENCES dbo.FACTURE (id_facture),
    CONSTRAINT CK_REGLEMENT_montant CHECK (montant > 0),
    CONSTRAINT CK_REGLEMENT_mode CHECK (mode_reglement IN (N'ESPECES', N'VIREMENT', N'CHEQUE', N'AUTRE'))
);
GO

/* Index sur les clés étrangères les plus utilisées dans les recherches et les calculs de "restes" */
CREATE INDEX IX_COMMANDE_client        ON dbo.COMMANDE (id_client);
CREATE INDEX IX_LIGNE_COMMANDE_cmd     ON dbo.LIGNE_COMMANDE (id_commande);
CREATE INDEX IX_BON_LIVRAISON_cmd      ON dbo.BON_LIVRAISON (id_commande);
CREATE INDEX IX_LIGNE_BL_bl            ON dbo.LIGNE_BL (id_bl);
CREATE INDEX IX_LIGNE_BL_ligne_cmd     ON dbo.LIGNE_BL (id_ligne_commande);
CREATE INDEX IX_FACTURE_client         ON dbo.FACTURE (id_client);
CREATE INDEX IX_LIGNE_FACTURE_facture  ON dbo.LIGNE_FACTURE (id_facture);
CREATE INDEX IX_LIGNE_FACTURE_ligne_bl ON dbo.LIGNE_FACTURE (id_ligne_bl);
CREATE INDEX IX_REGLEMENT_facture      ON dbo.REGLEMENT (id_facture);
GO

/* ---------- 3. Login applicatif (utilisé par db.properties) ----------
   Mot de passe de DÉVELOPPEMENT LOCAL : le changer ici ET dans src/main/resources/db.properties.
   Droits minimaux : lecture + écriture des données (pas de DDL). */
IF NOT EXISTS (SELECT 1 FROM sys.server_principals WHERE name = N'gv_user')
    CREATE LOGIN gv_user WITH PASSWORD = N'Gv@2026_ChangeMe', CHECK_POLICY = OFF;
GO

USE GestionVentes;
GO

IF NOT EXISTS (SELECT 1 FROM sys.database_principals WHERE name = N'gv_user')
    CREATE USER gv_user FOR LOGIN gv_user;
GO
ALTER ROLE db_datareader ADD MEMBER gv_user;
ALTER ROLE db_datawriter ADD MEMBER gv_user;
GO
