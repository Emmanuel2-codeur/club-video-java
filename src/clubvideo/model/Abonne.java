package clubvideo.model;

import java.time.LocalDate;

public class Abonne {
    private int       numAbonne;
    private String    nomAbonne;
    private String    adresseAbonne;
    private LocalDate dateAbonnement;
    private LocalDate dateEntree;
    private int       nombreLocation;

    public Abonne() {}

    public int       getNumAbonne()            { return numAbonne; }
    public void      setNumAbonne(int n)       { this.numAbonne = n; }
    public String    getNomAbonne()            { return nomAbonne; }
    public void      setNomAbonne(String n)    { this.nomAbonne = n; }
    public String    getAdresseAbonne()        { return adresseAbonne; }
    public void      setAdresseAbonne(String a){ this.adresseAbonne = a; }
    public LocalDate getDateAbonnement()       { return dateAbonnement; }
    public void      setDateAbonnement(LocalDate d){ this.dateAbonnement = d; }
    public LocalDate getDateEntree()           { return dateEntree; }
    public void      setDateEntree(LocalDate d){ this.dateEntree = d; }
    public int       getNombreLocation()       { return nombreLocation; }
    public void      setNombreLocation(int nb) { this.nombreLocation = nb; }

    @Override
    public String toString() {
        return "[" + numAbonne + "] " + nomAbonne;
    }
}
