package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Utilisateur;

/**
 * Accès aux données des tables UTILISATEUR et UTILISATEUR_ROLE (JDBC + PreparedStatement uniquement).
 * Toutes les méthodes reçoivent la Connection : c'est le service qui l'ouvre, la ferme et gère la transaction.
 */
public class UtilisateurDao {

    private static final String SELECT_BASE =
            "SELECT id_utilisateur, nom, prenom, email, mot_de_passe, actif FROM dbo.UTILISATEUR";

    private Utilisateur mapper(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setIdUtilisateur(rs.getInt("id_utilisateur"));
        u.setNom(rs.getString("nom"));
        u.setPrenom(rs.getString("prenom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasse(rs.getString("mot_de_passe"));
        u.setActif(rs.getBoolean("actif"));
        return u;
    }

    /** Retourne l'utilisateur (avec ses rôles) ou null s'il n'existe pas. */
    public Utilisateur trouverParEmail(Connection cnx, String email) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement(SELECT_BASE + " WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Utilisateur u = mapper(rs);
                u.setRoles(rolesDe(cnx, u.getIdUtilisateur()));
                return u;
            }
        }
    }

    /** Retourne l'utilisateur (avec ses rôles) ou null s'il n'existe pas. */
    public Utilisateur trouverParId(Connection cnx, int id) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement(SELECT_BASE + " WHERE id_utilisateur = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                Utilisateur u = mapper(rs);
                u.setRoles(rolesDe(cnx, u.getIdUtilisateur()));
                return u;
            }
        }
    }

    /** Liste tous les utilisateurs (avec leurs rôles), triés par nom puis prénom. */
    public List<Utilisateur> lister(Connection cnx) throws SQLException {
        List<Utilisateur> liste = new ArrayList<>();
        try (PreparedStatement ps = cnx.prepareStatement(SELECT_BASE + " ORDER BY nom, prenom");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                liste.add(mapper(rs));
            }
        }
        for (Utilisateur u : liste) {
            u.setRoles(rolesDe(cnx, u.getIdUtilisateur()));
        }
        return liste;
    }

    public List<String> rolesDe(Connection cnx, int idUtilisateur) throws SQLException {
        List<String> roles = new ArrayList<>();
        String sql = "SELECT role FROM dbo.UTILISATEUR_ROLE WHERE id_utilisateur = ? ORDER BY role";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setInt(1, idUtilisateur);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    roles.add(rs.getString("role"));
                }
            }
        }
        return roles;
    }

    /** Insère l'utilisateur (mot de passe déjà haché) et retourne son identifiant généré. */
    public int inserer(Connection cnx, Utilisateur u) throws SQLException {
        String sql = "INSERT INTO dbo.UTILISATEUR (nom, prenom, email, mot_de_passe, actif) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = cnx.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setString(4, u.getMotDePasse());
            ps.setBoolean(5, u.isActif());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    return cles.getInt(1);
                }
            }
        }
        throw new SQLException("Identifiant de l'utilisateur non généré");
    }

    /** Met à jour nom, prénom, email et état actif (pas le mot de passe ni les rôles). */
    public void modifier(Connection cnx, Utilisateur u) throws SQLException {
        String sql = "UPDATE dbo.UTILISATEUR SET nom = ?, prenom = ?, email = ?, actif = ? WHERE id_utilisateur = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getPrenom());
            ps.setString(3, u.getEmail());
            ps.setBoolean(4, u.isActif());
            ps.setInt(5, u.getIdUtilisateur());
            ps.executeUpdate();
        }
    }

    public void changerEtat(Connection cnx, int idUtilisateur, boolean actif) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("UPDATE dbo.UTILISATEUR SET actif = ? WHERE id_utilisateur = ?")) {
            ps.setBoolean(1, actif);
            ps.setInt(2, idUtilisateur);
            ps.executeUpdate();
        }
    }

    /** @param motDePasseHache valeur produite par PasswordUtil.hasher() */
    public void modifierMotDePasse(Connection cnx, int idUtilisateur, String motDePasseHache) throws SQLException {
        String sql = "UPDATE dbo.UTILISATEUR SET mot_de_passe = ? WHERE id_utilisateur = ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, motDePasseHache);
            ps.setInt(2, idUtilisateur);
            ps.executeUpdate();
        }
    }

    /** Remplace l'ensemble des rôles de l'utilisateur (à appeler dans une transaction). */
    public void remplacerRoles(Connection cnx, int idUtilisateur, List<String> roles) throws SQLException {
        try (PreparedStatement ps = cnx.prepareStatement("DELETE FROM dbo.UTILISATEUR_ROLE WHERE id_utilisateur = ?")) {
            ps.setInt(1, idUtilisateur);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = cnx.prepareStatement(
                "INSERT INTO dbo.UTILISATEUR_ROLE (id_utilisateur, role) VALUES (?, ?)")) {
            for (String role : roles) {
                ps.setInt(1, idUtilisateur);
                ps.setString(2, role);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    /** Vrai si un AUTRE utilisateur (id différent de idExclu) utilise déjà cet email. */
    public boolean emailExiste(Connection cnx, String email, int idExclu) throws SQLException {
        String sql = "SELECT COUNT(*) FROM dbo.UTILISATEUR WHERE email = ? AND id_utilisateur <> ?";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setInt(2, idExclu);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    /** Nombre d'administrateurs actifs (sert à interdire de supprimer le dernier). */
    public int compterAdminsActifs(Connection cnx) throws SQLException {
        String sql = "SELECT COUNT(DISTINCT u.id_utilisateur) FROM dbo.UTILISATEUR u "
                + "JOIN dbo.UTILISATEUR_ROLE r ON r.id_utilisateur = u.id_utilisateur "
                + "WHERE r.role = 'ADMIN' AND u.actif = 1";
        try (PreparedStatement ps = cnx.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getInt(1);
        }
    }
}
