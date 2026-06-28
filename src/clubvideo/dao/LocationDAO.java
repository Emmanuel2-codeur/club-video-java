package clubvideo.dao;

import clubvideo.model.Location;
import clubvideo.util.DatabaseConnection;
import java.sql.*;
import java.util.*;

public class LocationDAO {

    private final ConfigDAO configDAO = new ConfigDAO();

    public List<Location> findAll() {
        List<Location> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM vue_locations ORDER BY date_location DESC")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean louer(int numAbonne, int numCassette) {
        int limite = configDAO.getLimiteLocation(); // lire depuis DB, pas hardcodé
        Connection con = DatabaseConnection.getConnection();
        try {
            // 1. Vérifier le compteur AVANT la transaction
            PreparedStatement check = con.prepareStatement(
                "SELECT nombre_location FROM abonne WHERE num_abonne = ?");
            check.setInt(1, numAbonne);
            ResultSet rs = check.executeQuery();
            if (!rs.next()) return false;
            int nb = rs.getInt(1);
            if (nb >= limite)
                throw new IllegalStateException(
                    "Cet abonné a atteint la limite de " + limite + " cassette(s) louée(s) !");

            // 2. Doublon ?
            PreparedStatement exist = con.prepareStatement(
                "SELECT COUNT(*) FROM location WHERE num_abonne=? AND num_cassette=?");
            exist.setInt(1, numAbonne); exist.setInt(2, numCassette);
            ResultSet re = exist.executeQuery(); re.next();
            boolean dejaLoue = re.getInt(1) > 0;

            // 3. Transaction
            con.setAutoCommit(false);
            try {
                PreparedStatement ins = con.prepareStatement(
                    "INSERT INTO location(num_abonne,num_cassette,date_location) VALUES(?,?,CURDATE()) " +
                    "ON DUPLICATE KEY UPDATE date_location=CURDATE()");
                ins.setInt(1, numAbonne); ins.setInt(2, numCassette);
                ins.executeUpdate();

                if (!dejaLoue) {
                    PreparedStatement upd = con.prepareStatement(
                        "UPDATE abonne SET nombre_location=nombre_location+1 WHERE num_abonne=?");
                    upd.setInt(1, numAbonne); upd.executeUpdate();
                }
                con.commit();
            } catch (SQLException e) { con.rollback(); throw e; }
            finally { con.setAutoCommit(true); }
            return true;

        } catch (IllegalStateException e) { throw e; }
          catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean retourner(int numAbonne, int numCassette) {
        Connection con = DatabaseConnection.getConnection();
        try {
            con.setAutoCommit(false);
            try {
                PreparedStatement del = con.prepareStatement(
                    "DELETE FROM location WHERE num_abonne=? AND num_cassette=?");
                del.setInt(1, numAbonne); del.setInt(2, numCassette);
                int rows = del.executeUpdate();
                if (rows > 0) {
                    PreparedStatement upd = con.prepareStatement(
                        "UPDATE abonne SET nombre_location=GREATEST(0,nombre_location-1) WHERE num_abonne=?");
                    upd.setInt(1, numAbonne); upd.executeUpdate();
                }
                con.commit();
                return rows > 0;
            } catch (SQLException e) { con.rollback(); throw e; }
            finally { con.setAutoCommit(true); }
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Location map(ResultSet rs) throws SQLException {
        Location l = new Location();
        l.setNumAbonne(rs.getInt("num_abonne"));
        l.setNomAbonne(rs.getString("nom_abonne"));
        l.setNumCassette(rs.getInt("num_cassette"));
        l.setTitreCassette(rs.getString("titre"));
        l.setCategorie(rs.getString("categorie"));
        l.setDateLocation(rs.getDate("date_location").toLocalDate());
        return l;
    }
}
