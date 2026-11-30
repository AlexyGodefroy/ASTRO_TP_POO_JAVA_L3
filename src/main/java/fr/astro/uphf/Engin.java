package fr.astro.uphf;

public abstract class Engin implements Deplacable{
    public enum Etat_engin {Disponible, En_mission, En_panne};

    private int idEngin;
    private String nom;
    private Coordonnees position;
    private Etat_engin etat;


    public Engin(int idEngin, String nom, Coordonnees position, Etat_engin etat){
        this.idEngin = idEngin;
        this.nom = nom;
        this.position = position;
        this.etat = etat;
        
    }

    public void affecter() {
        if (this.etat == Etat_engin.En_panne) {
            throw new IllegalStateException("Impossible d'affecter l'engin " + idEngin + " : il est en panne.");
        }
        this.etat = Etat_engin.En_mission;
    }

    public void terminerMission(boolean panne) {
        if (panne) {
            this.etat = Etat_engin.En_panne;
        } else {
            this.etat = Etat_engin.Disponible;
        }
    }

    @Override
    public void deplacer(Coordonnees destination) {
        if (this.etat == Etat_engin.En_panne) {
            throw new IllegalStateException("\n L'engin est en panne, il est donc impossible de le déplacer.");
        }
        this.position = destination;
    }

    public int getIdEngin() { return idEngin; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public Coordonnees getPosition() { return position; }
    public void setPosition(Coordonnees position) { this.position = position; }
    public Etat_engin getEtat() { return etat; }
    public void setEtat(Etat_engin etat){ this.etat=etat;}
}