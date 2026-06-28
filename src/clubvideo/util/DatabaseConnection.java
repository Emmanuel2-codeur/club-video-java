package clubvideo.util;

import java.io.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * ============================================================
 *  CONFIGURATION DE LA CONNEXION MySQL
 * ============================================================
 *
 *  OPTION 1 — Modifier directement les constantes ci-dessous :
 *      DB_USER = "root"
 *      DB_PASS = "votre_mot_de_passe"
 *
 *  OPTION 2 — Fichier db.properties à la racine du projet :
 *      db.user=root
 *      db.pass=votre_mot_de_passe
 *      db.host=localhost
 *      db.port=3306
 *      db.name=club_video
 *
 *  Le fichier db.properties est prioritaire sur les constantes.
 * ============================================================
 */
public class DatabaseConnection {

    // ── MODIFIEZ CES VALEURS si vous n'utilisez pas db.properties ──
    private static String DB_HOST = "localhost";
    private static String DB_PORT = "3306";
    private static String DB_NAME = "club_video";
    private static String DB_USER = "root";
    private static String DB_PASS = "";                     // ← METTEZ VOTRE MOT DE PASSE ICI

    private static Connection instance = null;
    private static boolean    configured = false;

    private DatabaseConnection() {}

    /** Charge la config depuis db.properties si le fichier existe. */
    private static void loadConfig() {
        if (configured) return;
        configured = true;

        // Cherche db.properties dans le dossier courant ou à la racine du projet
        String[] paths = {
            "db.properties",
            "ClubVideo/db.properties",
            System.getProperty("user.dir") + File.separator + "db.properties"
        };

        for (String path : paths) {
            File f = new File(path);
            if (f.exists()) {
                try (InputStream in = new FileInputStream(f)) {
                    Properties p = new Properties();
                    p.load(in);
                    DB_HOST = p.getProperty("db.host", DB_HOST);
                    DB_PORT = p.getProperty("db.port", DB_PORT);
                    DB_NAME = p.getProperty("db.name", DB_NAME);
                    DB_USER = p.getProperty("db.user", DB_USER);
                    DB_PASS = p.getProperty("db.pass", DB_PASS);
                    System.out.println("[DB] Config chargée depuis : " + f.getAbsolutePath());
                    return;
                } catch (IOException e) {
                    System.err.println("[DB] Impossible de lire db.properties : " + e.getMessage());
                }
            }
        }
        System.out.println("[DB] db.properties non trouvé → utilisation des constantes internes.");
        System.out.println("[DB] User=" + DB_USER + "  Host=" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME);
    }

    /**
     * Retourne la connexion (Singleton).
     * Lance une RuntimeException claire si la connexion est impossible,
     * pour éviter les NullPointerException en cascade dans les DAO.
     */
    public static Connection getConnection() {
        loadConfig();
        try {
            if (instance == null || instance.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                String url = "jdbc:mysql://" + DB_HOST + ":" + DB_PORT + "/" + DB_NAME
                           + "?useSSL=false&serverTimezone=UTC&useUnicode=true&characterEncoding=UTF-8"
                           + "&allowPublicKeyRetrieval=true";
                instance = DriverManager.getConnection(url, DB_USER, DB_PASS);
                System.out.println("[DB] ✅ Connexion établie — " + DB_USER + "@" + DB_HOST + "/" + DB_NAME);
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException(
                "[DB] ❌ Driver MySQL introuvable.\n" +
                "     → Ajoutez mysql-connector-j-*.jar dans le classpath.", e);
        } catch (SQLException e) {
            String hint = "";
            if (e.getMessage().contains("Access denied")) {
                hint = "\n     → Vérifiez DB_USER et DB_PASS dans DatabaseConnection.java" +
                       "\n     → Ou créez un fichier db.properties à la racine du projet." +
                       "\n     → Exemple  :  db.user=root" +
                       "\n                   db.pass=MonMotDePasse";
            } else if (e.getMessage().contains("Unknown database")) {
                hint = "\n     → Exécutez d'abord le script sql/club_video.sql dans MySQL Workbench.";
            } else if (e.getMessage().contains("Connection refused")) {
                hint = "\n     → MySQL n'est pas démarré. Démarrez le service MySQL.";
            }
            throw new RuntimeException("[DB] ❌ " + e.getMessage() + hint, e);
        }
        return instance;
    }

    public static void closeConnection() {
        if (instance != null) {
            try { instance.close(); System.out.println("[DB] Connexion fermée."); }
            catch (SQLException e) { System.err.println("[DB] Fermeture : " + e.getMessage()); }
        }
    }
}
