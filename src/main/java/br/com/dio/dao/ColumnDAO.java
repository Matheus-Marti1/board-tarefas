package br.com.dio.dao;

import br.com.dio.model.ColumnEntity;
import br.com.dio.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.Optional;

public class ColumnDAO {
    public void save(ColumnEntity column) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.persist(column);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public void update(ColumnEntity column) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.merge(column);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null && transaction.isActive()) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public Optional<ColumnEntity> findById(Long id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            ColumnEntity column = em.find(ColumnEntity.class, id);
            return Optional.ofNullable(column);
        } finally {
            em.close();
        }
    }
}
