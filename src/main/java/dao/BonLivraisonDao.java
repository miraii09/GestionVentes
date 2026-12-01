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

import model.BonLivraison;
import model.LigneBL;

public class BonLivraisonDao {

    private static final String SELECT_BL =
        "SELECT b.id_bl, b.numero, b.date_bl, b.statut, b.id_commande, "
      + "cmd.numero AS num_cmd, cmd.statut AS statut_cmd, cl.raison_sociale "
      + "FROM BON_LIVRAISON b "
      + "JOIN COMMANDE cmd ON cmd.id_commande = b.id_commande "
      + "JOIN CLIENT cl ON cl.id_client = cmd.id_client ";

    private BonLivraison mapBl(ResultSet rs) throws SQLException {
        BonLivraison b = new BonLivraison();
        b.setId(rs.getInt("id_bl"));
        b.setNumero(rs.getString("numero"));
        Date d = rs.getDate("date_bl");
        if (d != null) b.setDateBl(d.toLocalDate());
        b.setStatut(rs.getString("statut"));
        b.setIdCommande(rs.getInt("id_commande"));
        b.setNumeroCommande(rs.getString("num_cmd"));
        b.setStatutCommande(rs.getString("statut_cmd"));
        b.setClientNom(rs.getString("raison_sociale"));
        return b;
    }

