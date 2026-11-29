package fr.astro.uphf;

import java.util.EnumSet;
import java.util.Random;
import java.util.Set;

public class Operateur extends Personne {

    public enum Competences {Pilotage_rover, Pilotage_drone, Geologie, Telecommunication, Energie};

    private static int prochainId = 1;
    private int idOperateur;
    private Set<Competences> listeCompetences;
    private boolean enMission = false;

    private static final Random hasard = new Random();

    public Operateur(String nom, String prenom, Genre genre, String tel) {
        super(nom, prenom, genre, tel);

        this.idOperateur = prochainId++;
        this.listeCompetences = EnumSet.noneOf(Competences.class);

        // choisir aléa entre 1 et 3 compétences
        int nombreCompetences = hasard.nextInt(3) + 1;

        // ajouter sans doublons avec set
        while (listeCompetences.size() < nombreCompetences) {
            Competences competenceAleatoire =
                Competences.values()[hasard.nextInt(Competences.values().length)];

            listeCompetences.add(competenceAleatoire);
        }
    }

    public Operateur(String nom, String prenom, Genre genre, String tel, Set<Competences> competencesInitiales) {
        super(nom, prenom, genre, tel);
        this.idOperateur = prochainId++;
        this.listeCompetences = (competencesInitiales != null) ? EnumSet.copyOf(competencesInitiales) : EnumSet.noneOf(Competences.class);
    }
    

    public void affecterMission() {
        if (enMission) {
            throw new IllegalStateException("L'opérateur est déjà sur une mission.");
        }
        this.enMission = true;
    }

    public void libererMission() {
        this.enMission = false;
    }

    public int getIdOperateur() {
        return idOperateur;
    }

    public Set<Competences> getListeCompetences() {
        return EnumSet.copyOf(listeCompetences);
    }

    public boolean isEnMission() {
        return enMission;
    }

    public void afficherOperateur() {
        super.afficherPersonne();
        System.out.println("\n Id Opérateur : " + this.idOperateur);
        System.out.println("\n Compétences : " + this.listeCompetences);
        System.out.println("\n En mission : " + (enMission ? "Oui" : "Non"));
    }
}
