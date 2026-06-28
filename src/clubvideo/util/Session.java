package clubvideo.util;

/**
 * Session utilisateur — singleton statique partagé dans toute l'appli.
 * Contient le login et le rôle de l'utilisateur connecté.
 */
public class Session {

    public static final String ADMIN   = "ADMIN";
    public static final String EMPLOYE = "EMPLOYE";
    public static final String CLIENT  = "CLIENT";

    private static String login = "";
    private static String role  = CLIENT;

    private Session() {}

    public static void ouvrir(String login, String role) {
        Session.login = login;
        Session.role  = role;
    }

    public static void fermer() {
        Session.login = "";
        Session.role  = CLIENT;
    }

    public static String getLogin() { return login; }
    public static String getRole()  { return role; }

    public static boolean isAdmin()   { return ADMIN.equals(role); }
    public static boolean isEmploye() { return EMPLOYE.equals(role) || isAdmin(); }
    public static boolean isClient()  { return CLIENT.equals(role); }

    /** Libellé affiché dans la topbar */
    public static String getBadge() {
        String icon = isAdmin() ? "👑" : isEmploye() ? "🛠" : "👤";
        return icon + "  " + login + "  •  " + role;
    }
}
