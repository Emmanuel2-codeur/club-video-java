package clubvideo.test;

import clubvideo.dao.AbonneDAO;
import clubvideo.dao.LocationDAO;
import clubvideo.model.Abonne;
import clubvideo.model.Location;

import java.util.List;

/**
 * TEST 4 — Locations & règles métier
 */
public class TestLocation {

    static int passed = 0;
    static int failed = 0;

    // Abonné avec 0 location dans les mocks
    static final int ABONNE_LIBRE    = 3;   // Yao Agbeko
    // Abonné déjà au MAX (3/3) dans les mocks
    static final int ABONNE_MAX      = 4;   // Kossi Attivor
    // Cassettes non louées dans les mocks
    static final int CASSETTE_LIBRE  = 5;   // La Verite si je mens
    static final int CASSETTE_LIBRE2 = 6;   // Le Diner de cons

    public static void main(String[] args) {
        System.out.println("╔══════════════════════════════════════╗");
        System.out.println("║   TEST : Locations & Règles métier   ║");
        System.out.println("╚══════════════════════════════════════╝\n");

        testListerLocations();
        testLouerCassette();
        testBloquerSiMax();
        testRetourCassette();
        testCompteurFinal();

        System.out.println("\n  ✅ " + passed + " passés  |  ❌ " + failed + " échoués");
    }

    static void testListerLocations() {
        LocationDAO dao = new LocationDAO();
        List<Location> list = dao.findAll();
        assertVrai("findAll() retourne des locations",          list != null);
        assertVrai("findAll() contient au moins 10 locations",  list != null && list.size() >= 10);
        if (list != null && !list.isEmpty()) {
            assertVrai("Location a un nom abonné non null",     list.get(0).getNomAbonne() != null);
            assertVrai("Location a un titre cassette non null", list.get(0).getTitreCassette() != null);
            assertVrai("Location a une date non null",          list.get(0).getDateLocation() != null);
        }
    }

    static void testLouerCassette() {
        LocationDAO locDAO = new LocationDAO();
        AbonneDAO   abDAO  = new AbonneDAO();

        // Lire l'état RÉEL en BDD avant le test (pas une valeur hardcodée)
        int nbLocAvant      = locDAO.findAll().size();
        int compteurAvant   = abDAO.findById(ABONNE_LIBRE).getNombreLocation();

        boolean ok = locDAO.louer(ABONNE_LIBRE, CASSETTE_LIBRE);
        assertVrai("louer(abonné libre, cassette libre) → true", ok);

        int nbLocApres    = locDAO.findAll().size();
        int compteurApres = abDAO.findById(ABONNE_LIBRE).getNombreLocation();

        assertVrai("Nombre total de locations +1",         nbLocApres == nbLocAvant + 1);
        assertVrai("nombre_location abonné +1",            compteurApres == compteurAvant + 1);

        // Test doublon : louer la même cassette une 2e fois NE doit PAS incrémenter le compteur
        locDAO.louer(ABONNE_LIBRE, CASSETTE_LIBRE);
        int compteurDouble = abDAO.findById(ABONNE_LIBRE).getNombreLocation();
        assertVrai("Re-louer même cassette ne double pas le compteur", compteurDouble == compteurApres);
    }

    static void testBloquerSiMax() {
        LocationDAO dao = new LocationDAO();

        // Kossi Attivor a déjà 3/3 → doit lever IllegalStateException
        boolean bloque = false;
        try {
            dao.louer(ABONNE_MAX, CASSETTE_LIBRE2);
        } catch (IllegalStateException e) {
            bloque = true;
        }
        assertVrai("louer() bloqué si abonné a déjà 3 cassettes", bloque);

        // Vérifier qu'aucune location parasite n'a été insérée
        boolean presente = false;
        for (Location l : dao.findAll()) {
            if (l.getNumAbonne() == ABONNE_MAX && l.getNumCassette() == CASSETTE_LIBRE2) {
                presente = true; break;
            }
        }
        assertVrai("Aucune location insérée malgré le blocage", !presente);

        // Compteur MAX ne bouge pas
        int compteurMax = new AbonneDAO().findById(ABONNE_MAX).getNombreLocation();
        assertVrai("Compteur abonné MAX reste 3", compteurMax == 3);
    }

    static void testRetourCassette() {
        LocationDAO locDAO = new LocationDAO();
        AbonneDAO   abDAO  = new AbonneDAO();

        int nbAvant      = locDAO.findAll().size();
        int compteurAvant = abDAO.findById(ABONNE_LIBRE).getNombreLocation();

        boolean ok = locDAO.retourner(ABONNE_LIBRE, CASSETTE_LIBRE);
        assertVrai("retourner() → true", ok);

        int nbApres       = locDAO.findAll().size();
        int compteurApres = abDAO.findById(ABONNE_LIBRE).getNombreLocation();

        assertVrai("Nombre total de locations -1",   nbApres == nbAvant - 1);
        assertVrai("nombre_location abonné -1",      compteurApres == compteurAvant - 1);

        // Retourner une cassette non louée doit retourner false sans modifier le compteur
        boolean faux = locDAO.retourner(ABONNE_LIBRE, 99);
        assertVrai("retourner() cassette inexistante → false", !faux);
        assertVrai("Compteur inchangé si retour cassette inexistante",
                   abDAO.findById(ABONNE_LIBRE).getNombreLocation() == compteurApres);
    }

    static void testCompteurFinal() {
        AbonneDAO dao = new AbonneDAO();
        // Après louer(CASSETTE_LIBRE) + retourner(CASSETTE_LIBRE),
        // le compteur doit être revenu à sa valeur initiale (0)
        Abonne libre = dao.findById(ABONNE_LIBRE);
        assertVrai("Compteur abonné libre revenu à 0 en fin de tests", libre.getNombreLocation() == 0);

        Abonne max = dao.findById(ABONNE_MAX);
        assertVrai("Compteur abonné MAX toujours à 3",                 max.getNombreLocation() == 3);
    }

    static void assertVrai(String label, boolean condition) {
        if (condition) { System.out.println("  ✅ " + label); passed++; }
        else           { System.out.println("  ❌ " + label); failed++; }
    }
}
