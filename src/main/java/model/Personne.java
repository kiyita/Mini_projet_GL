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
        this.mdp = Personne.encrytper(mdp);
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
        // faut verifier qu'on n'ai aps d'inertion sql et que le mdp ne comporte pas de ' ou de "
        this.mdp = Personne.encrytper(mdp);
    }


    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Personne)) return false;
        Personne personne = (Personne) o;
        return telephone == personne.telephone && Objects.equals(nom, personne.nom) && Objects.equals(prenom, personne.prenom) && Objects.equals(adresse, personne.adresse) && Objects.equals(mdp, personne.mdp);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nom, prenom, adresse,  telephone, mdp);
    }


    //cryptage presque cesar
    public static String encrytper(String mdp_a_crypter){

        //on decale que les lettres pas les symboles et ca boucle sur les lettre genre z+1 = a
        //cesar de 10

        int decalage=10;
        String mdp_crypte="";
        for (int i=0; i<mdp_a_crypter.length();i++){
            int c = mdp_a_crypter.charAt(i);
            if(c>=65 && c<=90){//lettre majuscule
                c=(c-65+decalage)%26 +65;
            }
            else if(c>=97 && c<=122){//lettre minuscule
                c=(c-97+decalage)%26 +97;
            }
            //si ce n'est pas une lettre on n'y touche pas
            mdp_crypte=mdp_crypte+(char)c;
        }
        return mdp_crypte;
    }

    public static String decrypter(String mdp_a_decrypter){

        int decalage=10;

        String mdp_decrypte="";
        for (int i=0; i<mdp_a_decrypter.length();i++)  {

            int c = mdp_a_decrypter.charAt(i);

            if(c>=65 && c<=90){//lettre majuscule
                c=(c-65-decalage+26)%26 +65;
            }
            else if(c>=97 && c<=122){//lettre minuscule
                c=(c-97-decalage+26)%26 +97;
            }
            mdp_decrypte=mdp_decrypte+(char)c;
        }
        return mdp_decrypte;
    }


}
