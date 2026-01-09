package model;

import java.util.Objects;

public class Hotel {

    //ATTRIBUTS

    private String nom_ville;
    private String nom_hotel;
    private int nb_etoiles;

    //CONSTRUCTEURS

    public Hotel(String nom_ville, String nom_hotel, int nb_etoiles) {
        this.nom_ville = nom_ville;
        this.nom_hotel = nom_hotel;
        this.nb_etoiles = nb_etoiles;
    }

    public Hotel(String nom_ville) {
        this.nom_ville = nom_ville;
    }

    //GETTERS

    public String getNomVille() {
        return nom_ville;
    }

    public String getNomHotel() {
        return nom_hotel;
    }

    public int getNb_etoiles() {
        return nb_etoiles;
    }

    //SETTERS

    public void setNomVille(String nom_ville) {
        this.nom_ville = nom_ville;
    }

    public void setNomHotel(String nom_hotel) {
        this.nom_hotel = nom_hotel;
    }

    public void setNb_etoiles(int nb_etoiles) {
        this.nb_etoiles = nb_etoiles;
    }

    //METHODES

    @Override
    public String toString() {
        return "Hotel{" +
                "nom='" + nom_ville + '\'' +
                ", nom_hotel='" + nom_hotel + '\'' +
                ", nb_etoiles=" + nb_etoiles +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Hotel)) return false;
        Hotel hotel = (Hotel) o;
        return nb_etoiles == hotel.nb_etoiles && Objects.equals(nom_ville, hotel.nom_ville) && Objects.equals(nom_hotel, hotel.nom_hotel);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom_ville, nom_hotel, nb_etoiles);
    }
}
