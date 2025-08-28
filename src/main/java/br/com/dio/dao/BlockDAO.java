package br.com.dio.dao;

import br.com.dio.model.Block;
import br.com.dio.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.Optional;

public class BlockDAO {
    public void save(Block block) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.persist(block);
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

    public void update(Block block) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.merge(block);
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

    public Optional<Block> findById(Long id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            Block block = em.find(Block.class, id);
            return Optional.ofNullable(block);
        } finally {
            em.close();
        }
    }
}
