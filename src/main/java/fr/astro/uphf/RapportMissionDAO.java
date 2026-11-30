package fr.astro.uphf;

import jakarta.persistence.*;
import java.util.List;

/*
DAO (Data Access Object) des rapports de mission.
Regroupe les accès à la base de données pour l'entité RapportMission.
*/
public class RapportMissionDAO {

    // Fabrique d'EntityManager
    private EntityManagerFactory emf;

    /*
    Initialise la fabrique à partir de l'unité de persistance
    "astroPU" définie dans META-INF/persistence.xml.
    */
    public RapportMissionDAO() {
        emf = Persistence.createEntityManagerFactory("astroPU");
    }

    /*
    Enregistre un nouveau rapport de mission en base.
    */
    public void enregistrer(RapportMission rapport) {
        // Un EntityManager par opération
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(rapport);          // Marque l'objet pour insertion
            em.getTransaction().commit(); // Valide la transaction
        } catch (Exception e) {
            // Annule la transaction si elle est encore en cours
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            // Relance l'erreur en conservant sa cause d'origine
            throw new RuntimeException("Erreur lors de l'enregistrement du rapport de mission en base de données.", e);
        } finally {
            em.close(); // Toujours exécuté, avec ou sans erreur
        }
    }

    /*
    Récupère tous les rapports de mission.
    */
    public List<RapportMission> recupererTous() {
        EntityManager em = emf.createEntityManager();
        try {
            // Requête JPQL : porte sur l'entité Java et non directement sur la table
            return em.createQuery(
                "SELECT r FROM RapportMission r",
                RapportMission.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

    /*
    Récupère les rapports concernant un corps céleste donné.
    */
    public List<RapportMission> recupererParCorpsCeleste(String corpsCeleste) {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                "SELECT r FROM RapportMission r WHERE r.corpsCeleste = :corps",
                RapportMission.class
            )
            .setParameter("corps", corpsCeleste)
            .getResultList();
        } finally {
            em.close();
        }
    }

    public void fermer() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}