package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import model.Commande;
import model.LigneCommande;

/**
 * Accès SQL aux tables COMMANDE et LIGNE_COMMANDE (Membre 2).
 * Règles du projet : PreparedStatement uniquement ; chaque méthode reçoit la Connection
 * (c'est le service qui ouvre la connexion et gère la transaction).
 * Le prix et la TVA d'une ligne sont copiés du produit PAR LE SERVICE (règle R3) ;
 * ce DAO enregistre simplement les valeurs que contient le bean.
 */
public class CommandeDao {

    private static final String SELECT_COMMANDE =
            "SELECT c.id_commande, c.numero, c.date_commande, c.statut, c.id_client, c.id_utilisateur, cl.raison_sociale "
            + "FROM dbo.COMMANDE c JOIN dbo.CLIENT cl ON cl.id_client = c.id_client";

    // ------------------------------------------------------------------ transformation ResultSet -> bean

    private Commande mapperCommande(ResultSet rs) throws SQLException {
        Commande c = new Commande();
        c.setIdCommande(rs.getInt("id_commande"));
        c.setNumero(rs.getString("numero"));
        c.setDateCommande(rs.getDate("date_commande").toLocalDate());
        c.setStatut(rs.getString("statut"));
        c.setIdClient(rs.getInt("id_client"));
        c.setIdUtilisateur(rs.getInt("id_utilisateur"));
        c.setClientRaisonSociale(rs.getString("raison_sociale"));
        return c;
    }

    private LigneCommande mapperLigne(ResultSet rs) throws SQLException {
        LigneCommande l = new LigneCommande();
        l.setIdLigne(rs.getInt("id_ligne"));
        l.setIdCommande(rs.getInt("id_commande"));
        l.setIdProduit(rs.getInt("id_produit"));
        l.setQuantite(rs.getInt("quantite"));
        l.setPrixUnitaireHt(rs.getBigDecimal("prix_unitaire_ht"));
        l.setTauxTva(rs.getBigDecimal("taux_tva"));
        l.setProduitReference(rs.getString("reference"));
        l.setProduitDesignation(rs.getString("designation"));
        l.setQuantiteLivree(rs.getInt("quantite_livree"));
        return l;
    }

    // ------------------------------------------------------------------ écriture

