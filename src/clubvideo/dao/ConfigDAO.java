package clubvideo.dao;

import clubvideo.util.DatabaseConnection;
import java.sql.*;

/**
 * Accès à la table config — paramètres système modifiables par l'admin.
 */
public class ConfigDAO {

    public int getLimiteLocation() {
        try {
            PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("SELECT valeur FROM config WHERE cle = 'limite_location'");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return Integer.parseInt(rs.getString(1));
        } catch (Exception e) { e.printStackTrace(); }
        return 3; // valeur par défaut si erreur
    }

    public boolean setLimiteLocation(int nouvelle) {
        if (nouvelle < 1 || nouvelle > 10) return false;
        try {
            PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("UPDATE config SET valeur = ? WHERE cle = 'limite_location'");
            ps.setString(1, String.valueOf(nouvelle));
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }

    public String get(String cle) {
        try {
            PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("SELECT valeur FROM config WHERE cle = ?");
            ps.setString(1, cle);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString(1);
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    public boolean set(String cle, String valeur) {
        try {
            PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("INSERT INTO config(cle,valeur) VALUES(?,?) ON DUPLICATE KEY UPDATE valeur=?");
            ps.setString(1, cle); ps.setString(2, valeur); ps.setString(3, valeur);
            return ps.executeUpdate() > 0;
        } catch (Exception e) { e.printStackTrace(); return false; }
    }
}
