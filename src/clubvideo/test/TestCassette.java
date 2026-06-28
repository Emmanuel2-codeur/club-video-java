package clubvideo.test;

import clubvideo.dao.CassetteDAO;
import clubvideo.model.Cassette;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * TEST 2 — CRUD Cassettes
 */
public class TestCassette {

    static int passed = 0;
    static int failed = 0;
    static int idTest = -1;   // ID inséré pendant le test

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   TEST : CRUD Cassettes              ║");
        System.out.println("╚══════════════════════════════════════╝\n");

        testListerCassettes();
        testInsererCassette();
        testTrouverParId();
        testModifierCassette();
        testSupprimerCassette();

        System.out.println("\n──────────────────────────────────────");
        System.out.println("  ✅ Passés : " + passed);
        System.out.println("  ❌ Échoués : " + failed);
        System.out.println("──────────────────────────────────────");
    }

    static void testListerCassettes() {
        CassetteDAO dao = new CassetteDAO();
        List<Cassette> list = dao.findAll();
        assertVrai("findAll() retourne des cassettes",    list != null);
        assertVrai("findAll() contient au moins 20 lignes", list.size() >= 20);
        if (!list.isEmpty()) {
            assertVrai("Première cassette a un titre non vide", !list.get(0).getTitre().isEmpty());
        }
    }

    static void testInsererCassette() {
        CassetteDAO dao = new CassetteDAO();
        int avant = dao.findAll().size();

        Cassette c = new Cassette();
        c.setTitre("Test Film Mock");
        c.setAuteur("Auteur Test");
        c.setDuree(90);
        c.setPrix(new BigDecimal("1500.00"));
        c.setDateAchat(LocalDate.of(2024, 1, 1));
        c.setIdCategorie(1); // Action

        boolean ok = dao.insert(c);
        assertVrai("insert() retourne true", ok);

        List<Cassette> apres = dao.findAll();
        assertVrai("findAll() grandit de 1 après insert", apres.size() == avant + 1);

        // Récupérer l'ID pour les tests suivants
        for (Cassette x : apres) {
            if ("Test Film Mock".equals(x.getTitre())) { idTest = x.getNumCassette(); break; }
        }
        assertVrai("ID du film inséré trouvé (idTest=" + idTest + ")", idTest > 0);
    }

    static void testTrouverParId() {
        if (idTest < 0) { assertFaux("findById() — insert préalable requis", false); return; }
        CassetteDAO dao = new CassetteDAO();
        Cassette c = dao.findById(idTest);
        assertVrai("findById(" + idTest + ") non null",       c != null);
        assertVrai("findById titre = 'Test Film Mock'",        c != null && "Test Film Mock".equals(c.getTitre()));
        assertVrai("findById durée = 90",                      c != null && c.getDuree() == 90);
        assertVrai("findById prix = 1500.00",                  c != null && new BigDecimal("1500.00").compareTo(c.getPrix()) == 0);
        assertVrai("findById id_categorie = 1",               c != null && c.getIdCategorie() == 1);
    }

    static void testModifierCassette() {
        if (idTest < 0) { assertFaux("update() — insert préalable requis", false); return; }
        CassetteDAO dao = new CassetteDAO();
        Cassette c = dao.findById(idTest);
        c.setTitre("Test Film Mock MODIFIE");
        c.setDuree(120);
        boolean ok = dao.update(c);
        assertVrai("update() retourne true", ok);

        Cassette modif = dao.findById(idTest);
        assertVrai("Titre modifié correctement", modif != null && "Test Film Mock MODIFIE".equals(modif.getTitre()));
        assertVrai("Durée modifiée correctement", modif != null && modif.getDuree() == 120);
    }

    static void testSupprimerCassette() {
        if (idTest < 0) { assertFaux("delete() — insert préalable requis", false); return; }
        CassetteDAO dao = new CassetteDAO();
        int avant = dao.findAll().size();
        boolean ok = dao.delete(idTest);
        assertVrai("delete() retourne true",               ok);
        assertVrai("findAll() diminue de 1 après delete",  dao.findAll().size() == avant - 1);
        assertVrai("findById() retourne null après delete", dao.findById(idTest) == null);
    }

    static void assertVrai(String label, boolean condition) {
        if (condition) { System.out.println("  ✅ " + label); passed++; }
        else           { System.out.println("  ❌ " + label); failed++; }
    }
    static void assertFaux(String label, boolean condition) { assertVrai(label, !condition); }
}
