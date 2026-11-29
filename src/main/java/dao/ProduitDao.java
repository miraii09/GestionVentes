package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Produit;
import util.DBConnection;

/**
 * Accès aux données de la table PRODUIT.
 *
 * Méthodes mises à disposition du Membre B (livraisons) : trouverParId, decrementerStock, incrementerStock.
 */
public class ProduitDao {

    private static final String SELECT_BASE =
            "SELECT id_produit, reference, designation, prix_ht, taux_tva, quantite_stock, actif FROM dbo.PRODUIT";

    private Produit mapper(ResultSet rs) throws SQLException {
        Produit p = new Produit();
        p.setIdProduit(rs.getInt("id_produit"));
        p.setReference(rs.getString("reference"));
        p.setDesignation(rs.getString("designation"));
        p.setPrixHt(rs.getBigDecimal("prix_ht"));
        p.setTauxTva(rs.getBigDecimal("taux_tva"));
        p.setQuantiteStock(rs.getInt("quantite_stock"));
        p.setActif(rs.getBoolean("actif"));
        return p;
    }

    /** Recherche par référence ou désignation. motCle peut être null/vide (tous les produits). */
    public List<Produit> rechercher(Connection cnx, String motCle, boolean inclureInactifs) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1 = 1");
        boolean filtre = motCle != null && !motCle.isBlank();
        if (!inclureInactifs) {
            sql.append(" AND actif = 1");
        }
        if (filtre) {
            sql.append(" AND (reference LIKE ? ESCAPE '\\' OR designation LIKE ? ESCAPE '\\')");
        }
        sql.append(" ORDER BY reference");
        List<Produit> liste = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(sql.toString())) {
            if (filtre) {
                String motif = DBConnection.motifContient(motCle);
                ps.setString(1, motif);
                ps.setString(2, motif);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapper(rs));
                }
            }
        }
        return liste;
    }

    /** Retourne le produit ou null s'il n'existe pas. */
    public Produit trouverParId(Connection cnx, int id) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement(SELECT_BASE + " WHERE id_produit = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    /** Vrai si un AUTRE produit (id différent de idExclu) a déjà cette référence. */
    public boolean referenceExiste(Connection cnx, String reference, int idExclu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.PRODUIT WHERE reference = ? AND id_produit <> ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, reference);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** Insère le produit (actif par défaut) et retourne son identifiant généré. */
    public int inserer(Connection cnx, Produit p) throws SQLException {
        String sql = "INSERT INTO dbo.PRODUIT (reference, designation, prix_ht, taux_tva, quantite_stock, actif) "
                + "VALUES (?, ?, ?, ?, ?, 1)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getReference());
            ps.setString(2, p.getDesignation());
            ps.setBigDecimal(3, p.getPrixHt());
            ps.setBigDecimal(4, p.getTauxTva());
            ps.setInt(5, p.getQuantiteStock());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    return cles.getInt(1);
                }
            }
        }
        throw new SQLException("Identifiant du produit non généré");
    }

    public void modifier(Connection cnx, Produit p) throws SQLException {
        String sql = "UPDATE dbo.PRODUIT SET reference = ?, designation = ?, prix_ht = ?, taux_tva = ?, "
                + "quantite_stock = ? WHERE id_produit = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, p.getReference());
            ps.setString(2, p.getDesignation());
            ps.setBigDecimal(3, p.getPrixHt());
            ps.setBigDecimal(4, p.getTauxTva());
            ps.setInt(5, p.getQuantiteStock());
            ps.setInt(6, p.getIdProduit());
            ps.executeUpdate();
        }
    }

    public void changerEtat(Connection cnx, int idProduit, boolean actif) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("UPDATE dbo.PRODUIT SET actif = ? WHERE id_produit = ?")) {
            ps.setBoolean(1, actif);
            ps.setInt(2, idProduit);
            ps.executeUpdate();
        }
    }

    /**
     * Diminue le stock (livraison, règle R7). L'UPDATE est conditionnel : il ne modifie rien si le stock est
     * insuffisant (décision D8).
     *
     * @return true si le stock a été diminué, false si le stock est insuffisant (ou produit inconnu)
     */
    public boolean decrementerStock(Connection cnx, int idProduit, int quantite) throws SQLException {
        String sql = "UPDATE dbo.PRODUIT SET quantite_stock = quantite_stock - ? "
                + "WHERE id_produit = ? AND quantite_stock >= ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setInt(2, idProduit);
            ps.setInt(3, quantite);
            return ps.executeUpdate() == 1;
        }
    }

    /** Augmente le stock (ex. annulation d'un BL). */
    public void incrementerStock(Connection cnx, int idProduit, int quantite) throws SQLException {
        String sql = "UPDATE dbo.PRODUIT SET quantite_stock = quantite_stock + ? WHERE id_produit = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setInt(2, idProduit);
            ps.executeUpdate();
        }
    }
}
