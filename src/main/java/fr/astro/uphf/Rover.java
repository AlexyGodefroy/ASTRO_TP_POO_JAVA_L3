package fr.astro.uphf;

public class Rover extends Engin implements Preleveur {

    public Rover(int idEngin, String nom, Coordonnees position, Etat_engin etat) {
        super(idEngin, nom, position, etat);
    }

    @Override
    public void preleverEchantillon(Zone zone) {
        if (!zone.isEchantillonPreleve()) {
            zone.setEchantillonPreleve(true);
            zone.setExploreeParRover(true);
        }
    }
}