    /** Insère l'en-tête d'une commande (sans ses lignes). Retourne l'id généré et le place aussi dans le bean. */
    public int inserer(Connection cnx, Commande c) throws SQLException {
        String sql = "INSERT INTO dbo.COMMANDE (numero, date_commande, statut, id_client, id_utilisateur) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getNumero());
            ps.setDate(2, Date.valueOf(c.getDateCommande()));
            ps.setString(3, c.getStatut());
            ps.setInt(4, c.getIdClient());
            ps.setInt(5, c.getIdUtilisateur());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    int id = cles.getInt(1);
                    c.setIdCommande(id);
                    return id;
                }
            }
        }
        throw new SQLException("Aucun identifiant généré pour la commande");
    }

    /** Insère une ligne de commande (prix et TVA déjà copiés dans le bean). Retourne l'id généré. */
    public int insererLigne(Connection cnx, LigneCommande l) throws SQLException {
        String sql = "INSERT INTO dbo.LIGNE_COMMANDE (id_commande, id_produit, quantite, prix_unitaire_ht, taux_tva) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, l.getIdCommande());
            ps.setInt(2, l.getIdProduit());
            ps.setInt(3, l.getQuantite());
            ps.setBigDecimal(4, l.getPrixUnitaireHt());
            ps.setBigDecimal(5, l.getTauxTva());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    int id = cles.getInt(1);
                    l.setIdLigne(id);
                    return id;
                }
            }
        }
        throw new SQLException("Aucun identifiant généré pour la ligne de commande");
    }

    /** Modifie le client et la date d'une commande (le service n'appelle ceci que pour un BROUILLON). */
    public void modifierEntete(Connection cnx, Commande c) throws SQLException {
        String sql = "UPDATE dbo.COMMANDE SET id_client = ?, date_commande = ? WHERE id_commande = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, c.getIdClient());
            ps.setDate(2, Date.valueOf(c.getDateCommande()));
            ps.setInt(3, c.getIdCommande());
            ps.executeUpdate();
        }
    }

    /** Supprime toutes les lignes d'une commande (le service n'appelle ceci que pour un BROUILLON). */
    public void supprimerLignes(Connection cnx, int idCommande) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM dbo.LIGNE_COMMANDE WHERE id_commande = ?")) {
            ps.setInt(1, idCommande);
            ps.executeUpdate();
        }
    }

    /** Change le statut d'une commande. Retourne le nombre de lignes modifiées (1 si OK, 0 si l'id n'existe pas). */
    public int modifierStatut(Connection cnx, int idCommande, String statut) throws SQLException {
        String sql = "UPDATE dbo.COMMANDE SET statut = ? WHERE id_commande = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, statut);
            ps.setInt(2, idCommande);
            return ps.executeUpdate();
        }
    }

    // ------------------------------------------------------------------ lecture

    /** Lignes d'une commande, avec la quantité déjà livrée (somme des BL non annulés). */
    private List<LigneCommande> chargerLignes(Connection cnx, int idCommande) throws SQLException {
        String sql = "SELECT lc.id_ligne, lc.id_commande, lc.id_produit, lc.quantite, lc.prix_unitaire_ht, lc.taux_tva, "
                + "p.reference, p.designation, "
                + "COALESCE((SELECT SUM(lb.quantite_livree) FROM dbo.LIGNE_BL lb "
                + "JOIN dbo.BON_LIVRAISON b ON b.id_bl = lb.id_bl "
                + "WHERE lb.id_ligne_commande = lc.id_ligne AND b.statut = N'ETABLI'), 0) AS quantite_livree "
                + "FROM dbo.LIGNE_COMMANDE lc JOIN dbo.PRODUIT p ON p.id_produit = lc.id_produit "
                + "WHERE lc.id_commande = ? ORDER BY lc.id_ligne";
        List<LigneCommande> lignes = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lignes.add(mapperLigne(rs));
                }
            }
        }
        return lignes;
    }

    /** Retourne la commande avec ses lignes et ses montants calculés, ou null si elle n'existe pas. */
    public Commande trouverParId(Connection cnx, int id) throws SQLException {
        Commande c = null;
        try (PreparedStatement ps = cnx.prepareStatement(SELECT_COMMANDE + " WHERE c.id_commande = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    c = mapperCommande(rs);
                }
            }
        }
        if (c != null) {
            c.setLignes(chargerLignes(cnx, id));
            c.recalculerMontants();
        }
        return c;
    }

    /**
     * Recherche par client, période et statut. Chaque critère est facultatif :
     * idClient <= 0, dates null et statut null/vide = pas de filtre.
     */
    public List<Commande> rechercher(Connection cnx, int idClient, LocalDate dateDebut, LocalDate dateFin, String statut)
            throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_COMMANDE).append(" WHERE 1 = 1");
        boolean filtreStatut = statut != null && !statut.isBlank();
        if (idClient > 0) {
            sql.append(" AND c.id_client = ?");
        }
        if (dateDebut != null) {
            sql.append(" AND c.date_commande >= ?");
        }
        if (dateFin != null) {
            sql.append(" AND c.date_commande <= ?");
        }
        if (filtreStatut) {
            sql.append(" AND c.statut = ?");
        }
        sql.append(" ORDER BY c.date_commande DESC, c.id_commande DESC");

        List<Commande> liste = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(sql.toString())) {
            int i = 1;
            if (idClient > 0) {
                ps.setInt(i++, idClient);
            }
            if (dateDebut != null) {
                ps.setDate(i++, Date.valueOf(dateDebut));
            }
            if (dateFin != null) {
                ps.setDate(i++, Date.valueOf(dateFin));
            }
            if (filtreStatut) {
                ps.setString(i++, statut);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapperCommande(rs));
                }
            }
        }
        // Le ResultSet est fermé : on peut charger les lignes (pour calculer HT / TVA / TTC) de chaque commande.
        for (Commande c : liste) {
            c.setLignes(chargerLignes(cnx, c.getIdCommande()));
            c.recalculerMontants();
        }
        return liste;
    }

    /**
     * Quantité restant à livrer pour une ligne de commande (règle R6) :
     * quantité commandée - somme des quantités livrées sur les BL non annulés.
     * Retourne 0 si la ligne n'existe pas ou si tout est déjà livré.
     */
    public int quantiteRestanteALivrer(Connection cnx, int idLigneCommande) throws SQLException {
        String sql = "SELECT lc.quantite - COALESCE((SELECT SUM(lb.quantite_livree) FROM dbo.LIGNE_BL lb "
                + "JOIN dbo.BON_LIVRAISON b ON b.id_bl = lb.id_bl "
                + "WHERE lb.id_ligne_commande = lc.id_ligne AND b.statut = N'ETABLI'), 0) "
                + "FROM dbo.LIGNE_COMMANDE lc WHERE lc.id_ligne = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idLigneCommande);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Math.max(0, rs.getInt(1)) : 0;
            }
        }
    }
}
