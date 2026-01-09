package model;

import java.util.Objects;

/**
 * Classe modèle pour les hotels
 */
public class Hotel {

    //ATTRIBUTS

    private String nom_ville;
    private String nom_hotel;
    private int nb_etoiles;

    //CONSTRUCTEURS

    /**
     *
     * @param nom_ville
     * @param nom_hotel
     * @param nb_etoiles
     */
    public Hotel(String nom_ville, String nom_hotel, int nb_etoiles) {
        this.nom_ville = nom_ville;
        this.nom_hotel = nom_hotel;
        this.nb_etoiles = nb_etoiles;
    }

    /**
     *
     * @param nom_ville
     */
    public Hotel(String nom_ville) {
        this.nom_ville = nom_ville;
    }

    //GETTERS

    /**
     *
     * @return
     */
    public String getNomVille() {
        return nom_ville;
    }

    /**
     *
     * @return
     */
    public String getNomHotel() {
        return nom_hotel;
    }

    /**
     *
     * @return
     */
    public int getNb_etoiles() {
        return nb_etoiles;
    }

    //SETTERS

    public void setNomVille(String nom_ville) {
        this.nom_ville = nom_ville;
    }

    /**
     *
     * @param nom_hotel
     */
    public void setNomHotel(String nom_hotel) {
        this.nom_hotel = nom_hotel;
    }

    /**
     *
     * @param nb_etoiles
     */
    public void setNb_etoiles(int nb_etoiles) {
        this.nb_etoiles = nb_etoiles;
    }

    //METHODES

    /**
     *
     * @return
     */
    @Override
    public String toString() {
        return "Hotel{" +
                "nom='" + nom_ville + '\'' +
                ", nom_hotel='" + nom_hotel + '\'' +
                ", nb_etoiles=" + nb_etoiles +
                '}';
    }

    /**
     *
     * @param o   the reference object with which to compare.
     * @return
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Hotel hotel)) return false;
        return nb_etoiles == hotel.nb_etoiles && Objects.equals(nom_ville, hotel.nom_ville) && Objects.equals(nom_hotel, hotel.nom_hotel);
    }

    /**
     *
     * @return
     */
    @Override
    public int hashCode() {
        return Objects.hash(nom_ville, nom_hotel, nb_etoiles);
    }
}
