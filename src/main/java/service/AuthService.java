package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

import dao.UtilisateurDao;
import model.Utilisateur;
import util.DBConnection;
import util.MetierException;
import util.PasswordUtil;

/**
 * Authentification et gestion des comptes utilisateurs / rôles (Membre A).
 * Contient les règles métier ; les accès SQL sont dans UtilisateurDao.
 */
public class AuthService {

    public static final int MOT_DE_PASSE_MIN = 8;
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UtilisateurDao dao = new UtilisateurDao();

    // ------------------------------------------------------------------ Authentification

    /**
     * Vérifie email + mot de passe. Le message d'échec est volontairement le même quel que soit le motif
     * (email inconnu ou mot de passe faux) pour ne pas révéler quels comptes existent.
     *
     * @return l'utilisateur avec ses rôles, SANS le hash du mot de passe (prêt à être mis en session)
     */
    public Utilisateur authentifier(String email, String motDePasse) throws MetierException {
        if (vide(email) || vide(motDePasse)) {
            throw new MetierException("Email et mot de passe obligatoires.");
        }
        try (Connection cnx = DBConnection.getConnection()) {
            Utilisateur u = dao.trouverParEmail(cnx, email.trim().toLowerCase());
            if (u == null || !PasswordUtil.verifier(motDePasse, u.getMotDePasse())) {
                throw new MetierException("Email ou mot de passe incorrect.");
            }
            if (!u.isActif()) {
                throw new MetierException("Ce compte est désactivé. Contactez un administrateur.");
            }
            if (u.getRoles().isEmpty()) {
                throw new MetierException("Aucun rôle n'est attribué à ce compte. Contactez un administrateur.");
            }
            u.setMotDePasse(null);
            return u;
        } catch (SQLException e) {
            throw new MetierException("Erreur technique : connexion à la base de données impossible.", e);
        }
    }

    // ------------------------------------------------------------------ Administration des comptes

