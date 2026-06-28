package clubvideo.dao;

import clubvideo.util.DatabaseConnection;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.sql.*;

public class UtilisateurDAO {

    /** Retourne le rôle si login/mdp valides, null sinon. */
    public String getRole(String login, String motPasse) {
        if (login == null || login.isEmpty() || motPasse == null || motPasse.isEmpty()) return null;
        try {
            PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("SELECT mot_passe, role FROM utilisateur WHERE login = ?");
            ps.setString(1, login);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return null;
            String stored = rs.getString("mot_passe");
            boolean ok = sha256(motPasse).equalsIgnoreCase(stored) || motPasse.equals(stored);
            return ok ? rs.getString("role") : null;
        } catch (RuntimeException e) { throw e; }
          catch (SQLException e) { e.printStackTrace(); return null; }
    }

    /** Rétrocompatibilité tests. */
    public boolean authentifier(String login, String motPasse) {
        return getRole(login, motPasse) != null;
    }

    /** Inscription d'un nouveau CLIENT. Retourne false si login déjà pris. */
    public boolean inscrire(String login, String motPasse) {
        if (login == null || login.trim().isEmpty()) return false;
        try {
            // Vérifier unicité
            PreparedStatement chk = DatabaseConnection.getConnection()
                .prepareStatement("SELECT COUNT(*) FROM utilisateur WHERE login = ?");
            chk.setString(1, login.trim());
            ResultSet rs = chk.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) return false; // login déjà pris

            PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("INSERT INTO utilisateur(login, mot_passe, role) VALUES(?,?,'CLIENT')");
            ps.setString(1, login.trim());
            ps.setString(2, sha256(motPasse));
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    /** Créer un utilisateur avec rôle spécifique (ADMIN uniquement). */
    public boolean creerUtilisateur(String login, String motPasse, String role) {
        try {
            PreparedStatement chk = DatabaseConnection.getConnection()
                .prepareStatement("SELECT COUNT(*) FROM utilisateur WHERE login = ?");
            chk.setString(1, login.trim());
            ResultSet rs = chk.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) return false;

            PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("INSERT INTO utilisateur(login, mot_passe, role) VALUES(?,?,?)");
            ps.setString(1, login.trim());
            ps.setString(2, sha256(motPasse));
            ps.setString(3, role);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    /** Liste tous les utilisateurs (pour l'admin). */
    public java.util.List<String[]> findAll() {
        java.util.List<String[]> list = new java.util.ArrayList<>();
        try {
            ResultSet rs = DatabaseConnection.getConnection()
                .createStatement()
                .executeQuery("SELECT id_user, login, role FROM utilisateur ORDER BY role, login");
            while (rs.next())
                list.add(new String[]{rs.getString(1), rs.getString(2), rs.getString(3)});
        } catch (Exception e) { e.printStackTrace(); }
        return list;
    }

    /** Supprimer un utilisateur (admin only, ne peut pas supprimer lui-même). */
    public boolean supprimer(int idUser) {
        try {
            PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("DELETE FROM utilisateur WHERE id_user = ?");
            ps.setInt(1, idUser);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public static String sha256(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] bytes = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (Exception e) { return input; }
    }
}
