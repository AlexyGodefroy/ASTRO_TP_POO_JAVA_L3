package fr.astro.uphf;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Date;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

public class AstroTest {

    private Directeur_mission directeur;
    private Operateur operateur;
    private Corps_celeste lune;
    private Corps_celeste mars;
    private Random random;

    @BeforeEach
    public void setUp() {//simu avec une graine/seed fixe
        random = new Random(42L);
        directeur = new Directeur_mission("Monmuraille", "Jean", Personne.Genre.Homme, "0894837694");
        operateur = new Operateur("Millitant", "Frederica", Personne.Genre.Femme, "0694753869");
        lune = new Corps_celeste("Lune", false, random);
        mars = new Corps_celeste("Mars", true, random);
    }

    @Test
    public void testDroneSurLuneException() {
        //pas d'atmosphère = pas de drone
        Drone drone = new Drone(1, "DroneSurLune", new Coordonnees(0, 0), Engin.Etat_engin.Disponible);
        Mission mission = new Mission(1, "Mission Lune", 10000, new Date(), lune, directeur);
        mission.ajouterOperateur(operateur);
        mission.ajouterEngin(drone);

        assertThrows(IllegalStateException.class, () -> {
            mission.demarrage();
        });
    }

    @ParameterizedTest
    @CsvSource({
        "0.0, false",
        "0.5, false",
        "0.7, true",
        "1.0, true"
    })
    public void testRegleSoixanteDixPourCent(double ratioTerminees, boolean resultatAttendu) {
        Mission mission = new Mission(2, "Mission Test 70%", 5000, new Date(), mars, directeur);
        int totalInitial = mission.getZonesObjectifs().size();
        int zonesTerminees = (int) Math.ceil(totalInitial * ratioTerminees);
        
        //retire le nombre de zones 
        for (int i = 0; i < zonesTerminees && !mission.getZonesObjectifs().isEmpty(); i++) {
            mission.getZonesObjectifs().remove(0);
        }

        assertEquals(resultatAttendu, mission.estMissionReussie());
    }

    @Test
    public void testPromotionCadet() {
        // promo
        Cadet cadet = new Cadet("Monmuraille", "Paul", Personne.Genre.Homme, "0634763409", operateur);
        Mission missionBidon = new Mission(3, "Mission Test", 1000, new Date(), mars, directeur);

        assertNull(cadet.cadetEnOp());
        assertFalse(cadet.isPromu());

        // Validation de la réussite de la mission (retrait de 70% des zones objectifs)
        int totalZones = missionBidon.getZonesObjectifs().size();
        int zonesARetirer = (int) Math.ceil(totalZones * 0.7);
        for (int i = 0; i < zonesARetirer; i++) {
            missionBidon.getZonesObjectifs().remove(0);
        }

        for (int i = 0; i < 3; i++) {
            cadet.ajouterunemissionreussis(missionBidon);
        }

        assertEquals(3, cadet.getmission_reussies());

        // tentative de promo
        Operateur nouveauOp = cadet.cadetEnOp();
        assertNotNull(nouveauOp);
        assertTrue(cadet.isPromu());
        assertEquals(operateur.getListeCompetences(), nouveauOp.getListeCompetences());
    }

    @Test
    public void testSimulationReproductibleGraineFixe() {
        // verifi les deux corp celestes creer avec la meme graine
        Random r1 = new Random(123);
        Random r2 = new Random(123);

        Corps_celeste c1 = new Corps_celeste("Laptope", true, r1);
        Corps_celeste c2 = new Corps_celeste("Laptope", true, r2);

        assertEquals(c1.getZones().size(), c2.getZones().size());
    }
}