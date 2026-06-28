package clubvideo.dao;

import clubvideo.model.Cassette;
import clubvideo.util.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CassetteDAO {

    public List<Cassette> findAll() {
        List<Cassette> list = new ArrayList<>();
        String sql = "SELECT c.*, cat.libelle FROM cassette c "
                   + "JOIN categorie cat ON c.id_categorie = cat.id_categorie "
                   + "ORDER BY c.num_cassette";
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) list.add(map(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    public Cassette findById(int id) {
        String sql = "SELECT c.*, cat.libelle FROM cassette c "
                   + "JOIN categorie cat ON c.id_categorie = cat.id_categorie "
                   + "WHERE c.num_cassette = ?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return map(rs);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public boolean insert(Cassette c) {
        String sql = "INSERT INTO cassette(titre,auteur,duree,prix,date_achat,id_categorie) VALUES(?,?,?,?,?,?)";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getTitre());
            ps.setString(2, c.getAuteur());
            ps.setInt(3, c.getDuree());
            ps.setBigDecimal(4, c.getPrix());
            ps.setDate(5, Date.valueOf(c.getDateAchat()));
            ps.setInt(6, c.getIdCategorie());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean update(Cassette c) {
        String sql = "UPDATE cassette SET titre=?,auteur=?,duree=?,prix=?,date_achat=?,id_categorie=? WHERE num_cassette=?";
        try (PreparedStatement ps = DatabaseConnection.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getTitre());
            ps.setString(2, c.getAuteur());
            ps.setInt(3, c.getDuree());
            ps.setBigDecimal(4, c.getPrix());
            ps.setDate(5, Date.valueOf(c.getDateAchat()));
            ps.setInt(6, c.getIdCategorie());
            ps.setInt(7, c.getNumCassette());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public boolean delete(int id) {
        try (PreparedStatement ps = DatabaseConnection.getConnection()
                .prepareStatement("DELETE FROM cassette WHERE num_cassette=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    /** Retourne l'ensemble des numéros de cassette actuellement en location (pour badge Disponible/Louée). */
    public java.util.Set<Integer> findLoueeIds() {
        java.util.Set<Integer> set = new java.util.HashSet<>();
        try (Statement st = DatabaseConnection.getConnection().createStatement();
             ResultSet rs = st.executeQuery("SELECT DISTINCT num_cassette FROM location")) {
            while (rs.next()) set.add(rs.getInt(1));
        } catch (SQLException e) { /* table absente ou BDD indisponible → aucune cassette marquée louée */ }
        return set;
    }

    private Cassette map(ResultSet rs) throws SQLException {
        Cassette c = new Cassette();
        c.setNumCassette(rs.getInt("num_cassette"));
        c.setTitre(rs.getString("titre"));
        c.setAuteur(rs.getString("auteur"));
        c.setDuree(rs.getInt("duree"));
        c.setPrix(rs.getBigDecimal("prix"));
        c.setDateAchat(rs.getDate("date_achat").toLocalDate());
        c.setIdCategorie(rs.getInt("id_categorie"));
        c.setLibelleCategorie(rs.getString("libelle"));
        return c;
    }
}
