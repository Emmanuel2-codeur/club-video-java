package clubvideo.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Cassette {
    private int        numCassette;
    private String     titre;
    private String     auteur;
    private int        duree;          // minutes
    private BigDecimal prix;
    private LocalDate  dateAchat;
    private int        idCategorie;
    private String     libelleCategorie;

    public Cassette() {}

    // Getters / Setters
    public int        getNumCassette()        { return numCassette; }
    public void       setNumCassette(int n)   { this.numCassette = n; }
    public String     getTitre()              { return titre; }
    public void       setTitre(String t)      { this.titre = t; }
    public String     getAuteur()             { return auteur; }
    public void       setAuteur(String a)     { this.auteur = a; }
    public int        getDuree()              { return duree; }
    public void       setDuree(int d)         { this.duree = d; }
    public BigDecimal getPrix()               { return prix; }
    public void       setPrix(BigDecimal p)   { this.prix = p; }
    public LocalDate  getDateAchat()          { return dateAchat; }
    public void       setDateAchat(LocalDate d){ this.dateAchat = d; }
    public int        getIdCategorie()        { return idCategorie; }
    public void       setIdCategorie(int id)  { this.idCategorie = id; }
    public String     getLibelleCategorie()   { return libelleCategorie; }
    public void       setLibelleCategorie(String l){ this.libelleCategorie = l; }

    @Override
    public String toString() {
        return "[" + numCassette + "] " + titre + " (" + libelleCategorie + ")";
    }
}
