package clubvideo.dao;

import clubvideo.model.Abonne;
import clubvideo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AbonneDAO {

    public List<Abonne> findAll() {
        List<Abonne> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM abonne ORDER BY num_abonne")) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Abonne findById(int id) {
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("SELECT * FROM abonne WHERE num_abonne=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(Abonne a) {
        String sql = "INSERT INTO abonne(nom_abonne,adresse_abonne,date_abonnement,date_entree,nombre_location) VALUES(?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, a.getNomAbonne());
            ps.setString(2, a.getAdresseAbonne());
            ps.setDate(3, Date.valueOf(a.getDateAbonnement()));
            ps.setDate(4, Date.valueOf(a.getDateEntree()));
            ps.setInt(5, a.getNombreLocation());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Abonne a) {
        String sql = "UPDATE abonne SET nom_abonne=?,adresse_abonne=?,date_abonnement=?,date_entree=?,nombre_location=? WHERE num_abonne=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, a.getNomAbonne());
            ps.setString(2, a.getAdresseAbonne());
            ps.setDate(3, Date.valueOf(a.getDateAbonnement()));
            ps.setDate(4, Date.valueOf(a.getDateEntree()));
            ps.setInt(5, a.getNombreLocation());
            ps.setInt(6, a.getNumAbonne());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("DELETE FROM abonne WHERE num_abonne=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    private Abonne map(ResultSet rs) throws SQLException {
        Abonne a = new Abonne();
        a.setNumAbonne(rs.getInt("num_abonne"));
        a.setNomAbonne(rs.getString("nom_abonne"));
        a.setAdresseAbonne(rs.getString("adresse_abonne"));
        a.setDateAbonnement(rs.getDate("date_abonnement").toLocalDate());
        a.setDateEntree(rs.getDate("date_entree").toLocalDate());
        a.setNombreLocation(rs.getInt("nombre_location"));
        return a;
    }
}
