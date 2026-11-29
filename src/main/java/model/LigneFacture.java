package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Ligne de facture : référence une ligne de BL (empêche la double facturation).
 * JavaBean : constructeur vide, attributs privés, accesseurs get/set, Serializable.
 */
public class LigneFacture implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idLigneFacture;
    private int idFacture;
    private int idLigneBl;
    private int quantiteFacturee;
    private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;
    private String produitDesignation;

    public LigneFacture() {
    }

    public int getIdLigneFacture() {
        return idLigneFacture;
    }

    public void setIdLigneFacture(int idLigneFacture) {
        this.idLigneFacture = idLigneFacture;
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }

    public int getIdLigneBl() {
        return idLigneBl;
    }

    public void setIdLigneBl(int idLigneBl) {
        this.idLigneBl = idLigneBl;
    }

    public int getQuantiteFacturee() {
        return quantiteFacturee;
    }

    public void setQuantiteFacturee(int quantiteFacturee) {
        this.quantiteFacturee = quantiteFacturee;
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
        return prixUnitaireHt.multiply(BigDecimal.valueOf(quantiteFacturee)).setScale(3, RoundingMode.HALF_UP);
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

}
