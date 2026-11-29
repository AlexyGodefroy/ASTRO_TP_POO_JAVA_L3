package fr.astro.uphf;

import jakarta.persistence.*;
import java.util.List;

public class RapportMissionDAO {

    private EntityManagerFactory emf;

    public RapportMissionDAO() {
        emf = Persistence.createEntityManagerFactory("astroPU");
    }

    public void enregistrer(RapportMission rapport) {
        EntityManager em = emf.createEntityManager();
        try {
            em.getTransaction().begin();
            em.persist(rapport);
            em.getTransaction().commit();
        } catch (Exception e) {
            if (em.getTransaction().isActive()) {
                em.getTransaction().rollback();
            }
            throw new RuntimeException("Erreur lors de l'enregistrement du rapport de mission en base de données.", e);
        } finally {
            em.close();
        }
    }

    public List<RapportMission> recupererTous() {
        EntityManager em = emf.createEntityManager();
        try {
            return em.createQuery(
                "SELECT r FROM RapportMission r",
                RapportMission.class
            ).getResultList();
        } finally {
            em.close();
        }
    }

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