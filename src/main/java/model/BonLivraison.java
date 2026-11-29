package model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Bon de livraison (statuts : ETABLI, ANNULE).
 * JavaBean : constructeur vide, attributs privés, accesseurs get/set, Serializable.
 */
public class BonLivraison implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ETABLI = "ETABLI";
    public static final String ANNULE = "ANNULE";

    private int idBl;
    private String numero;
    private LocalDate dateBl;
    private String statut;
    private int idCommande;
    private String commandeNumero;
    private int idClient;
    private String clientRaisonSociale;
    private List<LigneBL> lignes = new ArrayList<>();

    public BonLivraison() {
    }

    public int getIdBl() {
        return idBl;
    }

    public void setIdBl(int idBl) {
        this.idBl = idBl;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDate getDateBl() {
        return dateBl;
    }

    public void setDateBl(LocalDate dateBl) {
        this.dateBl = dateBl;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        this.idCommande = idCommande;
    }

    public String getCommandeNumero() {
        return commandeNumero;
    }

    public void setCommandeNumero(String commandeNumero) {
        this.commandeNumero = commandeNumero;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public String getClientRaisonSociale() {
        return clientRaisonSociale;
    }

    public void setClientRaisonSociale(String clientRaisonSociale) {
        this.clientRaisonSociale = clientRaisonSociale;
    }

    public List<LigneBL> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneBL> lignes) {
        this.lignes = lignes;
    }

}
