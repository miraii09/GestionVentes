package service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import dao.ProduitDao;
import model.Produit;
import util.DBConnection;
import util.MetierException;

/** Règles métier de la gestion des produits et du stock (Membre A). */
public class ProduitService {

    private static final BigDecimal CENT = BigDecimal.valueOf(100);
    private static final BigDecimal PRIX_MAX = new BigDecimal("999999999999.999");

    private final ProduitDao dao = new ProduitDao();

    public List<Produit> lister(String motCle, boolean inclureInactifs) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            return dao.rechercher(cnx, motCle, inclureInactifs);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    public Produit trouver(int id) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            Produit p = dao.trouverParId(cnx, id);
            if (p == null) {
                throw new MetierException("Produit introuvable.");
            }
            return p;
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /** @return l'identifiant du produit créé */
    public int creer(Produit p) throws MetierException {
        valider(p);
        try (Connection cnx = DBConnection.getConnection()) {
            if (dao.referenceExiste(cnx, p.getReference(), 0)) {
                throw new MetierException("Cette référence existe déjà.");
            }
            int id = dao.inserer(cnx, p);
            p.setIdProduit(id);
            p.setActif(true);
            return id;
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    /**
     * Modifie un produit. Les commandes existantes ne sont pas affectées par un changement de prix :
     * le prix est copié dans chaque ligne de commande à sa création (règle R3).
     */
    public void modifier(Produit p) throws MetierException {
        valider(p);
        try (Connection cnx = DBConnection.getConnection()) {
            if (dao.trouverParId(cnx, p.getIdProduit()) == null) {
                throw new MetierException("Produit introuvable.");
            }
            if (dao.referenceExiste(cnx, p.getReference(), p.getIdProduit())) {
                throw new MetierException("Cette référence existe déjà.");
            }
            dao.modifier(cnx, p);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    public void desactiver(int id) throws MetierException {
        changerEtat(id, false);
    }

    public void reactiver(int id) throws MetierException {
        changerEtat(id, true);
    }

    private void changerEtat(int id, boolean actif) throws MetierException {
        try (Connection cnx = DBConnection.getConnection()) {
            if (dao.trouverParId(cnx, id) == null) {
                throw new MetierException("Produit introuvable.");
            }
            dao.changerEtat(cnx, id, actif);
        } catch (SQLException e) {
            throw erreurTechnique(e);
        }
    }

    private void valider(Produit p) throws MetierException {
        p.setReference(p.getReference() == null ? "" : p.getReference().trim());
        p.setDesignation(p.getDesignation() == null ? "" : p.getDesignation().trim());
        if (p.getReference().isEmpty() || p.getReference().length() > 50) {
            throw new MetierException("La référence est obligatoire (50 caractères maximum).");
        }
        if (p.getDesignation().isEmpty() || p.getDesignation().length() > 200) {
            throw new MetierException("La désignation est obligatoire (200 caractères maximum).");
        }
        if (p.getPrixHt() == null || p.getPrixHt().signum() < 0 || p.getPrixHt().compareTo(PRIX_MAX) > 0) {
            throw new MetierException("Le prix unitaire HT doit être un nombre positif ou nul.");
        }
        if (p.getTauxTva() == null || p.getTauxTva().signum() < 0 || p.getTauxTva().compareTo(CENT) > 0) {
            throw new MetierException("Le taux de TVA doit être compris entre 0 et 100 (%).");
        }
        if (p.getQuantiteStock() < 0) {
            throw new MetierException("La quantité en stock ne peut pas être négative.");
        }
        p.setPrixHt(p.getPrixHt().setScale(3, RoundingMode.HALF_UP));
        p.setTauxTva(p.getTauxTva().setScale(2, RoundingMode.HALF_UP));
    }

    private static MetierException erreurTechnique(SQLException e) {
        return new MetierException("Erreur technique lors de l'accès à la base de données.", e);
    }
}
