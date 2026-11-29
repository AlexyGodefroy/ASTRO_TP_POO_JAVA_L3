package fr.astro.uphf;

public class Directeur_mission extends Personne{
    private static int prochainId = 1;
    private int idDirecteur;
    private int mission_en_cours = 0;
    private float budget_mission = 0;

    public Directeur_mission(String nom, String prenom, Genre genre, String tel) {
        super(nom, prenom, genre, tel);
        this.idDirecteur = prochainId();
    }

    public static int prochainId(){return prochainId ++;}
    
    public void ajouterunemission(Mission mission){ 
        this.mission_en_cours ++;
    }
    public void decrementerMissionsGerees() {
        if (this.mission_en_cours > 0) {
            this.mission_en_cours--;
        }
    }


    public void calculer_budget(Mission mission){
        if (mission != null && mission.estMissionReussie()) {
            this.budget_mission = this.budget_mission + mission.getBudget();
        }
    }

    

    public int getidDirecteur(){return idDirecteur;}
    public int getmission_reussies(){return mission_en_cours;}
    public float getbudget_total_mission(){return budget_mission;}

    public void afficherDirecteur_mission(){
        super.afficherPersonne();
        System.out.println("\n L'immatricule du directeur est : " + getidDirecteur());
        System.out.println("\n Reussite de mission : " + getmission_reussies() + " euros.");
        System.out.println("\n Budget de mission réussies : " + getbudget_total_mission());
    }
}