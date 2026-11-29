package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Client;
import model.Commande;
import model.Facture;
import util.DBConnection;

/**
 * Accès aux données de la table CLIENT + lecture seule de l'historique (COMMANDE / FACTURE) d'un client.
 */
public class ClientDao {

    private static final String SELECT_BASE =
            "SELECT id_client, raison_sociale, adresse, telephone, email, identifiant_fiscal, actif FROM dbo.CLIENT";

    private Client mapper(ResultSet rs) throws SQLException {
        Client c = new Client();
        c.setIdClient(rs.getInt("id_client"));
        c.setRaisonSociale(rs.getString("raison_sociale"));
        c.setAdresse(rs.getString("adresse"));
        c.setTelephone(rs.getString("telephone"));
        c.setEmail(rs.getString("email"));
        c.setIdentifiantFiscal(rs.getString("identifiant_fiscal"));
        c.setActif(rs.getBoolean("actif"));
        return c;
    }

    /** Recherche par mot-clé (raison sociale, téléphone, email, identifiant fiscal). motCle peut être null/vide. */
    public List<Client> rechercher(Connection cnx, String motCle, boolean inclureInactifs) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_BASE).append(" WHERE 1 = 1");
        boolean filtre = motCle != null && !motCle.isBlank();
        if (!inclureInactifs) {
            sql.append(" AND actif = 1");
        }
        if (filtre) {
            sql.append(" AND (raison_sociale LIKE ? ESCAPE '\\' OR telephone LIKE ? ESCAPE '\\'")
               .append(" OR email LIKE ? ESCAPE '\\' OR identifiant_fiscal LIKE ? ESCAPE '\\')");
        }
        sql.append(" ORDER BY raison_sociale");
        List<Client> liste = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(sql.toString())) {
            if (filtre) {
                String motif = DBConnection.motifContient(motCle);
                for (int i = 1; i <= 4; i++) {
                    ps.setString(i, motif);
                }
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    liste.add(mapper(rs));
                }
            }
        }
        return liste;
    }

    /** Retourne le client ou null s'il n'existe pas. */
    public Client trouverParId(Connection cnx, int id) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement(SELECT_BASE + " WHERE id_client = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapper(rs) : null;
            }
        }
    }

    /** Insère le client (actif par défaut) et retourne son identifiant généré. */
    public int inserer(Connection cnx, Client c) throws SQLException {
        String sql = "INSERT INTO dbo.CLIENT (raison_sociale, adresse, telephone, email, identifiant_fiscal, actif) "
                + "VALUES (?, ?, ?, ?, ?, 1)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getRaisonSociale());
            ps.setString(2, c.getAdresse());
            ps.setString(3, c.getTelephone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getIdentifiantFiscal());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    return cles.getInt(1);
                }
            }
        }
        throw new SQLException("Identifiant du client non généré");
    }

    public void modifier(Connection cnx, Client c) throws SQLException {
        String sql = "UPDATE dbo.CLIENT SET raison_sociale = ?, adresse = ?, telephone = ?, email = ?, "
                + "identifiant_fiscal = ? WHERE id_client = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, c.getRaisonSociale());
            ps.setString(2, c.getAdresse());
            ps.setString(3, c.getTelephone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getIdentifiantFiscal());
            ps.setInt(6, c.getIdClient());
            ps.executeUpdate();
        }
    }

    public void changerEtat(Connection cnx, int idClient, boolean actif) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("UPDATE dbo.CLIENT SET actif = ? WHERE id_client = ?")) {
            ps.setBoolean(1, actif);
            ps.setInt(2, idClient);
            ps.executeUpdate();
        }
    }

    public void supprimer(Connection cnx, int idClient) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM dbo.CLIENT WHERE id_client = ?")) {
            ps.setInt(1, idClient);
            ps.executeUpdate();
        }
    }

    public int compterCommandes(Connection cnx, int idClient) throws SQLException {
        return compter(cnx, "SELECT COUNT(*) FROM dbo.COMMANDE WHERE id_client = ?", idClient);
    }

    public int compterFactures(Connection cnx, int idClient) throws SQLException {
        return compter(cnx, "SELECT COUNT(*) FROM dbo.FACTURE WHERE id_client = ?", idClient);
    }

    private int compter(Connection cnx, String sql, int idClient) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    /**
     * Historique des commandes d'un client (lecture seule, du plus récent au plus ancien).
     * Les montants sont calculés à partir des lignes (TVA arrondie ligne par ligne, comme dans les beans).
     */
    public List<Commande> historiqueCommandes(Connection cnx, int idClient) throws SQLException {
        String sql = "SELECT c.id_commande, c.numero, c.date_commande, c.statut, "
                + "COALESCE(SUM(ROUND(l.quantite * l.prix_unitaire_ht, 3)), 0) AS montant_ht, "
                + "COALESCE(SUM(ROUND(ROUND(l.quantite * l.prix_unitaire_ht, 3) * l.taux_tva / 100, 3)), 0) AS montant_tva "
                + "FROM dbo.COMMANDE c LEFT JOIN dbo.LIGNE_COMMANDE l ON l.id_commande = c.id_commande "
                + "WHERE c.id_client = ? "
                + "GROUP BY c.id_commande, c.numero, c.date_commande, c.statut "
                + "ORDER BY c.date_commande DESC, c.id_commande DESC";
        List<Commande> liste = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Commande c = new Commande();
                    c.setIdCommande(rs.getInt("id_commande"));
                    c.setNumero(rs.getString("numero"));
                    c.setDateCommande(rs.getObject("date_commande", java.time.LocalDate.class));
                    c.setStatut(rs.getString("statut"));
                    c.setIdClient(idClient);
                    c.setMontantHt(rs.getBigDecimal("montant_ht"));
                    c.setMontantTva(rs.getBigDecimal("montant_tva"));
                    c.setMontantTtc(c.getMontantHt().add(c.getMontantTva()));
                    liste.add(c);
                }
            }
        }
        return liste;
    }

    /** Historique des factures d'un client (lecture seule), avec le total déjà réglé. */
    public List<Facture> historiqueFactures(Connection cnx, int idClient) throws SQLException {
        String sql = "SELECT f.id_facture, f.numero, f.date_facture, f.montant_ht, f.montant_tva, f.montant_ttc, f.statut, "
                + "COALESCE((SELECT SUM(r.montant) FROM dbo.REGLEMENT r WHERE r.id_facture = f.id_facture), 0) AS regle "
                + "FROM dbo.FACTURE f WHERE f.id_client = ? "
                + "ORDER BY f.date_facture DESC, f.id_facture DESC";
        List<Facture> liste = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idClient);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Facture f = new Facture();
                    f.setIdFacture(rs.getInt("id_facture"));
                    f.setNumero(rs.getString("numero"));
                    f.setDateFacture(rs.getObject("date_facture", java.time.LocalDate.class));
                    f.setMontantHt(rs.getBigDecimal("montant_ht"));
                    f.setMontantTva(rs.getBigDecimal("montant_tva"));
                    f.setMontantTtc(rs.getBigDecimal("montant_ttc"));
                    f.setStatut(rs.getString("statut"));
                    f.setMontantRegle(rs.getBigDecimal("regle"));
                    f.setIdClient(idClient);
                    liste.add(f);
                }
            }
        }
        return liste;
    }
}
