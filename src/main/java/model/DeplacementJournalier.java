package model;


import java.time.LocalDateTime;
import java.util.Objects;

public class DeplacementJournalier {
    int id_journee;
    int num_journee;
    LocalDateTime date_depart;
    LocalDateTime date_arrivee;
    Ville ville_depart;
    Ville ville_arrivee;

    public DeplacementJournalier(int id_journee, int num_journee, LocalDateTime date_depart, LocalDateTime date_arrivee, Ville ville_depart, Ville ville_arrivee) {
        this.id_journee = id_journee;
        this.num_journee = num_journee;
        this.date_depart = date_depart;
        this.date_arrivee = date_arrivee;
        this.ville_depart = ville_depart;
        this.ville_arrivee = ville_arrivee;
    }

    //SETTERS

    public void setId_journee(int id_journee) {
        this.id_journee = id_journee;
    }

    public void setNum_journee(int num_journee) {
        this.num_journee = num_journee;
    }

    public void setDate_arrivee(LocalDateTime date_arrivee) {
        this.date_arrivee = date_arrivee;
    }

    public void setDate_depart(LocalDateTime date_depart) {
        this.date_depart = date_depart;
    }

    public void setVille_arrivee(Ville ville_arrivee) {
        this.ville_arrivee = ville_arrivee;
    }

    public void setVille_depart(Ville ville_depart) {
        this.ville_depart = ville_depart;
    }

    //GETTERS
    public int getId_journee() {
        return id_journee;
    }

    public int getNum_journee() {
        return num_journee;
    }

    public LocalDateTime getDate_arrivee() {
        return date_arrivee;
    }

    public LocalDateTime getDate_depart() {
        return date_depart;
    }

    public Ville getVille_arrivee() {
        return ville_arrivee;
    }

    public Ville getVille_depart() {
        return ville_depart;
    }

    //METHODES


    @Override
    public String toString() {
        return "DeplacementJournalier{" +
                "id_journee=" + id_journee +
                ", num_journee=" + num_journee +
                ", date_depart=" + date_depart +
                ", date_arrivee=" + date_arrivee +
                ", ville_depart=" + ville_depart +
                ", ville_arrivee=" + ville_arrivee +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof DeplacementJournalier)) return false;
        DeplacementJournalier that = (DeplacementJournalier) o;
        return num_journee == that.num_journee && Objects.equals(date_depart, that.date_depart) && Objects.equals(date_arrivee, that.date_arrivee) && Objects.equals(ville_depart, that.ville_depart) && Objects.equals(ville_arrivee, that.ville_arrivee) && Objects.equals(id_journee, that.id_journee);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id_journee, num_journee, date_depart, date_arrivee, ville_depart, ville_arrivee);
    }
}
