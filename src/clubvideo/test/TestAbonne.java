package clubvideo.test;

import clubvideo.dao.AbonneDAO;
import clubvideo.model.Abonne;

import java.time.LocalDate;
import java.util.List;

/**
 * TEST 3 — CRUD Abonnés
 */
public class TestAbonne {

    static int passed = 0;
    static int failed = 0;
    static int idTest = -1;

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   TEST : CRUD Abonnés                ║");
        System.out.println("╚══════════════════════════════════════╝\n");

        testListerAbonnes();
        testInsererAbonne();
        testTrouverParId();
        testModifierAbonne();
        testSupprimerAbonne();

        System.out.println("\n──────────────────────────────────────");
        System.out.println("  ✅ Passés : " + passed);
        System.out.println("  ❌ Échoués : " + failed);
        System.out.println("──────────────────────────────────────");
    }

    static void testListerAbonnes() {
        AbonneDAO dao = new AbonneDAO();
        List<Abonne> list = dao.findAll();
        assertVrai("findAll() retourne des abonnés",         list != null);
        assertVrai("findAll() contient 10 abonnés mock",     list.size() >= 10);
        assertVrai("Premier abonné a un nom non vide",        !list.isEmpty() && !list.get(0).getNomAbonne().isEmpty());
    }

    static void testInsererAbonne() {
        AbonneDAO dao = new AbonneDAO();
        int avant = dao.findAll().size();

        Abonne a = new Abonne();
        a.setNomAbonne("Jean Test Mock");
        a.setAdresseAbonne("Rue Test 99, Lomé");
        a.setDateAbonnement(LocalDate.of(2025, 1, 15));
        a.setDateEntree(LocalDate.of(2025, 1, 15));
        a.setNombreLocation(0);

        boolean ok = dao.insert(a);
        assertVrai("insert() retourne true", ok);
        assertVrai("findAll() grandit de 1", dao.findAll().size() == avant + 1);

        for (Abonne x : dao.findAll()) {
            if ("Jean Test Mock".equals(x.getNomAbonne())) { idTest = x.getNumAbonne(); break; }
        }
        assertVrai("ID abonné inséré trouvé (id=" + idTest + ")", idTest > 0);
    }

    static void testTrouverParId() {
        if (idTest < 0) { assertFaux("findById() — insert requis", false); return; }
        AbonneDAO dao = new AbonneDAO();
        Abonne a = dao.findById(idTest);
        assertVrai("findById(" + idTest + ") non null",          a != null);
        assertVrai("Nom correct",                                  a != null && "Jean Test Mock".equals(a.getNomAbonne()));
        assertVrai("nombre_location = 0",                          a != null && a.getNombreLocation() == 0);
        assertVrai("date_abonnement = 2025-01-15",                 a != null && LocalDate.of(2025,1,15).equals(a.getDateAbonnement()));
    }

    static void testModifierAbonne() {
        if (idTest < 0) { assertFaux("update() — insert requis", false); return; }
        AbonneDAO dao = new AbonneDAO();
        Abonne a = dao.findById(idTest);
        a.setNomAbonne("Jean Test MODIFIE");
        a.setAdresseAbonne("Nouvelle Rue 12, Kara");
        boolean ok = dao.update(a);
        assertVrai("update() retourne true", ok);

        Abonne modif = dao.findById(idTest);
        assertVrai("Nom modifié",     modif != null && "Jean Test MODIFIE".equals(modif.getNomAbonne()));
        assertVrai("Adresse modifiée", modif != null && "Nouvelle Rue 12, Kara".equals(modif.getAdresseAbonne()));
    }

    static void testSupprimerAbonne() {
        if (idTest < 0) { assertFaux("delete() — insert requis", false); return; }
        AbonneDAO dao = new AbonneDAO();
        int avant = dao.findAll().size();
        boolean ok = dao.delete(idTest);
        assertVrai("delete() retourne true",                ok);
        assertVrai("findAll() diminue de 1",                dao.findAll().size() == avant - 1);
        assertVrai("findById() null après delete",          dao.findById(idTest) == null);
    }

    static void assertVrai(String label, boolean condition) {
        if (condition) { System.out.println("  ✅ " + label); passed++; }
        else           { System.out.println("  ❌ " + label); failed++; }
    }
    static void assertFaux(String label, boolean condition) { assertVrai(label, !condition); }
}
