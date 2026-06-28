package clubvideo.model;

import java.time.LocalDate;

public class Location {
    private int       numAbonne;
    private String    nomAbonne;
    private int       numCassette;
    private String    titreCassette;
    private String    categorie;
    private LocalDate dateLocation;

    public Location() {}

    public int       getNumAbonne()           { return numAbonne; }
    public void      setNumAbonne(int n)      { this.numAbonne = n; }
    public String    getNomAbonne()           { return nomAbonne; }
    public void      setNomAbonne(String n)   { this.nomAbonne = n; }
    public int       getNumCassette()         { return numCassette; }
    public void      setNumCassette(int n)    { this.numCassette = n; }
    public String    getTitreCassette()       { return titreCassette; }
    public void      setTitreCassette(String t){ this.titreCassette = t; }
    public String    getCategorie()           { return categorie; }
    public void      setCategorie(String c)   { this.categorie = c; }
    public LocalDate getDateLocation()        { return dateLocation; }
    public void      setDateLocation(LocalDate d){ this.dateLocation = d; }
}
