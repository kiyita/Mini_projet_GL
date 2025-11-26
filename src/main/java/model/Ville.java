package model;

import java.util.Objects;

public class Ville {
    String pays;
    String hotel;

    //CONSTRUCTEURS

    Ville(String pays, String hotel) {
        this.pays = pays;
        this.hotel = hotel;
    }

    //SETTERS

    public void setPays(String pays) {
        this.pays = pays;
    }

    public void setHotel(String hotel) {
        this.hotel = hotel;
    }

    //GETTERS

    public String getPays() {
        return pays;
    }
    public String getHotel() {
        return hotel;
    }

    //METHODES


    @Override
    public String toString() {
        return "Ville{" +
                "pays='" + pays + '\'' +
                ", hotel='" + hotel + '\'' +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Ville ville)) return false;
        return Objects.equals(pays, ville.pays) && Objects.equals(hotel, ville.hotel);
    }

    @Override
    public int hashCode() {
        return Objects.hash(pays, hotel);
    }

}