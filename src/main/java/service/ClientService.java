package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

import dao.ClientDao;
import model.Client;
import model.Commande;
import model.Facture;
import util.DBConnection;
import util.MetierException;

/** Règles métier de la gestion des clients (Membre A). */
public class ClientService {

    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern TELEPHONE = Pattern.compile("^[0-9+().\\-\\s]{6,30}$");

    private final ClientDao dao = new ClientDao();

    public List<Client> lister(String motCle, boolean inclureInactifs) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            return dao.rechercher(cnx, motCle, inclureInactifs);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    public Client trouver(int id) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            Client c = dao.trouverParId(cnx, id);
            if (c == null) {
                throw new MetierException("Client introuvable.");
            }
            return c;
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /** @return l'identifiant du client créé */
    public int creer(Client c) throws MetierException {
        valider(c);
        try (Connection cnx = DBConnection.getConnection()) {
            int id = dao.inserer(cnx, c);
            c.setIdClient(id);
            c.setActif(true);
            return id;
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    public void modifier(Client c) throws MetierException {
        valider(c);
        try (Connection cnx = DBConnection.getConnection()) {
            if (dao.trouverParId(cnx, c.getIdClient()) == null) {
                throw new MetierException("Client introuvable.");
            }
            dao.modifier(cnx, c);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /** Désactive un client : il disparaît des listes courantes mais son historique est conservé. */
    public void desactiver(int id) throws MetierException {
        changerEtat(id, false);
    }

    public void reactiver(int id) throws MetierException {
        changerEtat(id, true);
    }

    /**
     * Suppression définitive : uniquement si le client n'a aucune commande ni facture
     * (on ne doit jamais compromettre l'historique commercial). Sinon il faut le désactiver.
     */
    public void supprimer(int id) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            if (dao.trouverParId(cnx, id) == null) {
                throw new MetierException("Client introuvable.");
            }
            if (dao.compterCommandes(cnx, id) > 0 || dao.compterFactures(cnx, id) > 0) {
                throw new MetierException("Suppression impossible : ce client a un historique de commandes ou de factures. "
                        + "Désactivez-le à la place.");
            }
            dao.supprimer(cnx, id);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    public List<Commande> historiqueCommandes(int idClient) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            return dao.historiqueCommandes(cnx, idClient);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    public List<Facture> historiqueFactures(int idClient) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            return dao.historiqueFactures(cnx, idClient);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    private void changerEtat(int id, boolean actif) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            if (dao.trouverParId(cnx, id) == null) {
                throw new MetierException("Client introuvable.");
            }
            dao.changerEtat(cnx, id, actif);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /** Nettoie (trim, vide -> null pour les champs facultatifs) puis valide les champs du client. */
    private void valider(Client c) throws MetierException {
        c.setRaisonSociale(nettoyer(c.getRaisonSociale()));
        c.setAdresse(nettoyer(c.getAdresse()));
        c.setTelephone(nettoyer(c.getTelephone()));
        c.setEmail(nettoyer(c.getEmail()));
        c.setIdentifiantFiscal(nettoyer(c.getIdentifiantFiscal()));

        if (c.getRaisonSociale() == null) {
            throw new MetierException("La raison sociale (ou le nom) est obligatoire.");
        }
        if (c.getRaisonSociale().length() > 150) {
            throw new MetierException("La raison sociale ne doit pas dépasser 150 caractères.");
        }
        if (c.getAdresse() != null && c.getAdresse().length() > 255) {
            throw new MetierException("L'adresse ne doit pas dépasser 255 caractères.");
        }
        if (c.getTelephone() != null && !TELEPHONE.matcher(c.getTelephone()).matches()) {
            throw new MetierException("Le numéro de téléphone est invalide (chiffres, espaces, + - . ( ) ; 6 à 30 caractères).");
        }
        if (c.getEmail() != null && (c.getEmail().length() > 150 || !EMAIL.matcher(c.getEmail()).matches())) {
            throw new MetierException("L'adresse email du client est invalide.");
        }
        if (c.getIdentifiantFiscal() != null && c.getIdentifiantFiscal().length() > 50) {
            throw new MetierException("L'identifiant fiscal ne doit pas dépasser 50 caractères.");
        }
    }

    private static String nettoyer(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        return t.isEmpty() ? null : t;
    }

    private static MetierException erreurTechnique(SQLException e) {
        return new MetierException("Erreur technique lors de l'accès à la base de données.", e);
    }
}
