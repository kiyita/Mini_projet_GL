package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Objects;

/**
 * Classe modèle pour les circuits
 */
public class Circuit {
    int id_circuit;
    Ville ville_depart;
    Ville ville_arrivee;
    int nb_place;
    ArrayList<DeplacementJournalier> suite_deplacements;
    LocalDateTime date_depart;
    LocalDateTime date_arrivee;
    int prix_personne;

    //CONSTRUCTEURS

    /**
     *
     * @param id_circuit
     * @param ville_depart
     * @param ville_arrivee
     * @param nb_place
     * @param suite_deplacements
     * @param date_depart
     * @param date_arrivee
     * @param prix_personne
     */
    public Circuit(int id_circuit, Ville ville_depart, Ville ville_arrivee, int nb_place, ArrayList<DeplacementJournalier> suite_deplacements, LocalDateTime date_depart, LocalDateTime date_arrivee,  int prix_personne) {
        this.id_circuit = id_circuit;
        this.ville_depart = ville_depart;
        this.ville_arrivee = ville_arrivee;
        this.nb_place = nb_place;
        this.suite_deplacements = suite_deplacements;
        this.date_depart = date_depart;
        this.date_arrivee = date_arrivee;
        this.prix_personne = prix_personne;
    }

    //SETTERS

    /**
     *
     * @param id_circuit
     */
    public void setId_circuit(int  id_circuit) {
        this.id_circuit = id_circuit;
    }

    /**
     *
     * @param ville_depart
     */
    public void setVille_depart(Ville ville_depart) {
        this.ville_depart = ville_depart;
    }

    /**
     *
     * @param ville_arrivee
     */
    public void setVille_arrivee(Ville ville_arrivee) {
        this.ville_arrivee = ville_arrivee;
    }

    /**
     *
     * @param nb_place
     */
    public void setNb_place(int nb_place) {
        this.nb_place = nb_place;
    }

    /**
     *
     * @param suite_deplacements
     */
    public void setSuite_deplacements(ArrayList<DeplacementJournalier> suite_deplacements) {
        this.suite_deplacements = suite_deplacements;
    }

    /**
     *
     * @param date_depart
     */
    public void setDate_depart(LocalDateTime date_depart) {
        this.date_depart = date_depart;
    }

    /**
     *
     * @param date_arrivee
     */
    public void setDate_arrivee(LocalDateTime date_arrivee) {
        this.date_arrivee = date_arrivee;
    }

    /**
     *
     * @param prix_personne
     */
    public void setPrix_personne(int prix_personne) {this.prix_personne = prix_personne;}


    //GETTERS

    /**
     *
     * @return
     */
    public int getId_circuit() {
        return id_circuit;
    }

    /**
     *
     * @return
     */
    public Ville getVille_depart() {
        return ville_depart;
    }

    /**
     *
     * @return
     */
    public Ville getVille_arrivee() {
        return ville_arrivee;
    }

    /**
     *
     * @return
     */
    public int getNb_place() {
        return nb_place;
    }

    /**
     *
     * @return
     */
    public ArrayList<DeplacementJournalier> getSuite_deplacements() {
        return suite_deplacements;
    }

    /**
     *
     * @return
     */
    public LocalDateTime getDate_depart() {
        return date_depart;
    }

    /**
     *
     * @return
     */
    public LocalDateTime getDate_arrivee() {
        return date_arrivee;
    }

    /**
     *
     * @return
     */
    public int getPrix_personne() {
        return prix_personne;
    }

    //METHODES

    /**
     *
     * @return
     */
    @Override
    public String toString() {
        return "Circuit{" +
                "id_circuit=" + id_circuit +
                "ville_depart=" + ville_depart +
                ", ville_arrivee=" + ville_arrivee +
                ", nb_place=" + nb_place +
                ", suite_deplacements=" + suite_deplacements +
                ", date_depart=" + date_depart +
                ", date_arrivee=" + date_arrivee +
                ", prix_personne=" + prix_personne +
                '}';
    }

    /**
     *
     * @param o   the reference object with which to compare.
     * @return
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Circuit circuit)) return false;
        return nb_place == circuit.nb_place && Objects.equals(ville_depart, circuit.ville_depart) && Objects.equals(ville_arrivee, circuit.ville_arrivee) && Objects.equals(suite_deplacements, circuit.suite_deplacements) && Objects.equals(date_depart, circuit.date_depart) && Objects.equals(date_arrivee, circuit.date_arrivee) && Objects.equals(id_circuit, circuit.id_circuit)&& Objects.equals(prix_personne, circuit.prix_personne);
    }

    /**
     *
     * @return
     */
    @Override
    public int hashCode() {
        return Objects.hash(id_circuit, ville_depart, ville_arrivee, nb_place, suite_deplacements, date_depart, date_arrivee, prix_personne);
    }


}
