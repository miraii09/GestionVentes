package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Facture (statuts : NON_REGLEE, PARTIELLEMENT_REGLEE, REGLEE, ANNULEE). montantRegle est renseigné par le DAO (somme des règlements).
 * JavaBean : constructeur vide, attributs privés, accesseurs get/set, Serializable.
 */
public class Facture implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String NON_REGLEE = "NON_REGLEE";
    public static final String PARTIELLEMENT_REGLEE = "PARTIELLEMENT_REGLEE";
    public static final String REGLEE = "REGLEE";
    public static final String ANNULEE = "ANNULEE";

    private int idFacture;
    private String numero;
    private LocalDate dateFacture;
    private BigDecimal montantHt = BigDecimal.ZERO;
    private BigDecimal montantTva = BigDecimal.ZERO;
    private BigDecimal montantTtc = BigDecimal.ZERO;
    private BigDecimal montantRegle = BigDecimal.ZERO;
    private String statut;
    private int idClient;
    private String clientRaisonSociale;
    private List<LigneFacture> lignes = new ArrayList<>();

    public Facture() {
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public LocalDate getDateFacture() {
        return dateFacture;
    }

    public void setDateFacture(LocalDate dateFacture) {
        this.dateFacture = dateFacture;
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

    public BigDecimal getMontantRegle() {
        return montantRegle;
    }

    public void setMontantRegle(BigDecimal montantRegle) {
        this.montantRegle = montantRegle;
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

    public String getClientRaisonSociale() {
        return clientRaisonSociale;
    }

    public void setClientRaisonSociale(String clientRaisonSociale) {
        this.clientRaisonSociale = clientRaisonSociale;
    }

    public List<LigneFacture> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneFacture> lignes) {
        this.lignes = lignes;
    }

    /** Reste à payer = montant TTC - total des règlements. */
    public BigDecimal getResteAPayer() {
        BigDecimal ttc = montantTtc == null ? BigDecimal.ZERO : montantTtc;
        BigDecimal regle = montantRegle == null ? BigDecimal.ZERO : montantRegle;
        return ttc.subtract(regle);
    }

}
