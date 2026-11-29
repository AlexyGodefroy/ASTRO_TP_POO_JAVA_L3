package fr.astro.uphf;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class Mission {
    public enum StatutMission { PLANIFIEE, EN_COURS, TERMINEE }

    private int idMission;
    private String nom;
    private int budget;
    private Date dateLancement;
    private StatutMission statutMission;
    private Corps_celeste corpsCeleste;

    //Les participants de la mission mdr
    private Directeur_mission directeur_mission;
    private List<Operateur> operateurs;
    private List<Engin> engins;
    private List<Cadet> cadets;
    
    // Liste des zones qui sont les objectifs de la mission
    private List<Zone> zonesObjectifs;
    private int nombreTotalZonesInitial;

    public Mission(int idMission, String nom, int budget, Date dateLancement, Corps_celeste corpsCeleste,Directeur_mission directeur_mission) {
        this.idMission = idMission;
        this.nom = nom;
        this.budget = budget;
        this.dateLancement = dateLancement;
        this.statutMission = StatutMission.PLANIFIEE;
        this.corpsCeleste = corpsCeleste;
        this.directeur_mission = directeur_mission;

        this.operateurs = new ArrayList<>();
        this.engins = new ArrayList<>();
        this.cadets = new ArrayList<>();
        this.zonesObjectifs = new ArrayList<>();

        this.zonesObjectifs = new ArrayList<>();
        
        if (corpsCeleste != null && corpsCeleste.getZones() != null) {
            this.zonesObjectifs.addAll(corpsCeleste.getZones().values());
        }
        this.nombreTotalZonesInitial = this.zonesObjectifs.size();
    }

    public void demarrage() {
        if (this.directeur_mission == null) {
            throw new IllegalStateException("Impossible de démarrer la mission : aucun directeur.");
        }
        if (this.engins.isEmpty() || this.operateurs.isEmpty()) {
            throw new IllegalStateException("Impossible de démarrer la mission : nous avons besoin d'au moins un opérateur et un engin.");
        }
        if (this.corpsCeleste != null && !this.corpsCeleste.getAtmosphere()) {
            for (Engin engin : this.engins) {
                if (engin instanceof Drone) {
                    throw new IllegalStateException("Règle non respectée : impossible d'envoyer un drone sur un corps céleste sans atmosphère.");
                }
            }
        }
        for (Engin engin : this.engins) {
            if (engin.getEtat() == Engin.Etat_engin.En_panne || engin.getEtat() == Engin.Etat_engin.En_mission) {
                throw new IllegalStateException("Impossible de démarrer : l'engin " + engin.getNom() + " est en panne.");
            }
        }
        for (Operateur operateur : this.operateurs) {
            if (operateur.isEnMission()) {
                throw new IllegalStateException("Impossible de démarrer : l'opérateur " + operateur.getNom() + " est déjà en mission.");
            }
        }

        this.statutMission = StatutMission.EN_COURS;
        for (Engin engin : this.engins) {
            engin.affecter();
        }
        for (Operateur operateur : this.operateurs) {
            operateur.affecterMission();
        }
    }

    // Fin de mission normal
    public void terminer() {
        this.statutMission = StatutMission.TERMINEE;
        this.directeur_mission.decrementerMissionsGerees();

        boolean reussie = estMissionReussie();
        if (reussie) {
            this.directeur_mission.calculer_budget(this);
            for (Cadet cadet : this.cadets) {
                cadet.ajouterunemissionreussis(this);
            }
        }

        for (Engin engin : this.engins) {
            engin.terminerMission(false);
        }
        for (Operateur operateur : this.operateurs) {
            operateur.libererMission();
        }
    }

    // Fin de mission avec pannes
    public void terminerAvecPanne() {
        this.statutMission = StatutMission.TERMINEE;
        this.directeur_mission.decrementerMissionsGerees();

        boolean reussie = estMissionReussie();
        if (reussie) {
            this.directeur_mission.calculer_budget(this);
            for (Cadet cadet : this.cadets) {
                cadet.ajouterunemissionreussis(this);
            }
        }

        for (Engin engin : this.engins) {
            engin.terminerMission(true);
        }
        for (Operateur operateur : this.operateurs) {
            operateur.libererMission();
        }
    }

    // vérifi les zones et suppr de la liste ceux qui ont atteint 50% ou plus
    public void actualiserEtNettoyerZonesMission() {
        List<Zone> zonesASupprimer = new ArrayList<>();
        for (Zone zone : zonesObjectifs) {
            if (zone.estTerminee()) {
                zonesASupprimer.add(zone);
            }
        }
        zonesObjectifs.removeAll(zonesASupprimer);
    }

    // mission réussi si 70% des zones sont terminé
    public boolean estMissionReussie() {
        if (nombreTotalZonesInitial == 0) return false;
        int zonesTermineesCount = nombreTotalZonesInitial - zonesObjectifs.size();
        double ratio = (double) zonesTermineesCount / nombreTotalZonesInitial;
        return ratio >= 0.7;
    }

    public void ajouterOperateur(Operateur operateur) {
        if (operateur != null && !this.operateurs.contains(operateur)) {
            this.operateurs.add(operateur);
        }
    }

    public void ajouterEngin(Engin engin) {
        if (engin != null && !this.engins.contains(engin)) {
            this.engins.add(engin);
        }
    }

    public void ajouterCadet(Cadet cadet) {
        if (cadet != null && !this.cadets.contains(cadet)) {
            this.cadets.add(cadet);
        }
    }

    // Getters et Setters
    public int getIdMission() { return idMission; }
    public void setIdMission(int idMission) { this.idMission = idMission; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public int getBudget() { return budget; }
    public void setBudget(int budget) { this.budget = budget; }
    public Date getDateLancement() { return dateLancement; }
    public void setDateLancement(Date dateLancement) { this.dateLancement = dateLancement; }
    public StatutMission getStatutMission() { return statutMission; }
    public void setStatutMission(StatutMission statutMission) { this.statutMission = statutMission; }
    public Corps_celeste getCorpsCeleste() { return corpsCeleste; }
    public void setCorpsCeleste(Corps_celeste corpsCeleste) { this.corpsCeleste = corpsCeleste; }
    public Directeur_mission getDirecteurMission() { return directeur_mission; }
    public void setDirecteurMission(Directeur_mission directeurMission) { this.directeur_mission = directeurMission; }

    public List<Operateur> getOperateurs() { return operateurs; }
    public List<Engin> getEngins() { return engins; }
    public List<Cadet> getCadets() { return cadets; }
    public List<Zone> getZonesObjectifs() { return zonesObjectifs; }
}