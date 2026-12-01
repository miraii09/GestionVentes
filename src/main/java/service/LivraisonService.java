package service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import dao.BonLivraisonDao;
import model.BonLivraison;
import model.LigneBL;
import util.DBConnection;
import util.MetierException;

public class LivraisonService {

    private final BonLivraisonDao dao = new BonLivraisonDao();

    public List<BonLivraison> lister(Integer idCommande) throws MetierException {
        try (Connection c = DBConnection.getConnection()) {
            return dao.lister(c, idCommande);
        } catch (Exception e) {
            throw new MetierException("Lecture des BL impossible : " + e.getMessage());
        }
    }

    public BonLivraison detail(int idBl) throws MetierException {
        try (Connection c = DBConnection.getConnection()) {
            BonLivraison b = dao.trouver(c, idBl);
            if (b == null) throw new MetierException("Bon de livraison introuvable.");
            b.setLignes(dao.lignesDuBl(c, idBl));
            return b;
        } catch (MetierException e) {
            throw e;
        } catch (Exception e) {
            throw new MetierException("Lecture du BL impossible : " + e.getMessage());
        }
    }

    /** Données du formulaire "nouveau BL" : commande + lignes avec reste à livrer. */
    public BonLivraison preparerNouveau(int idCommande) throws MetierException {
        try (Connection c = DBConnection.getConnection()) {
            BonLivraison b = dao.infoCommande(c, idCommande);
            if (b == null) throw new MetierException("Commande introuvable.");
            verifierStatutCommande(b);
            b.setLignes(dao.lignesALivrer(c, idCommande));
            return b;
        } catch (MetierException e) {
            throw e;
        } catch (Exception e) {
            throw new MetierException("Préparation du BL impossible : " + e.getMessage());
        }
    }

    private void verifierStatutCommande(BonLivraison cmd) throws MetierException {
        String s = cmd.getStatutCommande();
        if (!"VALIDEE".equals(s) && !"PARTIELLEMENT_LIVREE".equals(s)) {
            throw new MetierException("Un BL ne peut être établi que depuis une commande validée ou partiellement livrée (statut actuel : " + s + ").");
        }
    }

    /** quantites : id_ligne_commande -> quantité à livrer. Retourne l'id du BL créé. */
    public int creer(int idCommande, Map<Integer, Integer> quantites) throws MetierException {
        Connection c = null;
        try {
            c = DBConnection.getConnection();
            c.setAutoCommit(false);

            BonLivraison cmd = dao.infoCommande(c, idCommande);          // verrou sur la commande
            if (cmd == null) throw new MetierException("Commande introuvable.");
            verifierStatutCommande(cmd);                                 // R5

            List<LigneBL> aLivrer = new ArrayList<>();
            for (LigneBL l : dao.lignesALivrer(c, idCommande)) {
                int q = quantites.getOrDefault(l.getIdLigneCommande(), 0);
                if (q < 0) throw new MetierException("Quantité négative interdite (" + l.getReference() + ").");
                if (q == 0) continue;
                if (q > l.getResteALivrer())                             // R6
                    throw new MetierException("Quantité trop élevée pour " + l.getReference()
                        + " : reste à livrer = " + l.getResteALivrer() + ".");
                l.setQuantiteLivree(q);
                aLivrer.add(l);
            }
            if (aLivrer.isEmpty()) throw new MetierException("Saisissez au moins une quantité à livrer.");

            LocalDate today = LocalDate.now();
            String numero = dao.numeroSuivant(c, "BL-" + today.getYear() + "-");
            int idBl = dao.insererBl(c, numero, today, idCommande);

            for (LigneBL l : aLivrer) {
                dao.insererLigne(c, idBl, l.getIdLigneCommande(), l.getQuantiteLivree());
                if (dao.diminuerStock(c, l.getIdProduit(), l.getQuantiteLivree()) == 0)   // D8 + R7
                    throw new MetierException("Stock insuffisant pour " + l.getReference()
                        + " (stock : " + l.getStock() + ").");
            }
            dao.recalculerStatutCommande(c, idCommande);                 // R7
            c.commit();
            return idBl;
        } catch (MetierException e) {
            annuler(c);
            throw e;
        } catch (Exception e) {
            annuler(c);
            throw new MetierException("Création du BL impossible : " + e.getMessage());
        } finally {
            fermer(c);
        }
    }

    /** R11 : annulation seulement si le BL n'est pas facturé ; le stock et le statut de la commande sont rétablis. */
    public void annulerBl(int idBl) throws MetierException {
        Connection c = null;
        try {
            c = DBConnection.getConnection();
            c.setAutoCommit(false);

            BonLivraison b = dao.trouver(c, idBl);
            if (b == null) throw new MetierException("Bon de livraison introuvable.");
            dao.infoCommande(c, b.getIdCommande());                      // verrou
            if (!"ETABLI".equals(b.getStatut())) throw new MetierException("Ce BL est déjà annulé.");
            if (dao.estFacture(c, idBl)) throw new MetierException("Ce BL est déjà facturé : annulation impossible.");

            for (LigneBL l : dao.lignesDuBl(c, idBl)) dao.augmenterStock(c, l.getIdProduit(), l.getQuantiteLivree());
            dao.marquerAnnule(c, idBl);
            dao.recalculerStatutCommande(c, b.getIdCommande());
            c.commit();
        } catch (MetierException e) {
            annuler(c);
            throw e;
        } catch (Exception e) {
            annuler(c);
            throw new MetierException("Annulation impossible : " + e.getMessage());
        } finally {
            fermer(c);
        }
    }

    private static void annuler(Connection c) {
        if (c != null) try { c.rollback(); } catch (SQLException ignored) {}
    }

    private static void fermer(Connection c) {
        if (c != null) try { c.close(); } catch (SQLException ignored) {}
    }
}