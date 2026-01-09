package model;

import java.util.Objects;

public class Ville {
    String nom;
    String pays;
    Hotel hotel;

    //CONSTRUCTEURS

    public Ville(String pays, Hotel hotel,  String nom) {
        this.pays = pays;
        this.hotel = hotel;
        this.nom = nom;
    }

    public Ville(String nom) {
        this.nom = nom;
    }

    public Ville(String nom, String pays) {
        this.pays = pays;
        this.nom = nom;
    }

    //SETTERS

    public void setPays(String pays) {
        this.pays = pays;
    }

    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    //GETTERS

    public String getPays() {
        return pays;
    }
    public Hotel getHotel() {
        return hotel;
    }
    public String getNom() {return nom;}

    //METHODES


    @Override
    public String toString() {
        return "Ville{" +
                "pays='" + pays + '\'' +
                ", hotel='" + hotel + '\'' +
                ", nom='" + nom + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Ville)) return false;
        Ville ville = (Ville) o;
        return Objects.equals(pays, ville.pays) && Objects.equals(hotel, ville.hotel) &&  Objects.equals(nom, ville.nom);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pays, hotel, nom);
    }

}