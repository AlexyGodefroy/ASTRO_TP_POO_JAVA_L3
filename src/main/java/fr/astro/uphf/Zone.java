package fr.astro.uphf;

import java.util.Random;

public class Zone {
    private static final int LARGEUR = 11;
    private static final int HAUTEUR = 11;
    

    public enum Terrain_zone { Plaine, Cratère, Falaise, Glace }
    public enum Echantillon { Roche, Glace, Poussière }

    private int idzone;
    private Coordonnees coordonnees; 
    private Terrain_zone typeterrain;
    private int interetscientifique;
    private Echantillon typeechantillon;
    private float vents;
    
    private boolean exploreeParRover = false;
    private boolean exploreeParDrone = false;
    
    // Système de points de la zone total 100%
    private boolean echantillonPreleve = false;      // 20%
    private boolean cartographieRealisee = false;   // 30%
    private boolean calculOperateurReussi = false;  // 50%

    public Zone(int idzone, Random random){
        this.idzone = idzone;
        this.coordonnees = new Coordonnees(LARGEUR, HAUTEUR, random);

        Terrain_zone[] terrains = Terrain_zone.values();
        this.typeterrain = terrains[random.nextInt(terrains.length)];

        this.interetscientifique = random.nextInt(11);
        this.vents = random.nextInt(1000);
        // Choix aléatoire de l'échantillon
        Echantillon[] echantillons = Echantillon.values();
        this.typeechantillon = echantillons[random.nextInt(echantillons.length)];
    }

    public int getPourcentageCompletion() {
        int total = 0;
        if (echantillonPreleve) total += 20;
        if (cartographieRealisee) total += 30;
        if (calculOperateurReussi) total += 50;
        return total;
    }

    public boolean estTerminee() {
        return getPourcentageCompletion() >= 50;
    }

    public boolean simulerCalculOperateur(Random random, Operateur operateur) {
        boolean reussi = random.nextDouble() < 0.9;
        if (reussi) {
            this.calculOperateurReussi = true;
        }
        return reussi;
    }

    public void prochaine_zone(Random random, Corps_celeste corpsCeleste, Operateur operateur){
        int prochaineId = corpsCeleste.donnerprochainezone();
        if (getPourcentageCompletion() == 50) {
            if (prochaineId == -1) {
                this.idzone = 0;
            } else {
                this.idzone = prochaineId;
            }
        }
    }
    
    // note a moi meme; la prochaine fois faire une fonction qui suppr de la liste la zone terminer et passe a la prochaine

    public int getIdzone() { return idzone; }
    public void setIdzone(int idzone) { this.idzone = idzone; }
    
    public Coordonnees getCoordonnees() { return coordonnees; }
    public void setCoordonnees(Coordonnees coordonnees) { this.coordonnees = coordonnees; }
    
    public Terrain_zone getTypeterrain() { return typeterrain; }
    public void setTypeterrain(Terrain_zone typeterrain) { this.typeterrain = typeterrain; }
    
    public int getInteretscientifique() { return interetscientifique; }
    public void setInteretscientifique(int interetscientifique) { this.interetscientifique = interetscientifique; }
    
    public Echantillon getTypeechantillon() { return typeechantillon; }
    public void setTypeechantillon(Echantillon typeechantillon) { this.typeechantillon = typeechantillon; }

    public boolean isExploreeParRover() { return exploreeParRover; }
    public void setExploreeParRover(boolean exploreeParRover) { 
        this.exploreeParRover = exploreeParRover;
        if (exploreeParRover) {
            this.echantillonPreleve = true; // 20% avec echantillon
        }
    }

    public void setVents(float vents) { this.vents = vents; }
    public float getVents() { return vents; }

    public boolean isExploreeParDrone() { return exploreeParDrone; }
    public void setExploreeParDrone(boolean exploreeParDrone) { 
        this.exploreeParDrone = exploreeParDrone;
        if (exploreeParDrone) {
            this.cartographieRealisee = true; // 30% avec carte
        }
    }

    public boolean isEchantillonPreleve() { return echantillonPreleve; }
    public void setEchantillonPreleve(boolean echantillonPreleve) { this.echantillonPreleve = echantillonPreleve; }

    public boolean isCartographieRealisee() { return cartographieRealisee; }
    public void setCartographieRealisee(boolean cartographieRealisee) { this.cartographieRealisee = cartographieRealisee; }

    public boolean isCalculOperateurReussi() { return calculOperateurReussi; }
    public void setCalculOperateurReussi(boolean calculOperateurReussi) { this.calculOperateurReussi = calculOperateurReussi; }
}