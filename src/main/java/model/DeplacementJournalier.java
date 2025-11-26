package model;


import java.time.LocalTime;
import java.util.Objects;

public class DeplacementJournalier {
    int num_journee;
    LocalTime heure_depart;
    LocalTime heure_arrivee;
    String ville_depart;
    String ville_arrivee;

    public DeplacementJournalier(int num_journee, LocalTime heure_arrivee, LocalTime heure_depart, String ville_depart, String ville_arrivee) {
        this.num_journee = num_journee;
        this.heure_depart = heure_depart;
        this.heure_arrivee = heure_arrivee;
        this.ville_depart = ville_depart;
        this.ville_arrivee = ville_arrivee;
    }

    //SETTERS


    public void setNum_journee(int num_journee) {
        this.num_journee = num_journee;
    }

    public void setHeure_arrivee(LocalTime heure_arrivee) {
        this.heure_arrivee = heure_arrivee;
    }

    public void setHeure_depart(LocalTime heure_depart) {
        this.heure_depart = heure_depart;
    }

    public void setVille_arrivee(String ville_arrivee) {
        this.ville_arrivee = ville_arrivee;
    }

    public void setVille_depart(String ville_depart) {
        this.ville_depart = ville_depart;
    }

    //GETTERS
    public int getNum_journee() {
        return num_journee;
    }

    public LocalTime getHeure_arrivee() {
        return heure_arrivee;
    }

    public LocalTime getHeure_depart() {
        return heure_depart;
    }

    public String getVille_arrivee() {
        return ville_arrivee;
    }

    public String getVille_depart() {
        return ville_depart;
    }

    //METHODES


    @Override
    public String toString() {
        return "DeplacementJournalier{" +
                "num_journee=" + num_journee +
                ", heure_depart=" + heure_depart +
                ", heure_arrivee=" + heure_arrivee +
                ", ville_depart='" + ville_depart + '\'' +
                ", ville_arrivee='" + ville_arrivee + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof DeplacementJournalier that)) return false;
        return num_journee == that.num_journee && Objects.equals(heure_depart, that.heure_depart) && Objects.equals(heure_arrivee, that.heure_arrivee) && Objects.equals(ville_depart, that.ville_depart) && Objects.equals(ville_arrivee, that.ville_arrivee);
    }

    @Override
    public int hashCode() {
        return Objects.hash(num_journee, heure_depart, heure_arrivee, ville_depart, ville_arrivee);
    }
}
