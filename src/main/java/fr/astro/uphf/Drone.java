package fr.astro.uphf;

public class Drone extends Engin implements Cartographe {

    public Drone(int idEngin, String nom, Coordonnees position, Etat_engin etat) {
        super(idEngin, nom, position, etat);
    }

    @Override
    public void cartographierZone(Zone zone) {
        if (!zone.isCartographieRealisee()) {
            zone.setCartographieRealisee(true);
            zone.setExploreeParDrone(true);
        }
    }

    public void cartographierZoneAvecAtmosphere(Zone zone, Corps_celeste corpsCeleste) {
        if (!corpsCeleste.getAtmosphere()) {
            throw new IllegalArgumentException("Interdit : Impossible d'utiliser un drone sur un corps céleste sans atmosphère (" + corpsCeleste.getNom() + ").");
        }
        
        if (!zone.isCartographieRealisee()) {
            zone.setCartographieRealisee(true);
            zone.setExploreeParDrone(true);
        }
    }
}