package util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

/**
 * Génération des numéros de documents : CMD-2026-0001, BL-2026-0001, FAC-2026-0001.
 *
 * À appeler DANS la transaction qui insère le document (même Connection) : l'indice de verrouillage
 * UPDLOCK/HOLDLOCK empêche deux transactions d'obtenir le même numéro. La contrainte UNIQUE(numero)
 * en base reste le filet de sécurité.
 */
public final class Numerotation {

    public static final String COMMANDE = "CMD";
    public static final String BON_LIVRAISON = "BL";
    public static final String FACTURE = "FAC";

    private Numerotation() {
    }

    /** @param prefixe l'une des constantes COMMANDE, BON_LIVRAISON, FACTURE */
    public static String prochainNumero(Connection cnx, String prefixe) throws SQLException {
        String table;
        switch (prefixe) {
            case COMMANDE:
                table = "dbo.COMMANDE";
                break;
            case BON_LIVRAISON:
                table = "dbo.BON_LIVRAISON";
                break;
            case FACTURE:
                table = "dbo.FACTURE";
                break;
            default:
                throw new IllegalArgumentException("Préfixe de numérotation inconnu : " + prefixe);
        }
        String debut = prefixe + "-" + LocalDate.now().getYear() + "-";
        // Le nom de table vient de la liste fermée ci-dessus (jamais d'une saisie) ; la valeur est un paramètre.
        String sql = "SELECT TOP 1 numero FROM " + table + " WITH (UPDLOCK, HOLDLOCK) "
                + "WHERE numero LIKE ? ORDER BY LEN(numero) DESC, numero DESC";
        try (PreparedStatement ps = cnx.prepareStatement(sql)) {
            ps.setString(1, debut + "%");
            try (ResultSet rs = ps.executeQuery()) {
                int suivant = 1;
                if (rs.next()) {
                    suivant = Integer.parseInt(rs.getString(1).substring(debut.length())) + 1;
                }
                return String.format("%s%04d", debut, suivant);
            }
        }
    }
}
