package gestion_stock.utils;

import javax.persistence.*;

public class PersistenceManager {
    private static EntityManagerFactory emf;
    
    static {
        try {
            emf = Persistence.createEntityManagerFactory("gestion_StockPU");
        } catch (Exception e) {
            System.err.println("Erreur lors de l'initialisation de JPA: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    public static EntityManager getEntityManager() {
        return emf.createEntityManager();
    }
    
    // AJOUTEZ CETTE MÉTHODE - elle manquait
    public static void closeEntityManager(EntityManager em) {
        if (em != null && em.isOpen()) {
            em.close();
        }
    }
    
    // Ou cette version si vous préférez
    public static void close() {
        if (emf != null && emf.isOpen()) {
            emf.close();
        }
    }
}