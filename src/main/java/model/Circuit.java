package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Objects;

public class Circuit {
    Ville ville_depart;
    Ville ville_arrivee;
    int nb_place;
    ArrayList<DeplacementJournalier> suite_deplacements;
    LocalDate date_depart;
    LocalDate date_arrivee;

    //CONSTRUCTEURS


    public Circuit(Ville ville_depart, Ville ville_arrivee, int nb_place, ArrayList<DeplacementJournalier> suite_deplacements, LocalDate date_depart, LocalDate date_arrivee) {
        this.ville_depart = ville_depart;
        this.ville_arrivee = ville_arrivee;
        this.nb_place = nb_place;
        this.suite_deplacements = suite_deplacements;
        this.date_depart = date_depart;
        this.date_arrivee = date_arrivee;
    }

    //SETTERS

    public void setVille_depart(Ville ville_depart) {
        this.ville_depart = ville_depart;
    }

    public void setVille_arrivee(Ville ville_arrivee) {
        this.ville_arrivee = ville_arrivee;
    }

    public void setNb_place(int nb_place) {
        this.nb_place = nb_place;
    }

    public void setSuite_deplacements(ArrayList<DeplacementJournalier> suite_deplacements) {
        this.suite_deplacements = suite_deplacements;
    }

    public void setDate_depart(LocalDate date_depart) {
        this.date_depart = date_depart;
    }

    public void setDate_arrivee(LocalDate date_arrivee) {
        this.date_arrivee = date_arrivee;
    }


    //GETTERS

    public Ville getVille_depart() {
        return ville_depart;
    }

    public Ville getVille_arrivee() {
        return ville_arrivee;
    }

    public int getNb_place() {
        return nb_place;
    }

    public ArrayList<DeplacementJournalier> getSuite_deplacements() {
        return suite_deplacements;
    }

    public LocalDate getDate_depart() {
        return date_depart;
    }

    public LocalDate getDate_arrivee() {
        return date_arrivee;
    }


    //METHODES

    @Override
    public String toString() {
        return "Circuit{" +
                "ville_depart=" + ville_depart +
                ", ville_arrivee=" + ville_arrivee +
                ", nb_place=" + nb_place +
                ", suite_deplacements=" + suite_deplacements +
                ", date_depart=" + date_depart +
                ", date_arrivee=" + date_arrivee +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Circuit circuit)) return false;
        return nb_place == circuit.nb_place && Objects.equals(ville_depart, circuit.ville_depart) && Objects.equals(ville_arrivee, circuit.ville_arrivee) && Objects.equals(suite_deplacements, circuit.suite_deplacements) && Objects.equals(date_depart, circuit.date_depart) && Objects.equals(date_arrivee, circuit.date_arrivee);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ville_depart, ville_arrivee, nb_place, suite_deplacements, date_depart, date_arrivee);
    }


}
