package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilisateur de l'application (compte + rôles). Stocké en session sous la clé "utilisateur".
 * JavaBean : constructeur vide, attributs privés, accesseurs get/set, Serializable.
 */
public class Utilisateur implements Serializable {

    private static final long serialVersionUID = 1L;

    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_COMMERCIAL = "COMMERCIAL";
    public static final String ROLE_MAGASINIER = "MAGASINIER";
    public static final String ROLE_COMPTABLE = "COMPTABLE";
    /** Liste des rôles autorisés (même valeurs que la contrainte CHECK de UTILISATEUR_ROLE). */
    public static final List<String> ROLES_VALIDES =
            List.of(ROLE_ADMIN, ROLE_COMMERCIAL, ROLE_MAGASINIER, ROLE_COMPTABLE);

    private int idUtilisateur;
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private boolean actif;
    private List<String> roles = new ArrayList<>();

    public Utilisateur() {
    }

    public int getIdUtilisateur() {
        return idUtilisateur;
    }

    public void setIdUtilisateur(int idUtilisateur) {
        this.idUtilisateur = idUtilisateur;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    /** Propriété en lecture seule : "Prénom NOM". */
    public String getNomComplet() {
        String p = prenom == null ? "" : prenom;
        String n = nom == null ? "" : nom;
        return (p + " " + n).trim();
    }

    /** Vrai si l'utilisateur possède ce rôle. */
    public boolean hasRole(String role) {
        return roles != null && roles.contains(role);
    }

    /** Vrai si l'utilisateur possède au moins un des rôles donnés. */
    public boolean hasAnyRole(String... rolesRecherches) {
        for (String r : rolesRecherches) {
            if (hasRole(r)) {
                return true;
            }
        }
        return false;
    }

}
