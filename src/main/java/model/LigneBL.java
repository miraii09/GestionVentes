package model;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Ligne de BL : quantité effectivement livrée pour une ligne de commande.
 * JavaBean : constructeur vide, attributs privés, accesseurs get/set, Serializable.
 */
public class LigneBL implements Serializable {

    private static final long serialVersionUID = 1L;

    private int idLigneBl;
    private int idBl;
    private int idLigneCommande;
    private int quantiteLivree;
    private int quantiteFacturee;
    private String produitReference;
    private String produitDesignation;
    private BigDecimal prixUnitaireHt = BigDecimal.ZERO;
    private BigDecimal tauxTva = BigDecimal.ZERO;

    public LigneBL() {
    }

    public int getIdLigneBl() {
        return idLigneBl;
    }

    public void setIdLigneBl(int idLigneBl) {
        this.idLigneBl = idLigneBl;
    }

    public int getIdBl() {
        return idBl;
    }

    public void setIdBl(int idBl) {
        this.idBl = idBl;
    }

    public int getIdLigneCommande() {
        return idLigneCommande;
    }

    public void setIdLigneCommande(int idLigneCommande) {
        this.idLigneCommande = idLigneCommande;
    }

    public int getQuantiteLivree() {
        return quantiteLivree;
    }

    public void setQuantiteLivree(int quantiteLivree) {
        this.quantiteLivree = quantiteLivree;
    }

    public int getQuantiteFacturee() {
        return quantiteFacturee;
    }

    public void setQuantiteFacturee(int quantiteFacturee) {
        this.quantiteFacturee = quantiteFacturee;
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

    /** Reste à facturer pour cette ligne de BL = livré - déjà facturé (factures non annulées). */
    public int getResteAFacturer() {
        return quantiteLivree - quantiteFacturee;
    }

}
