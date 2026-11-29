package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Commande client (statuts : BROUILLON, VALIDEE, PARTIELLEMENT_LIVREE, LIVREE, ANNULEE). Fournie par le socle ; le Membre B peut l'enrichir.
 * JavaBean : constructeur vide, attributs privés, accesseurs get/set, Serializable.
 */
public class Commande implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String BROUILLON = "BROUILLON";
    public static final String VALIDEE = "VALIDEE";
    public static final String PARTIELLEMENT_LIVREE = "PARTIELLEMENT_LIVREE";
    public static final String LIVREE = "LIVREE";
    public static final String ANNULEE = "ANNULEE";

    private int idCommande;
    private String numero;
    private LocalDate dateCommande;
    private String statut;
    private int idClient;
    private int idUtilisateur;
    private String clientRaisonSociale;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;
    private List<LigneCommande> lignes = new ArrayList<>();

    public Commande() {
    }

    public int getIdCommande() {
        return idCommande;
    }

    public void setIdCommande(int idCommande) {
        this.idCommande = idCommande;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDate getDateCommande() {
        return dateCommande;
    }

    public void setDateCommande(LocalDate dateCommande) {
        this.dateCommande = dateCommande;
    }

    public String getStatut() {
        return statut;
    }

    public void setStatut(String statut) {
        this.statut = statut;
    }

    public int getIdClient() {
        return idClient;
    }

    public void setIdClient(int idClient) {
        this.idClient = idClient;
    }

    public int getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(int idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getClientRaisonSociale() {
        return clientRaisonSociale;
    }

    public void setClientRaisonSociale(String clientRaisonSociale) {
        this.clientRaisonSociale = clientRaisonSociale;
    }

    public BigDecimal getMontantHt() {
        return montantHt;
    }

    public void setMontantHt(BigDecimal montantHt) {
        this.montantHt = montantHt;
    }

    public BigDecimal getMontantTva() {
        return montantTva;
    }

    public void setMontantTva(BigDecimal montantTva) {
        this.montantTva = montantTva;
    }

    public BigDecimal getMontantTtc() {
        return montantTtc;
    }

    public void setMontantTtc(BigDecimal montantTtc) {
        this.montantTtc = montantTtc;
    }

    public List<LigneCommande> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneCommande> lignes) {
        this.lignes = lignes;
    }

    /** Recalcule montantHt, montantTva et montantTtc à partir des lignes (règle R4). */
    public void recalculerMontants() {
        BigDecimal ht = BigDecimal.ZERO;
        BigDecimal tva = BigDecimal.ZERO;
        if (lignes != null) {
            for (LigneCommande l : lignes) {
                ht = ht.add(l.getMontantHt());
                tva = tva.add(l.getMontantTva());
            }
        }
        this.montantHt = ht;
        this.montantTva = tva;
        this.montantTtc = ht.add(tva);
    }

}