    public List<BonLivraison> lister(Connection c, Integer idCommande) throws SQLException {
        String sql = SELECT_BL + (idCommande != null ? "WHERE b.id_commande = ? " : "") + "ORDER BY b.id_bl DESC";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            if (idCommande != null) ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                List<BonLivraison> liste = new ArrayList<>();
                while (rs.next()) liste.add(mapBl(rs));
                return liste;
            }
        }
    }

    public BonLivraison trouver(Connection c, int idBl) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT_BL + "WHERE b.id_bl = ?")) {
            ps.setInt(1, idBl);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapBl(rs) : null;
            }
        }
    }

    public List<LigneBL> lignesDuBl(Connection c, int idBl) throws SQLException {
        String sql = "SELECT lb.id_ligne_bl, lb.id_ligne_commande, lb.quantite_livree, "
                   + "p.id_produit, p.reference, p.designation, lc.quantite "
                   + "FROM LIGNE_BL lb "
                   + "JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
                   + "JOIN PRODUIT p ON p.id_produit = lc.id_produit "
                   + "WHERE lb.id_bl = ? ORDER BY lb.id_ligne_bl";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idBl);
            try (ResultSet rs = ps.executeQuery()) {
                List<LigneBL> liste = new ArrayList<>();
                while (rs.next()) {
                    LigneBL l = new LigneBL();
                    l.setIdLigneBl(rs.getInt("id_ligne_bl"));
                    l.setIdBl(idBl);
                    l.setIdLigneCommande(rs.getInt("id_ligne_commande"));
                    l.setQuantiteLivree(rs.getInt("quantite_livree"));
                    l.setIdProduit(rs.getInt("id_produit"));
                    l.setReference(rs.getString("reference"));
                    l.setDesignation(rs.getString("designation"));
                    l.setQuantiteCommandee(rs.getInt("quantite"));
                    liste.add(l);
                }
                return liste;
            }
        }
    }

    /** Lignes de la commande avec quantité déjà livrée (BL non annulés) et stock. */
    public List<LigneBL> lignesALivrer(Connection c, int idCommande) throws SQLException {
        String sql = "SELECT lc.id_ligne, p.id_produit, p.reference, p.designation, lc.quantite, p.quantite_stock, "
                   + "ISNULL((SELECT SUM(lb.quantite_livree) FROM LIGNE_BL lb "
                   + "        JOIN BON_LIVRAISON b ON b.id_bl = lb.id_bl "
                   + "        WHERE lb.id_ligne_commande = lc.id_ligne AND b.statut <> 'ANNULE'), 0) AS deja "
                   + "FROM LIGNE_COMMANDE lc JOIN PRODUIT p ON p.id_produit = lc.id_produit "
                   + "WHERE lc.id_commande = ? ORDER BY lc.id_ligne";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                List<LigneBL> liste = new ArrayList<>();
                while (rs.next()) {
                    LigneBL l = new LigneBL();
                    l.setIdLigneCommande(rs.getInt("id_ligne"));
                    l.setIdProduit(rs.getInt("id_produit"));
                    l.setReference(rs.getString("reference"));
                    l.setDesignation(rs.getString("designation"));
                    l.setQuantiteCommandee(rs.getInt("quantite"));
                    l.setStock(rs.getInt("quantite_stock"));
                    l.setDejaLivre(rs.getInt("deja"));
                    liste.add(l);
                }
                return liste;
            }
        }
    }

    /** Infos de la commande ; verrou UPDLOCK pour sérialiser deux BL simultanés sur la même commande. */
    public BonLivraison infoCommande(Connection c, int idCommande) throws SQLException {
        String sql = "SELECT cmd.id_commande, cmd.numero, cmd.statut, cl.raison_sociale "
                   + "FROM COMMANDE cmd WITH (UPDLOCK, ROWLOCK) "
                   + "JOIN CLIENT cl ON cl.id_client = cmd.id_client WHERE cmd.id_commande = ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                BonLivraison b = new BonLivraison();
                b.setIdCommande(rs.getInt("id_commande"));
                b.setNumeroCommande(rs.getString("numero"));
                b.setStatutCommande(rs.getString("statut"));
                b.setClientNom(rs.getString("raison_sociale"));
                return b;
            }
        }
    }

    public String numeroSuivant(Connection c, String prefixe) throws SQLException {
        String sql = "SELECT ISNULL(MAX(CAST(RIGHT(numero, 4) AS INT)), 0) + 1 FROM BON_LIVRAISON WHERE numero LIKE ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, prefixe + "%");
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return prefixe + String.format("%04d", rs.getInt(1));
            }
        }
    }

    public int insererBl(Connection c, String numero, LocalDate date, int idCommande) throws SQLException {
        String sql = "INSERT INTO BON_LIVRAISON (numero, date_bl, statut, id_commande) VALUES (?, ?, 'ETABLI', ?)";
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, numero);
            ps.setDate(2, Date.valueOf(date));
            ps.setInt(3, idCommande);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public void insererLigne(Connection c, int idBl, int idLigneCommande, int quantite) throws SQLException {
        String sql = "INSERT INTO LIGNE_BL (id_bl, id_ligne_commande, quantite_livree) VALUES (?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idBl);
            ps.setInt(2, idLigneCommande);
            ps.setInt(3, quantite);
            ps.executeUpdate();
        }
    }

    /** Retourne 0 si le stock est insuffisant (la condition est dans le WHERE). */
    public int diminuerStock(Connection c, int idProduit, int quantite) throws SQLException {
        String sql = "UPDATE PRODUIT SET quantite_stock = quantite_stock - ? WHERE id_produit = ? AND quantite_stock >= ?";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, quantite);
            ps.setInt(2, idProduit);
            ps.setInt(3, quantite);
            return ps.executeUpdate();
        }
    }

    public void augmenterStock(Connection c, int idProduit, int quantite) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE PRODUIT SET quantite_stock = quantite_stock + ? WHERE id_produit = ?")) {
            ps.setInt(1, quantite);
            ps.setInt(2, idProduit);
            ps.executeUpdate();
        }
    }

    /** LIVREE si tout est livré, PARTIELLEMENT_LIVREE si une partie, sinon VALIDEE. */
    public void recalculerStatutCommande(Connection c, int idCommande) throws SQLException {
        String sql = "SELECT (SELECT SUM(quantite) FROM LIGNE_COMMANDE WHERE id_commande = ?) AS cmd, "
                   + "(SELECT ISNULL(SUM(lb.quantite_livree), 0) FROM LIGNE_BL lb "
                   + "  JOIN BON_LIVRAISON b ON b.id_bl = lb.id_bl "
                   + "  JOIN LIGNE_COMMANDE lc ON lc.id_ligne = lb.id_ligne_commande "
                   + "  WHERE lc.id_commande = ? AND b.statut <> 'ANNULE') AS liv";
        int commande, livre;
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idCommande);
            ps.setInt(2, idCommande);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                commande = rs.getInt("cmd");
                livre = rs.getInt("liv");
            }
        }
        String statut = (livre <= 0) ? "VALIDEE" : (livre >= commande ? "LIVREE" : "PARTIELLEMENT_LIVREE");
        try (PreparedStatement ps = c.prepareStatement("UPDATE COMMANDE SET statut = ? WHERE id_commande = ?")) {
            ps.setString(1, statut);
            ps.setInt(2, idCommande);
            ps.executeUpdate();
        }
    }

    public boolean estFacture(Connection c, int idBl) throws SQLException {
        String sql = "SELECT COUNT(*) FROM LIGNE_FACTURE lf "
                   + "JOIN LIGNE_BL lb ON lb.id_ligne_bl = lf.id_ligne_bl "
                   + "JOIN FACTURE f ON f.id_facture = lf.id_facture "
                   + "WHERE lb.id_bl = ? AND f.statut <> 'ANNULEE'";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, idBl);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public void marquerAnnule(Connection c, int idBl) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE BON_LIVRAISON SET statut = 'ANNULE' WHERE id_bl = ?")) {
            ps.setInt(1, idBl);
            ps.executeUpdate();
        }
    }
}