package model;

import java.util.Objects;

/**
 * Classe modèle pour les personnes (clients et agents)
 */
public abstract class Personne {
    String nom;
    String prenom;
    String adresse;
    int telephone;
    String mdp;


    /**
     *
     * @param nom
     * @param prenom
     * @param adresse
     * @param telephone
     * @param mdp
     */
    public Personne(String nom, String prenom, String adresse, int telephone, String mdp) {
        this.nom = nom;
        this.prenom = prenom;
        this.adresse = adresse;
        this.telephone = telephone;
        this.mdp = Personne.encrytper(mdp);
    }

    //GETTERS

    /**
     *
     * @return
     */
    public String getNom() {
        return nom;
    }

    /**
     *
     * @return
     */
    public String getPrenom() {
        return prenom;
    }

    /**
     *
     * @return
     */
    public int getTelephone() {
        return telephone;
    }

    /**
     *
     * @return
     */
    public String getAdresse() {
        return adresse;
    }

    /**
     *
     * @return
     */
    public String getMdp() {
        return mdp;
    }

    //SETTERS

    /**
     *
     * @param nom
     */
    public void setNom(String nom) {
        this.nom = nom;
    }

    /**
     *
     * @param prenom
     */
    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    /**
     *
     * @param adresse
     */
    public void setAdresse(String adresse) {
        this.adresse = adresse;
    }

    /**
     *
     * @param telephone
     */
    public void setTelephone(int telephone) {
        this.telephone = telephone;
    }

    /**
     *
     * @param mdp
     */
    public void setMdp(String mdp) {
        // faut verifier qu'on n'ai aps d'inertion sql et que le mdp ne comporte pas de ' ou de "
        this.mdp = Personne.encrytper(mdp);
    }

    /**
     *
     * @param o   the reference object with which to compare.
     * @return
     */
    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Personne personne)) return false;
        return telephone == personne.telephone && Objects.equals(nom, personne.nom) && Objects.equals(prenom, personne.prenom) && Objects.equals(adresse, personne.adresse) && Objects.equals(mdp, personne.mdp);
    }

    /**
     *
     * @return
     */
    @Override
    public int hashCode() {
        return Objects.hash(nom, prenom, adresse,  telephone, mdp);
    }


    //cryptage presque cesar

    /**
     *
     * @param mdp_a_crypter
     * @return
     */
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

    /**
     *
     * @param mdp_a_decrypter
     * @return
     */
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
