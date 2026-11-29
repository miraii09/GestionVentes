package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Ligne de commande : le prix et la TVA sont COPIES du produit à la création (règle R3).
 * JavaBean : constructeur vide, attributs privés, accesseurs get/set, Serializable.
 */
public class LigneCommande implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idLigne;
    private int idCommande;
    private int idProduit;
    private int quantite;
    private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;
    private int quantiteLivree;
    private String produitReference;
    private String produitDesignation;

    public LigneCommande() {
    }

    public int getIdLigne() {
        return idLigne;
    }

    public void setIdLigne(int idLigne) {
        this.idLigne = idLigne;
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        this.idCommande = idCommande;
    }

    public int getIdProduit() {
        return idProduit;
    }

    public void setIdProduit(int idProduit) {
        this.idProduit = idProduit;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public BigDecimal getPrixUnitaireHt() {
        return prixUnitaireHt;
    }

    public void setPrixUnitaireHt(BigDecimal prixUnitaireHt) {
        this.prixUnitaireHt = prixUnitaireHt;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public void setTauxTva(BigDecimal tauxTva) {
        this.tauxTva = tauxTva;
    }

    public int getQuantiteLivree() {
        return quantiteLivree;
    }

    public void setQuantiteLivree(int quantiteLivree) {
        this.quantiteLivree = quantiteLivree;
    }

    public String getProduitReference() {
        return produitReference;
    }

    public void setProduitReference(String produitReference) {
        this.produitReference = produitReference;
    }

    public String getProduitDesignation() {
        return produitDesignation;
    }

    public void setProduitDesignation(String produitDesignation) {
        this.produitDesignation = produitDesignation;
    }


    /** Montant HT de la ligne = quantité x prix unitaire HT (3 décimales). */
    public BigDecimal getMontantHt() {
        if (prixUnitaireHt == null) {
            return BigDecimal.ZERO;
        }
        return prixUnitaireHt.multiply(BigDecimal.valueOf(quantite)).setScale(3, RoundingMode.HALF_UP);
    }

    /** Montant de TVA de la ligne = montant HT x taux / 100 (taux exprimé en %, ex. 19.00). */
    public BigDecimal getMontantTva() {
        if (tauxTva == null) {
            return BigDecimal.ZERO;
        }
        return getMontantHt().multiply(tauxTva).divide(BigDecimal.valueOf(100), 3, RoundingMode.HALF_UP);
    }

    /** Montant TTC de la ligne = HT + TVA. */
    public BigDecimal getMontantTtc() {
        return getMontantHt().add(getMontantTva());
    }

    /** Reste à livrer = quantité commandée - quantité déjà livrée (BL non annulés). */
    public int getResteALivrer() {
        return quantite - quantiteLivree;
    }

}
