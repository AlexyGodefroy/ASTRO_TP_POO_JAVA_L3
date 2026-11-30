package fr.astro.uphf;

import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.Future;

import fr.astro.uphf.Engin.Etat_engin;

public class App {
    public static void main(String[] args) {
        System.out.println("[---DEMARRAGE DE LA SIMULATION ASTRO-UPHF---]");
        //donner la graine/seed
        Random random = new Random(42L);
        GestionnaireMissions gestionnaire = new GestionnaireMissions();

        // creation des perso
        Directeur_mission directeur = new Directeur_mission("Martin", "Thomas", Personne.Genre.Homme, "0601020304");

        Operateur op1 = new Operateur("Bernard", "Julie", Personne.Genre.Femme, "0611223344");
        Operateur op2 = new Operateur("Petit", "Nicolas", Personne.Genre.Homme, "0655667788");
        Operateur op3 = new Operateur("Leb", "Jeson", Personne.Genre.Homme, "0609489366");
        Operateur op4 = new Operateur("Lebien", "Ange", Personne.Genre.Homme, "0795990577");
        Operateur op5 = new Operateur("Lemal", "Raffaelo", Personne.Genre.Homme,"0676438290");
        Operateur op6 = new Operateur("Chevaleresse", "Janne", Personne.Genre.Femme, "0677889900");
        Operateur op7 = new Operateur("Nickel", "Amandine", Personne.Genre.Femme, "0765348723");
        Operateur op8 = new Operateur("Letrier", "Camille", Personne.Genre.Femme, "0756348709");


        Cadet cadet = new Cadet("Robert", "Camille", Personne.Genre.Femme, "0699887766", op1);
        Cadet cadet = new Cadet("Moileumich", "Patrick", Personne.Genre.Homme,"060976908709",op2);
        Cadet cadet = new Cadet("Kitat", "Katerine", Personne.Genre.Femme, "0987459834",op3);
        Cadet cadet = new Cadet("Latrie", "Logan", Personne.Genre.Homme, "0598458756",op4 );
        Cadet cadet = new Cadet("Revolver", "Henry", Personne.Genre.Homme, "0398540987", op5);
        gestionnaire.enregistrerOperateur(op1);
        gestionnaire.enregistrerOperateur(op2);
        gestionnaire.enregistrerOperateur(op3);
        gestionnaire.enregistrerOperateur(op4);
        gestionnaire.enregistrerOperateur(op5);
        gestionnaire.enregistrerOperateur(op6);
        gestionnaire.enregistrerOperateur(op7);
        gestionnaire.enregistrerOperateur(op8);


        // creation des engins
        Rover rover1 = new Rover(1, "LE TITAN COLOSSAL", new Coordonnees(0, 0), Engin.Etat_engin.Disponible);
        Rover rover2 = new Rover(3,"Ricardo", new Coordonnees(0, 0), Engin.Etat_engin.Disponible);
        Rover rover3 = new Rover(4, "Litun", new Coordonnees(0, 0), Engin.Etat_engin.Disponible);
        Rover rover4 = new Rover(5, "Ripide", new Coordonnees(0,0), Engin.Etat_engin.Disponible);
        Drone drone1 = new Drone(2, "Croquemou", new Coordonnees(0, 0), Engin.Etat_engin.Disponible);
        Drone drone2 = new Drone(6, "Levolant", new Coordonnees(0,0), Engin.Etat_engin.Disponible);
        Drone drone3 = new Drone(7, "Pertinant", new Coordonnees(0, 0), Engin.Etat_engin.Disponible);


        gestionnaire.enregistrerEngin(rover1);
        gestionnaire.enregistrerEngin(rover2);
        gestionnaire.enregistrerEngin(rover3);
        gestionnaire.enregistrerEngin(rover4);
        gestionnaire.enregistrerEngin(drone1);
        gestionnaire.enregistrerEngin(drone2);
        gestionnaire.enregistrerEngin(drone3);

        // creation corps célestes
        Corps_celeste mars = new Corps_celeste("Mars", true, random);
        Corps_celeste lune = new Corps_celeste("Lune", false, random);
        Corps_celeste aste1 = new Corps_celeste("Astérïde n°6783689", false, random);
        Corps_celeste aste2 = new Corps_celeste("Astérïde n°9874389", false, random);
        Corps_celeste aste3 = new Corps_celeste("Astérïde n°0383789", false, random);

        // creation et planif des missions
        Mission mission1 = new Mission(1, "Exploration Mars", 50000, new Date(), mars, directeur);
        mission1.ajouterOperateur(op1);
        mission1.ajouterEngin(rover1);
        mission1.ajouterEngin(drone1);
        mission1.ajouterCadet(cadet);

        gestionnaire.planifierMission(mission1);

        // affichage des missions
        System.out.println("\n[--- LISTE DE MISSIONS PLANIFIÉS ---]");
        for (Mission m : gestionnaire.listerMissionsPlanifiees()) {
            System.out.println("- " + m.getNom() + " (Budget : " + m.getBudget() + " euros)");
        }

        // lancement
        System.out.println("\n[--- LANCEMENT DES MISSIONS ---]");
        Future<RapportMission> future1 = gestionnaire.lancerProchaineMission();

        try {
            if (future1 != null) {
                future1.get(); //att la fin de mission et la persistence du rapport
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // affichage listings
        System.out.println("\n[--- LISTE DES MISSIONS TERMINÉS ---]");
        for (Mission m : gestionnaire.listerMissionsTermineesParBudgetDesc()) {
            System.out.println("- " + m.getNom() + " - Budget : " + m.getBudget() + " euros");
        }

        System.out.println("\n[--- ENGINS ET LEUR ÉTAT ---]");
        Map<Engin.Etat_engin, List<Engin>> enginsParEtat = gestionnaire.listerEnginsParEtat();
        for (Map.Entry<Engin.Etat_engin, List<Engin>> entry : enginsParEtat.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue().size() + " engin(s)");
            for (Engin e : entry.getValue()) {
                System.out.println("   -> " + e.getNom());
            }
        }

        System.out.println("\n[--- OPÉRATEURS DISPONIBLES ---]");
        for (Operateur op : gestionnaire.listerOperateursDisponibles()) {
            System.out.println("- " + op.getPrenom() + " " + op.getNom());
        }

        System.out.println("\n[--- OPÉRATEURS OCCUPÉS ---]");
        for (Operateur op : gestionnaire.listerOperateursOccupes()) {
            System.out.println("- " + op.getPrenom() + " " + op.getNom());
        }

        System.out.println("\n[--- ECHANTILLONS PAR TYPE POUR LA MISSION 1 ---]");
        Map<Zone.Echantillon, List<Zone>> echantillonsMap = gestionnaire.listerEchantillonsParType(mission1);
        for (Map.Entry<Zone.Echantillon, List<Zone>> entry : echantillonsMap.entrySet()) {
            System.out.println(entry.getKey() + " : " + entry.getValue().size() + " zone(s)");
        }

        System.out.println("\n[--- ZONES EXPLOREES SUR LE CORPS CÉLESTE (Mars) ---]");
        for (Zone z : mars.zonesdejaExplorees()) {
            System.out.println("Zone ID " + z.getIdzone() + " - Intérêt : " + z.getInteretscientifique() + " - Complétion : " + z.getPourcentageCompletion() + "%");
        }

        // affichage de rapport enregistre dans la base de données
        System.out.println("\n[--- RAPPORTS DE MISSION ENREGISTRES EN BASE DE DONNEES ---]");
        RapportMissionDAO dao = new RapportMissionDAO();
        List<RapportMission> rapports = dao.recupererTous();
        for (RapportMission r : rapports) {
            System.out.println("Rapport ID " + r.getId() + " - Mission : " + r.getNomMission() + " - Réussie : " + r.isReussite() + " - Corps : " + r.getCorpsCeleste());
        }
        dao.fermer();

        // arret du gestionnaire
        gestionnaire.arreterGestionnaire();
        System.out.println("\n[--- FIN DE LA SIMULATION ---]");
    }
}