package clubvideo.test;

/**
 * LANCEUR GLOBAL — exécute tous les tests dans l'ordre
 *
 * HOW TO RUN :
 *   Dans NetBeans  → clic droit sur TestRunner.java → Run File
 *   Dans IntelliJ  → clic droit → Run 'TestRunner.main()'
 *   En ligne de commande :
 *     javac -cp "lib/mysql-connector-j-*.jar" -d out -sourcepath src src/clubvideo/test/TestRunner.java
 *     java  -cp "out;lib/mysql-connector-j-*.jar" clubvideo.test.TestRunner
 */
public class TestRunner {

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════════════╗");
        System.out.println("║      CLUB VIDEO — SUITE DE TESTS             ║");
        System.out.println("╚══════════════════════════════════════════════╝");
        System.out.println();

        long debut = System.currentTimeMillis();

        System.out.println("━━━ [1/4] Authentification ━━━━━━━━━━━━━━━━━━━");
        TestAuth.main(args);

        System.out.println("\n━━━ [2/4] CRUD Cassettes ━━━━━━━━━━━━━━━━━━━━");
        TestCassette.main(args);

        System.out.println("\n━━━ [3/4] CRUD Abonnés ━━━━━━━━━━━━━━━━━━━━━━");
        TestAbonne.main(args);

        System.out.println("\n━━━ [4/4] Locations & Règles métier ━━━━━━━━━");
        TestLocation.main(args);

        long duree = System.currentTimeMillis() - debut;

        int totalPassed = TestAuth.passed + TestCassette.passed + TestAbonne.passed + TestLocation.passed;
        int totalFailed = TestAuth.failed + TestCassette.failed + TestAbonne.failed + TestLocation.failed;
        int total       = totalPassed + totalFailed;

        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║              RÉSULTAT GLOBAL                 ║");
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.printf( "║  Total  : %-3d tests                          ║%n", total);
        System.out.printf( "║  ✅ OK  : %-3d                                 ║%n", totalPassed);
        System.out.printf( "║  ❌ KO  : %-3d                                 ║%n", totalFailed);
        System.out.printf( "║  ⏱ Durée: %d ms                               ║%n", duree);
        System.out.println("╚══════════════════════════════════════════════╝");

        if (totalFailed == 0) {
            System.out.println("\n  🎉 Tous les tests sont passés !");
        } else {
            System.out.println("\n  ⚠️  " + totalFailed + " test(s) en échec — vérifiez la BDD et la connexion.");
        }

        clubvideo.util.DatabaseConnection.closeConnection();
    }
}
