package br.com.dio.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class HibernateUtil {
    private static final EntityManagerFactory entityManagerFactory;

    static {
        try {
            entityManagerFactory = Persistence.createEntityManagerFactory("task-board-pu");
        } catch (Throwable ex) {
            System.err.println("Falha ao criar o EntityManagerFactory." + ex);
            throw new ExceptionInInitializerError(ex);
        }
    }

    public static void init() {}

    public static EntityManager getEntityManager() {
        return entityManagerFactory.createEntityManager();
    }

    public static void close() {
        if (entityManagerFactory != null) {
            entityManagerFactory.close();
        }
    }
}
