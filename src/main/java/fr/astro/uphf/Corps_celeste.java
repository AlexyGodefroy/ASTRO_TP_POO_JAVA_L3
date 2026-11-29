package fr.astro.uphf;

import java.util.*;

public class Corps_celeste {
    private String nom;
    private boolean atmosphere;

    private Map<Coordonnees, Zone> zones;

    public Corps_celeste(String nom, boolean atmosphere,Random random){
        this.nom = nom;
        this.atmosphere = atmosphere;
        this.zones = new TreeMap<>();
        int idCompteur = 1;


        int largeur = 5 + random.nextInt(4); 
        int hauteur = 5 + random.nextInt(4);
        for (int x = 0; x < largeur; x++) {
            for (int y = 0; y < hauteur; y++) {
                Coordonnees coord = new Coordonnees(x, y);
                Zone zone = new Zone(idCompteur++, random);
                zone.setCoordonnees(coord);
                this.zones.put(coord, zone);
            }
        }

    }

    public List<Zone> zonesdejaExplorees() {
        List<Zone> explorees = new ArrayList<>();
        for (Zone zone : zones.values()) {
            if (zone.estTerminee()) {
                explorees.add(zone);
            }
        }
        // trie fait avec compareTo
        explorees.sort(new Comparator<Zone>() {
            @Override
            public int compare(Zone z1, Zone z2) {
                
                int comparaisonInteret = Integer.compare(z2.getInteretscientifique(), z1.getInteretscientifique());
                if (comparaisonInteret != 0) {
                    return comparaisonInteret;
                }
                return z1.getCoordonnees().compareTo(z2.getCoordonnees());
            } 
        });

        return explorees;
    }

    // donne la prochaine zone avec du hasard
    public int donnerprochainezone() {
        if (zones.isEmpty()) {
            return -1;
        }
        List<Zone> listeZones = new ArrayList<>(zones.values());
        Zone zone = listeZones.get(new Random().nextInt(listeZones.size()));
        return zone.getIdzone();
    }

    public void setNom(String nom) { this.nom = nom; }
    public String getNom() { return nom; }
    public Map<Coordonnees, Zone> getZones() { return zones; }
    public void setAtmosphere(boolean atmosphere) { this.atmosphere = atmosphere; }
    public boolean getAtmosphere() { return atmosphere; }

}