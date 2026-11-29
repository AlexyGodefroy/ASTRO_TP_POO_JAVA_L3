package fr.astro.uphf;

import java.util.*;
import java.util.concurrent.*;

public class GestionnaireMissions {

    private final PriorityQueue<Mission> missionsPlanifiees;
    private final List<Mission> missionsTerminees = Collections.synchronizedList(new ArrayList<>());
    private final Set<Engin> tousLesEngins = ConcurrentHashMap.newKeySet();
    private final Set<Operateur> tousLesOperateurs = ConcurrentHashMap.newKeySet();
    
    private final Semaphore semaphoreMissions;
    
    // Pool de threads pour exécuter les simulations en arrière-plan et c'est ce qui permet de reutilise le thread a la fin d'une mission 
    private final ExecutorService executorService;
    
    private static final long TEMPS_PAR_ZONE_MS = 50; 
    private static final Random RANDOM = new Random();

    private final RapportMissionDAO rapportDAO;

    public GestionnaireMissions() {
        this.missionsPlanifiees = new PriorityQueue<>(Comparator.comparing(Mission::getDateLancement));
        this.semaphoreMissions = new Semaphore(3, true);
        this.executorService = Executors.newCachedThreadPool();
        this.rapportDAO = new RapportMissionDAO();
    }

    public void enregistrerEngin(Engin engin) {
        if (engin != null) tousLesEngins.add(engin);
    }

    public void enregistrerOperateur(Operateur operateur) {
        if (operateur != null) tousLesOperateurs.add(operateur);
    }

    //ajoute une mission
    public void planifierMission(Mission mission) {
        if (mission != null && mission.getStatutMission() == Mission.StatutMission.PLANIFIEE) {
            missionsPlanifiees.offer(mission);
        }
    }

    //listings
    public List<Mission> listerMissionsPlanifiees() {
        List<Mission> liste = new ArrayList<>(missionsPlanifiees);
        liste.sort(Comparator.comparing(Mission::getDateLancement));
        return liste;
    }

    // missions terminer de la plus chere a la moins chere
    public List<Mission> listerMissionsTermineesParBudgetDesc() {
        List<Mission> liste = new ArrayList<>(missionsTerminees);
        liste.sort((m1, m2) -> Integer.compare(m2.getBudget(), m1.getBudget()));
        return liste;
    }

    // engins par état avec enumMap
    public Map<Engin.Etat_engin, List<Engin>> listerEnginsParEtat() {
        Map<Engin.Etat_engin, List<Engin>> map = new EnumMap<>(Engin.Etat_engin.class);
        for (Engin.Etat_engin etat : Engin.Etat_engin.values()) {
            map.put(etat, new ArrayList<>());
        }
        for (Engin engin : tousLesEngins) {
            map.get(engin.getEtat()).add(engin);
        }
        return map;
    }

    // opérateurs dispo
    public List<Operateur> listerOperateursDisponibles() {
        List<Operateur> liste = new ArrayList<>();
        for (Operateur op : tousLesOperateurs) {
            if (!op.isEnMission()) {
                liste.add(op);
            }
        }
        return liste;
    }

    // opérateurs pas dispo
    public List<Operateur> listerOperateursOccupes() {
        List<Operateur> liste = new ArrayList<>();
        for (Operateur op : tousLesOperateurs) {
            if (op.isEnMission()) {
                liste.add(op);
            }
        }
        return liste;
    }

    // echantillons
    public Map<Zone.Echantillon, List<Zone>> listerEchantillonsParType(Mission mission) {
        Map<Zone.Echantillon, List<Zone>> map = new EnumMap<>(Zone.Echantillon.class);
        for (Zone.Echantillon ech : Zone.Echantillon.values()) {
            map.put(ech, new ArrayList<>());
        }
        if (mission != null && mission.getZonesObjectifs() != null) {
            for (Zone zone : mission.getZonesObjectifs()) {
                if (zone.isEchantillonPreleve() && zone.getTypeechantillon() != null) {
                    map.get(zone.getTypeechantillon()).add(zone);
                }
            }
        }
        return map;
    }

    //lance la prochaine mission
    public Future<RapportMission> lancerProchaineMission() {
        Mission mission = missionsPlanifiees.poll();
        if (mission == null) {
            return null;
        }
        return executorService.submit(() -> {
            boolean aquis = false;
            try {
                semaphoreMissions.acquire();
                aquis = true;

                // expliquer dans la class mission
                mission.demarrage();
                
                // associe le directeur a la mission
                if (mission.getDirecteurMission() != null) {
                    mission.getDirecteurMission().ajouterunemission(mission);
                }

                System.out.println("\n Démarrage de la mission : " + mission.getNom());

                int nbZones = mission.getZonesObjectifs().size();
                int nbEngins = Math.max(1, mission.getEngins().size());
                long dureeSimulationMs = (long) ((nbZones * TEMPS_PAR_ZONE_MS) / nbEngins);
                
                // Pour faire travailler les engin mouhahaha ( en vraie on a pas besoin de le mettre)
                Thread.sleep(Math.max(100, dureeSimulationMs));

                int zonesExploreesCount = 0;
                int echantillonsCount = 0;
                double interetTotal = 0;

                for (Zone zone : new ArrayList<>(mission.getZonesObjectifs())) {
                    if (RANDOM.nextDouble() < 0.7) {
                        zone.setCartographieRealisee(true);
                        zone.setEchantillonPreleve(true);
                        zonesExploreesCount++;
                        echantillonsCount++;
                        interetTotal += zone.getInteretscientifique();
                    }
                }
                
                mission.actualiserEtNettoyerZonesMission();

                //mettre un peu de malchance (on retrouve la fonction dans mission)
                boolean panneGenerale = false;
                for (Engin engin : mission.getEngins()) {
                    if (RANDOM.nextDouble() < 0.10) {
                        panneGenerale = true;
                        break;
                    }
                }

                if (panneGenerale) {
                    mission.terminerAvecPanne();
                } else {
                    mission.terminer();
                }

                missionsTerminees.add(mission);

                boolean reussite = mission.estMissionReussie();

                // création et persistancepour le Rapport de Mission
                RapportMission rapport = new RapportMission(
                    mission.getNom(),
                    new Date(),
                    mission.getCorpsCeleste() != null ? mission.getCorpsCeleste().getNom() : "Inconnu",
                    zonesExploreesCount,
                    echantillonsCount,
                    interetTotal,
                    reussite,
                    mission.getBudget()
                );

                rapportDAO.enregistrer(rapport);
                System.out.println("\n Fin de la mission : " + mission.getNom() + " - Réussie : " + reussite);

                return rapport;

            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("La simulation de la mission a été interrompue.", e);
            } finally {
                if (aquis) {
                    semaphoreMissions.release();
                }
            }
        });
    }

    public void arreterGestionnaire(){
        executorService.shutdown();

        try {
            if (!executorService.awaitTermination(800, TimeUnit.MILLISECONDS)) {
                executorService.shutdownNow();
            }
        } catch (InterruptedException e) {
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }

        rapportDAO.fermer();
    }
}