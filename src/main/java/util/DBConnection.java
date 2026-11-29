package util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Point d'accès UNIQUE à la base SQL Server.
 * Les paramètres (serveur, port, base, identifiant, mot de passe) sont lus dans le fichier
 * db.properties (classpath : WEB-INF/classes) : rien n'est écrit en dur dans le code.
 *
 * Usage (toujours avec try-with-resources pour fermer la connexion) :
 *   try (Connection cnx = DBConnection.getConnection()) { ... }
 */
public final class DBConnection {

    private static final String FICHIER_CONFIG = "db.properties";
    private static final String DRIVER = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

    private static String url;
    private static String utilisateur;
    private static String motDePasse;

    private DBConnection() {
    }

    /** Ouvre une NOUVELLE connexion (à fermer par l'appelant). */
    public static Connection getConnection() throws SQLException {
        charger();
        return DriverManager.getConnection(url, utilisateur, motDePasse);
    }

    /** Charge la configuration une seule fois (au premier appel). */
    private static synchronized void charger() throws SQLException {
        if (url != null) {
            return;
        }
        Properties p = new Properties();
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream(FICHIER_CONFIG)) {
            if (in == null) {
                throw new SQLException("Fichier " + FICHIER_CONFIG + " introuvable : copier db.properties.example "
                        + "vers src/main/resources/db.properties puis le renseigner.");
            }
            p.load(in);
        } catch (IOException e) {
            throw new SQLException("Lecture de " + FICHIER_CONFIG + " impossible", e);
        }
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("Pilote JDBC SQL Server introuvable : ajouter mssql-jdbc (WEB-INF/lib ou dépendance Maven)", e);
        }
        String hote = p.getProperty("db.host", "localhost").trim();
        String port = p.getProperty("db.port", "1433").trim();
        String instance = p.getProperty("db.instance", "").trim();
        String base = p.getProperty("db.name", "GestionVentes").trim();
        String chiffrement = p.getProperty("db.encrypt", "false").trim();
        String certificat = p.getProperty("db.trustServerCertificate", "true").trim();

        StringBuilder sb = new StringBuilder("jdbc:sqlserver://").append(hote);
        if (instance.isEmpty()) {
            sb.append(':').append(port);
        } else {
            // Instance nommée (ex. SQLEXPRESS) : nécessite le service "SQL Server Browser"
            sb.append('\\').append(instance);
        }
        sb.append(";databaseName=").append(base)
          .append(";encrypt=").append(chiffrement)
          .append(";trustServerCertificate=").append(certificat)
          .append(";loginTimeout=10");

        utilisateur = p.getProperty("db.user", "").trim();
        motDePasse = p.getProperty("db.password", "");
        url = sb.toString();
    }

    /**
     * Prépare un motif LIKE "contient" à partir d'un mot-clé saisi par l'utilisateur.
     * À utiliser avec : ... LIKE ? ESCAPE '\'  (les caractères % _ [ du mot-clé sont neutralisés).
     */
    public static String motifContient(String motCle) {
        String s = motCle == null ? "" : motCle.trim();
        s = s.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_").replace("[", "\\[");
        return "%" + s + "%";
    }
}
