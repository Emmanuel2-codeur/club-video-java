package clubvideo.dao;

import clubvideo.model.Categorie;
import clubvideo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAO {

    public List<Categorie> findAll() {
        List<Categorie> list = new ArrayList<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM categorie ORDER BY libelle")) {
            while (rs.next())
                list.add(new Categorie(rs.getInt("id_categorie"), rs.getString("libelle")));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public boolean insert(String libelle) {
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("INSERT INTO categorie(libelle) VALUES(?)")) {
            ps.setString(1, libelle);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("DELETE FROM categorie WHERE id_categorie=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }
}