    public List<Utilisateur> listerUtilisateurs() throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            List<Utilisateur> liste = dao.lister(cnx);
            for (Utilisateur u : liste) {
                u.setMotDePasse(null);
            }
            return liste;
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    public Utilisateur trouverUtilisateur(int id) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            Utilisateur u = dao.trouverParId(cnx, id);
            if (u == null) {
                throw new MetierException("Utilisateur introuvable.");
            }
            u.setMotDePasse(null);
            return u;
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /** Crée un compte actif avec ses rôles. @return l'identifiant du nouvel utilisateur */
    public int creerUtilisateur(Utilisateur u, String motDePasseClair, List<String> roles) throws MetierException {
        normaliser(u);
        validerIdentite(u);
        validerMotDePasse(motDePasseClair);
        validerRoles(roles);
        try (Connection cnx = DBConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                if (dao.emailExiste(cnx, u.getEmail(), 0)) {
                    throw new MetierException("Cet email est déjà utilisé par un autre compte.");
                }
                u.setActif(true);
                u.setMotDePasse(PasswordUtil.hasher(motDePasseClair));
                int id = dao.inserer(cnx, u);
                dao.remplacerRoles(cnx, id, roles);
                cnx.commit();
                u.setIdUtilisateur(id);
                u.setMotDePasse(null);
                return id;
            } catch (MetierException | SQLException | RuntimeException e) {
                annuler(cnx);
                throw e;
            }
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /** Modifie nom, prénom, email et rôles (l'état actif et le mot de passe ont leurs propres opérations). */
    public void modifierUtilisateur(Utilisateur u, List<String> roles) throws MetierException {
        normaliser(u);
        validerIdentite(u);
        validerRoles(roles);
        try (Connection cnx = DBConnection.getConnection()) {
            cnx.setAutoCommit(false);
            try {
                Utilisateur existant = dao.trouverParId(cnx, u.getIdUtilisateur());
                if (existant == null) {
                    throw new MetierException("Utilisateur introuvable.");
                }
                if (dao.emailExiste(cnx, u.getEmail(), u.getIdUtilisateur())) {
                    throw new MetierException("Cet email est déjà utilisé par un autre compte.");
                }
                boolean adminActif = existant.isActif() && existant.hasRole(Utilisateur.ROLE_ADMIN);
                if (adminActif && !roles.contains(Utilisateur.ROLE_ADMIN) && dao.compterAdminsActifs(cnx) <= 1) {
                    throw new MetierException("Impossible de retirer le rôle Administrateur au dernier administrateur actif.");
                }
                u.setActif(existant.isActif());
                dao.modifier(cnx, u);
                dao.remplacerRoles(cnx, u.getIdUtilisateur(), roles);
                cnx.commit();
            } catch (MetierException | SQLException | RuntimeException e) {
                annuler(cnx);
                throw e;
            }
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /** Active ou désactive un compte (un compte n'est jamais supprimé : il garde son historique). */
    public void changerEtat(int idUtilisateur, boolean actif) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            Utilisateur existant = dao.trouverParId(cnx, idUtilisateur);
            if (existant == null) {
                throw new MetierException("Utilisateur introuvable.");
            }
            if (!actif && existant.isActif() && existant.hasRole(Utilisateur.ROLE_ADMIN)
                    && dao.compterAdminsActifs(cnx) <= 1) {
                throw new MetierException("Impossible de désactiver le dernier administrateur actif.");
            }
            dao.changerEtat(cnx, idUtilisateur, actif);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /** Réinitialise le mot de passe d'un compte (action de l'administrateur). */
    public void reinitialiserMotDePasse(int idUtilisateur, String nouveauMotDePasse) throws MetierException {
        validerMotDePasse(nouveauMotDePasse);
        try (Connection cnx = DBConnection.getConnection()) {
            if (dao.trouverParId(cnx, idUtilisateur) == null) {
                throw new MetierException("Utilisateur introuvable.");
            }
            dao.modifierMotDePasse(cnx, idUtilisateur, PasswordUtil.hasher(nouveauMotDePasse));
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    // ------------------------------------------------------------------ Validations

    private void normaliser(Utilisateur u) {
        u.setNom(u.getNom() == null ? "" : u.getNom().trim());
        u.setPrenom(u.getPrenom() == null ? "" : u.getPrenom().trim());
        u.setEmail(u.getEmail() == null ? "" : u.getEmail().trim().toLowerCase());
    }

    private void validerIdentite(Utilisateur u) throws MetierException {
        if (u.getNom().isEmpty() || u.getPrenom().isEmpty()) {
            throw new MetierException("Le nom et le prénom sont obligatoires.");
        }
        if (u.getNom().length() > 100 || u.getPrenom().length() > 100) {
            throw new MetierException("Le nom et le prénom ne doivent pas dépasser 100 caractères.");
        }
        if (u.getEmail().isEmpty() || u.getEmail().length() > 150 || !EMAIL.matcher(u.getEmail()).matches()) {
            throw new MetierException("L'adresse email est invalide.");
        }
    }

    private void validerMotDePasse(String motDePasse) throws MetierException {
        if (motDePasse == null || motDePasse.length() < MOT_DE_PASSE_MIN) {
            throw new MetierException("Le mot de passe doit contenir au moins " + MOT_DE_PASSE_MIN + " caractères.");
        }
    }

    private void validerRoles(List<String> roles) throws MetierException {
        if (roles == null || roles.isEmpty()) {
            throw new MetierException("Sélectionnez au moins un rôle.");
        }
        for (String r : roles) {
            if (!Utilisateur.ROLES_VALIDES.contains(r)) {
                throw new MetierException("Rôle inconnu : " + r);
            }
        }
    }

    private static boolean vide(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static void annuler(Connection cnx) {
        try {
            cnx.rollback();
        } catch (SQLException ignore) {
            // la connexion est fermée juste après ; rien de plus à faire
        }
    }

    private static MetierException erreurTechnique(SQLException e) {
        return new MetierException("Erreur technique lors de l'accès à la base de données.", e);
    }

    /** Utilitaire pour les servlets : construit une liste de rôles à partir d'un tableau de paramètres. */
    public static List<String> versListe(String[] valeurs) {
        List<String> liste = new ArrayList<>();
        if (valeurs != null) {
            for (String v : valeurs) {
                if (v != null && !liste.contains(v)) {
                    liste.add(v);
                }
            }
        }
        return liste;
    }
}
