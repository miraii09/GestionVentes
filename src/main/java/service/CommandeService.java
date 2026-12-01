package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

import dao.ClientDao;
import dao.CommandeDao;
import dao.ProduitDao;
import model.Client;
import model.Commande;
import model.LigneCommande;
import model.Produit;
import util.DBConnection;
import util.MetierException;
import util.Numerotation;

/**
 * Règles métier des commandes (Membre 2) : R1 à R4 et R11.
 * Le service ouvre la connexion, applique les règles, gère les transactions et appelle les DAO.
 */
public class CommandeService {

    private final CommandeDao commandeDao = new CommandeDao();
    private final ProduitDao produitDao = new ProduitDao();
    private final ClientDao clientDao = new ClientDao();

    // ------------------------------------------------------------------ consultation

    /** Recherche par client, période et statut (chaque critère est facultatif). */
    public List<Commande> lister(int idClient, LocalDate dateDebut, LocalDate dateFin, String statut)
            throws MetierException {
        if (dateDebut != null && dateFin != null && dateFin.isBefore(dateDebut)) {
            throw new MetierException("La date de fin est antérieure à la date de début.");
        }
        try (Connection cnx = DBConnection.getConnection()) {
            return commandeDao.rechercher(cnx, idClient, dateDebut, dateFin, statut);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /** Détail d'une commande (avec lignes, montants et quantités livrées). */
    public Commande trouver(int id) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            Commande c = commandeDao.trouverParId(cnx, id);
            if (c == null) {
                throw new MetierException("Commande introuvable.");
            }
            return c;
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    // ------------------------------------------------------------------ création et modification

    /**
     * Crée une commande BROUILLON avec ses lignes, dans UNE transaction.
     * Le servlet fournit : client, date et, pour chaque ligne, idProduit + quantite.
     * Le service copie le prix et la TVA du produit dans la ligne (règle R3).
     * @return l'identifiant de la commande créée
     */
    public int creer(Commande c) throws MetierException {
        Connection cnx = null;
        try {
            cnx = DBConnection.getConnection();
            cnx.setAutoCommit(false);
            verifierEntete(cnx, c);
            preparerLignes(cnx, c);
            c.setNumero(Numerotation.prochainNumero(cnx, Numerotation.COMMANDE));
            c.setStatut(Commande.BROUILLON);
            int id = commandeDao.inserer(cnx, c);
            for (LigneCommande l : c.getLignes()) {
                l.setIdCommande(id);
                commandeDao.insererLigne(cnx, l);
            }
            cnx.commit();
            return id;
        } catch (MetierException e) {
            annulerTransaction(cnx);
            throw e;
        } catch (SQLException e) {
            annulerTransaction(cnx);
            throw erreurTechnique(e);
        } finally {
            fermer(cnx);
        }
    }

    /** Modifie une commande BROUILLON (client, date, lignes). Une commande validée ne se modifie plus. */
    public void modifierBrouillon(Commande c) throws MetierException {
        Connection cnx = null;
        try {
            cnx = DBConnection.getConnection();
            cnx.setAutoCommit(false);
            Commande existante = commandeDao.trouverParId(cnx, c.getIdCommande());
            if (existante == null) {
                throw new MetierException("Commande introuvable.");
            }
            if (!Commande.BROUILLON.equals(existante.getStatut())) {
                throw new MetierException("Seule une commande en brouillon peut être modifiée.");
            }
            verifierEntete(cnx, c);
            preparerLignes(cnx, c);
            commandeDao.modifierEntete(cnx, c);
            commandeDao.supprimerLignes(cnx, c.getIdCommande());
            for (LigneCommande l : c.getLignes()) {
                l.setIdCommande(c.getIdCommande());
                commandeDao.insererLigne(cnx, l);
            }
            cnx.commit();
        } catch (MetierException e) {
            annulerTransaction(cnx);
            throw e;
        } catch (SQLException e) {
            annulerTransaction(cnx);
            throw erreurTechnique(e);
        } finally {
            fermer(cnx);
        }
    }

    // ------------------------------------------------------------------ changements de statut

    /** BROUILLON -> VALIDEE. Refusée si une donnée obligatoire manque ou est incohérente (R1, R2). */
    public void valider(int idCommande) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            Commande c = commandeDao.trouverParId(cnx, idCommande);
            if (c == null) {
                throw new MetierException("Commande introuvable.");
            }
            if (!Commande.BROUILLON.equals(c.getStatut())) {
                throw new MetierException("Seule une commande en brouillon peut être validée.");
            }
            verifierEntete(cnx, c);
            if (c.getLignes().isEmpty()) {
                throw new MetierException("Une commande doit contenir au moins une ligne pour être validée.");
            }
            int numero = 0;
            for (LigneCommande l : c.getLignes()) {
                numero++;
                if (l.getQuantite() <= 0) {
                    throw new MetierException("Ligne " + numero + " : la quantité doit être strictement positive.");
                }
                if (l.getPrixUnitaireHt() == null || l.getPrixUnitaireHt().signum() < 0) {
                    throw new MetierException("Ligne " + numero + " : le prix unitaire est invalide.");
                }
            }
            commandeDao.modifierStatut(cnx, idCommande, Commande.VALIDEE);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /**
     * Annule une commande (statut ANNULEE, jamais de suppression : règle R11).
     * Refusée si un bon de livraison existe déjà.
     */
    public void annuler(int idCommande) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            Commande c = commandeDao.trouverParId(cnx, idCommande);
            if (c == null) {
                throw new MetierException("Commande introuvable.");
            }
            if (Commande.ANNULEE.equals(c.getStatut())) {
                throw new MetierException("Cette commande est déjà annulée.");
            }
            int totalLivre = 0;
            for (LigneCommande l : c.getLignes()) {
                totalLivre += l.getQuantiteLivree();
            }
            if (totalLivre > 0) {
                throw new MetierException("Annulation impossible : des bons de livraison existent pour cette commande.");
            }
            commandeDao.modifierStatut(cnx, idCommande, Commande.ANNULEE);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /**
     * Recalcule le statut après un bon de livraison (règle R7) :
     * rien livré = VALIDEE, tout livré = LIVREE, sinon PARTIELLEMENT_LIVREE.
     * Appelée par LivraisonService DANS sa transaction : on reçoit donc sa Connection.
     */
    public void recalculerStatutLivraison(Connection cnx, int idCommande) throws SQLException, MetierException {
        Commande c = commandeDao.trouverParId(cnx, idCommande);
        if (c == null) {
            throw new MetierException("Commande introuvable.");
        }
        if (Commande.ANNULEE.equals(c.getStatut()) || Commande.BROUILLON.equals(c.getStatut())) {
            return;
        }
        int totalLivre = 0;
        int totalReste = 0;
        for (LigneCommande l : c.getLignes()) {
            totalLivre += l.getQuantiteLivree();
            totalReste += l.getResteALivrer();
        }
        String nouveau;
        if (totalLivre == 0) {
            nouveau = Commande.VALIDEE;
        } else if (totalReste <= 0) {
            nouveau = Commande.LIVREE;
        } else {
            nouveau = Commande.PARTIELLEMENT_LIVREE;
        }
        if (!nouveau.equals(c.getStatut())) {
            commandeDao.modifierStatut(cnx, idCommande, nouveau);
        }
    }

    // ------------------------------------------------------------------ contrôles internes

    /** Le client doit exister et être actif ; la date par défaut est aujourd'hui. */
    private void verifierEntete(Connection cnx, Commande c) throws SQLException, MetierException {
        if (c.getIdClient() <= 0) {
            throw new MetierException("Veuillez choisir un client.");
        }
        Client client = clientDao.trouverParId(cnx, c.getIdClient());
        if (client == null || !client.isActif()) {
            throw new MetierException("Le client choisi n'existe pas ou est désactivé.");
        }
        if (c.getDateCommande() == null) {
            c.setDateCommande(LocalDate.now());
        }
    }

    /** Vérifie chaque ligne et copie le prix et la TVA du produit dans la ligne (règle R3). */
    private void preparerLignes(Connection cnx, Commande c) throws SQLException, MetierException {
        int numero = 0;
        for (LigneCommande l : c.getLignes()) {
            numero++;
            if (l.getQuantite() <= 0) {
                throw new MetierException("Ligne " + numero + " : la quantité doit être strictement positive.");
            }
            Produit p = produitDao.trouverParId(cnx, l.getIdProduit());
            if (p == null || !p.isActif()) {
                throw new MetierException("Ligne " + numero + " : le produit n'existe pas ou n'est plus actif.");
            }
            l.setPrixUnitaireHt(p.getPrixHt());
            l.setTauxTva(p.getTauxTva());
        }
        c.recalculerMontants();
    }

    private static void annulerTransaction(Connection cnx) {
        if (cnx != null) {
            try {
                cnx.rollback();
            } catch (SQLException ignore) {
                // rien de plus à faire : la connexion va être fermée
            }
        }
    }

    private static void fermer(Connection cnx) {
        if (cnx != null) {
            try {
                cnx.close();
            } catch (SQLException ignore) {
                // rien de plus à faire
            }
        }
    }

    private static MetierException erreurTechnique(SQLException e) {
        return new MetierException("Erreur technique lors de l'accès à la base de données.", e);
    }
}
