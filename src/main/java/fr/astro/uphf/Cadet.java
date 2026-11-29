package fr.astro.uphf;

public class Cadet extends Personne{
    private Operateur tuteur;
    private int mission_reussies = 0;
    private boolean promu = false;

    public Cadet(String nom, String prenom, Genre genre, String tel, Operateur tuteur) {
        super(nom, prenom, genre, tel);
        this.tuteur = tuteur;
    }

    public Operateur get_tuteur(){return this.tuteur;}
    public void set_tuteur(Operateur tuteur){this.tuteur = tuteur;}
    public int getmission_reussies(){return mission_reussies;}

    public void ajouterunemissionreussis(Mission mission){ 
        if (mission.estMissionReussie()){
        mission_reussies ++;
        }
    }
    
    public Operateur cadetEnOp() {
        if (mission_reussies < 3 || tuteur == null || promu) {
            return null;
        }
        Operateur nouveau = new Operateur(getNom(), getPrenom(), getGenre(), getTel(),tuteur.getListeCompetences());
        this.promu = true;
        return nouveau;
    }
    
    public boolean isPromu() { return promu; }

    public void afficherCadet() {
        super.afficherPersonne();
        if (this.tuteur != null) {
            System.out.println("Nom du tuteur : " + this.tuteur.getNom());
            System.out.println("Prénom du tuteur : " + this.tuteur.getPrenom());
        }
        System.out.println("Missions réussies : " + mission_reussies);
        System.out.println("Promu : " + (promu ? "Oui" : "Non"));
    }
    
}