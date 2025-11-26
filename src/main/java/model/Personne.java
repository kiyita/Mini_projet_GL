package model;

import java.util.Objects;

public abstract class Personne {
    String nom;
    String prenom;
    String adresse;
    int telephone;
    String mdp;


    public Personne(String nom, String prenom, String adresse, int telephone, String mdp) {
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.telephone = telephone;
        this.mdp = mdp;
    }

    //GETTERS

    public String getNom() {
        return nom;
    }

    public String getPrenom() {
        return prenom;
    }

    public int getTelephone() {
        return telephone;
    }

    public String getAdresse() {
        return adresse;
    }

    public String getMdp() {
        return mdp;
    }

    //SETTERS


    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    public void setTelephone(int telephone) {
        this.telephone = telephone;
    }

    public void setMdp(String mdp) {
        // FAUDRA FAIRE UN HASH
        this.mdp = mdp;
    }

    @Override
    public String toString(){
        return "( nom" + nom+ ",prenom" + prenom + ",adresse"+adresse+", telephone"+telephone +")";
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Personne personne)) return false;
        return telephone == personne.telephone && Objects.equals(nom, personne.nom) && Objects.equals(prenom, personne.prenom) && Objects.equals(adresse, personne.adresse) && Objects.equals(mdp, personne.mdp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom, prenom, adresse,  telephone, mdp);
    }


}
