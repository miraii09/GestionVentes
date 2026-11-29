package util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Utilitaires d'affichage pour les JSP (aucune logique métier).
 *
 * IMPORTANT : ni les scriptlets d'expression (&lt;%= ... %&gt;) ni jsp:getProperty n'échappent le HTML.
 * Toute valeur TEXTE saisie par un utilisateur doit donc passer par {@link #esc(Object)} avant d'être
 * affichée (protection contre l'injection de HTML/JavaScript, ou "XSS").
 */
public final class HtmlUtil {

    private HtmlUtil() {
    }

    /** Échappe &amp; &lt; &gt; " ' ; retourne "" si la valeur est null. */
    public static String esc(Object valeur) {
        if (valeur == null) {
            return "";
        }
        String s = valeur.toString();
        StringBuilder sb = new StringBuilder(s.length() + 16);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '&':
                    sb.append("&amp;");
                    break;
                case '<':
                    sb.append("&lt;");
                    break;
                case '>':
                    sb.append("&gt;");
                    break;
                case '"':
                    sb.append("&quot;");
                    break;
                case '\'':
                    sb.append("&#39;");
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.toString();
    }

    /** Formate un montant avec 3 décimales (ex. 1234.500) ; "" si null. */
    public static String montant(BigDecimal valeur) {
        if (valeur == null) {
            return "";
        }
        return valeur.setScale(3, RoundingMode.HALF_UP).toPlainString();
    }
}
