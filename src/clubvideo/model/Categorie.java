package clubvideo.model;

public class Categorie {
    private int idCategorie;
    private String libelle;

    public Categorie() {}
    public Categorie(int id, String libelle) { this.idCategorie = id; this.libelle = libelle; }

    public int    getIdCategorie() { return idCategorie; }
    public void   setIdCategorie(int id) { this.idCategorie = id; }
    public String getLibelle()     { return libelle; }
    public void   setLibelle(String l) { this.libelle = l; }

    @Override public String toString() { return libelle; }
}
