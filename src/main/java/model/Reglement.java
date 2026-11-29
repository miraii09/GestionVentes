package model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Règlement (paiement) associé à une facture.
 * JavaBean : constructeur vide, attributs privés, accesseurs get/set, Serializable.
 */
public class Reglement implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ESPECES = "ESPECES";
    public static final String VIREMENT = "VIREMENT";
    public static final String CHEQUE = "CHEQUE";
    public static final String AUTRE = "AUTRE";

    private int idReglement;
    private LocalDate dateReglement;
    private BigDecimal montant = BigDecimal.ZERO;
    private String modeReglement;
    private String reference;
    private int idFacture;

    public Reglement() {
    }

    public int getIdReglement() {
        return idReglement;
    }

    public void setIdReglement(int idReglement) {
        this.idReglement = idReglement;
    }

    public LocalDate getDateReglement() {
        return dateReglement;
    }

    public void setDateReglement(LocalDate dateReglement) {
        this.dateReglement = dateReglement;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public void setMontant(BigDecimal montant) {
        this.montant = montant;
    }

    public String getModeReglement() {
        return modeReglement;
    }

    public void setModeReglement(String modeReglement) {
        this.modeReglement = modeReglement;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public int getIdFacture() {
        return idFacture;
    }

    public void setIdFacture(int idFacture) {
        this.idFacture = idFacture;
    }

}
