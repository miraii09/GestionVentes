package model;

import java.io.Serializable;

public class LigneBL implements Serializable {
    private int idLigneBl;
    private int idBl;
    private int idLigneCommande;
    private int idProduit;
    private String reference;
    private String designation;
    private int quantiteCommandee;
    private int dejaLivre;
    private int stock;
    private int quantiteLivree;

    public LigneBL() {}

    public int getResteALivrer() { return quantiteCommandee - dejaLivre; }

    public int getIdLigneBl() { return idLigneBl; }
    public void setIdLigneBl(int v) { this.idLigneBl = v; }
    public int getIdBl() { return idBl; }
    public void setIdBl(int v) { this.idBl = v; }
    public int getIdLigneCommande() { return idLigneCommande; }
    public void setIdLigneCommande(int v) { this.idLigneCommande = v; }
    public int getIdProduit() { return idProduit; }
    public void setIdProduit(int v) { this.idProduit = v; }
    public String getReference() { return reference; }
    public void setReference(String v) { this.reference = v; }
    public String getDesignation() { return designation; }
    public void setDesignation(String v) { this.designation = v; }
    public int getQuantiteCommandee() { return quantiteCommandee; }
    public void setQuantiteCommandee(int v) { this.quantiteCommandee = v; }
    public int getDejaLivre() { return dejaLivre; }
    public void setDejaLivre(int v) { this.dejaLivre = v; }
    public int getStock() { return stock; }
    public void setStock(int v) { this.stock = v; }
    public int getQuantiteLivree() { return quantiteLivree; }
    public void setQuantiteLivree(int v) { this.quantiteLivree = v; }
}