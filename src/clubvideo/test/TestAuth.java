package clubvideo.test;

import clubvideo.dao.UtilisateurDAO;
import clubvideo.util.DatabaseConnection;
import java.sql.Connection;

/**
 * TEST 1 — Authentification
 */
public class TestAuth {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   TEST : Authentification            ║");
        System.out.println("╚══════════════════════════════════════╝\n");

        // Si la BDD est inaccessible on arrête proprement
        if (!testConnexionBDD()) {
            System.out.println("\n  ⛔ Connexion BDD impossible — tests annulés.");
            System.out.println("     Vérifiez DatabaseConnection.java (DB_USER / DB_PASS)");
            System.out.println("     ou créez db.properties à la racine du projet :");
            System.out.println("         db.user=root");
            System.out.println("         db.pass=VotreMotDePasse");
            failed += 5; // compter les tests non exécutés
            return;
        }

        testLoginValide();
        testMauvaisMotDePasse();
        testLoginInexistant();
        testChampsVides();

        afficherResultat();
    }

    static boolean testConnexionBDD() {
        try {
            Connection con = DatabaseConnection.getConnection();
            boolean ok = con != null && !con.isClosed();
            assertVrai("Connexion BDD établie", ok);
            return ok;
        } catch (Exception e) {
            System.out.println("  ❌ Connexion BDD établie");
            System.out.println("     Cause : " + e.getMessage());
            failed++;
            return false;
        }
    }

    static void testLoginValide() {
        UtilisateurDAO dao = new UtilisateurDAO();
        assertVrai("admin    / admin123  → ACCEPTÉ", dao.authentifier("admin",    "admin123"));
        assertVrai("employe1 / employe1  → ACCEPTÉ", dao.authentifier("employe1", "employe1"));
        assertVrai("test     / test123   → ACCEPTÉ", dao.authentifier("test",     "test123"));
    }

    static void testMauvaisMotDePasse() {
        UtilisateurDAO dao = new UtilisateurDAO();
        assertFaux("admin / mauvais    → REFUSÉ", dao.authentifier("admin", "mauvais"));
        assertFaux("admin / Admin123   → REFUSÉ", dao.authentifier("admin", "Admin123"));
    }

    static void testLoginInexistant() {
        UtilisateurDAO dao = new UtilisateurDAO();
        assertFaux("inconnu / admin123 → REFUSÉ", dao.authentifier("inconnu", "admin123"));
    }

    static void testChampsVides() {
        UtilisateurDAO dao = new UtilisateurDAO();
        assertFaux("(vide) / (vide)    → REFUSÉ", dao.authentifier("", ""));
        assertFaux("admin  / (vide)    → REFUSÉ", dao.authentifier("admin", ""));
    }

    static void afficherResultat() {
        System.out.println("\n  ✅ " + passed + " passés  |  ❌ " + failed + " échoués");
    }

    static void assertVrai(String label, boolean condition) {
        if (condition) { System.out.println("  ✅ " + label); passed++; }
        else           { System.out.println("  ❌ " + label); failed++; }
    }
    static void assertFaux(String label, boolean condition) { assertVrai(label, !condition); }
}
