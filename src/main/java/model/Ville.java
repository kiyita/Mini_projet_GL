package model;

import java.util.Objects;

/**
 * Classe modèle pour les villes
 */
public class Ville {
    String nom;
    String pays;
    Hotel hotel;

    //CONSTRUCTEURS

    /**
     *
     * @param pays
     * @param hotel
     * @param nom
     */
    public Ville(String pays, Hotel hotel,  String nom) {
        this.pays = pays;
        this.hotel = hotel;
        this.nom = nom;
    }

    /**
     *
     * @param nom
     */
    public Ville(String nom) {
        this.nom = nom;
    }

    /**
     *
     * @param nom
     * @param pays
     */
    public Ville(String nom, String pays) {
        this.pays = pays;
        this.nom = nom;
    }

    //SETTERS

    /**
     *
     * @param pays
     */
    public void setPays(String pays) {
        this.pays = pays;
    }

    /**
     *
     * @param hotel
     */
    public void setHotel(Hotel hotel) {
        this.hotel = hotel;
    }

    /**
     *
     * @param nom
     */
    public void setNom(String nom) {
        this.nom = nom;
    }

    //GETTERS

    /**
     *
     * @return
     */
    public String getPays() {
        return pays;
    }

    /**
     *
     * @return
     */
    public Hotel getHotel() {
        return hotel;
    }

    /**
     *
     * @return
     */
    public String getNom() {return nom;}

    //METHODES

    /**
     *
     * @return
     */
    @Override
    public String toString() {
        return "Ville{" +
                "pays='" + pays + '\'' +
                ", hotel='" + hotel + '\'' +
                ", nom='" + nom + '\'' +
                '}';
    }

    /**
     *
     * @param o   the reference object with which to compare.
     * @return
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Ville ville)) return false;
        return Objects.equals(pays, ville.pays) && Objects.equals(hotel, ville.hotel) &&  Objects.equals(nom, ville.nom);
    }

    /**
     *
     * @return
     */
    @Override
    public int hashCode() {
        return Objects.hash(pays, hotel, nom);
    }

}