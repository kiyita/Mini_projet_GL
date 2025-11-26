package model;

import java.util.Objects;

public class Hotel {

    //ATTRIBUTS

    private String nom;
    private String adresse;
    private int nb_etoiles;

    //CONSTRUCTEURS

    public Hotel(String nom, String adresse, int nb_etoiles) {
        this.nom = nom;
        this.adresse = adresse;
        this.nb_etoiles = nb_etoiles;
    }

    //GETTERS

    public String getNom() {
        return nom;
    }

    public String getAdresse() {
        return adresse;
    }

    public int getNb_etoiles() {
        return nb_etoiles;
    }

    //SETTERS

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public void setNb_etoiles(int nb_etoiles) {
        this.nb_etoiles = nb_etoiles;
    }

    //METHODES

    @Override
    public String toString() {
        return "Hotel{" +
                "nom='" + nom + '\'' +
                ", adresse='" + adresse + '\'' +
                ", nb_etoiles=" + nb_etoiles +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Hotel hotel)) return false;
        return nb_etoiles == hotel.nb_etoiles && Objects.equals(nom, hotel.nom) && Objects.equals(adresse, hotel.adresse);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom, adresse, nb_etoiles);
    }
}
