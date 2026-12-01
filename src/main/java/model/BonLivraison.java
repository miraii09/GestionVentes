package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BonLivraison implements Serializable {
    private int id;
    private String numero;
    private LocalDate dateBl;
    private String statut;
    private int idCommande;
    private String numeroCommande;
    private String statutCommande;
    private String clientNom;
    private List<LigneBL> lignes = new ArrayList<>();

    public BonLivraison() {}

    public int getId() { return id; }
    public void setId(int v) { this.id = v; }
    public String getNumero() { return numero; }
    public void setNumero(String v) { this.numero = v; }
    public LocalDate getDateBl() { return dateBl; }
    public void setDateBl(LocalDate v) { this.dateBl = v; }
    public String getStatut() { return statut; }
    public void setStatut(String v) { this.statut = v; }
    public int getIdCommande() { return idCommande; }
    public void setIdCommande(int v) { this.idCommande = v; }
    public String getNumeroCommande() { return numeroCommande; }
    public void setNumeroCommande(String v) { this.numeroCommande = v; }
    public String getStatutCommande() { return statutCommande; }
    public void setStatutCommande(String v) { this.statutCommande = v; }
    public String getClientNom() { return clientNom; }
    public void setClientNom(String v) { this.clientNom = v; }
    public List<LigneBL> getLignes() { return lignes; }
    public void setLignes(List<LigneBL> v) { this.lignes = v; }
}