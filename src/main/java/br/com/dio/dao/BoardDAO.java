package br.com.dio.dao;

import br.com.dio.model.Board;
import br.com.dio.model.Card;
import br.com.dio.model.ColumnEntity;
import br.com.dio.util.HibernateUtil;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.util.List;
import java.util.Optional;

public class BoardDAO {
    public void save(Board board) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();
            em.persist(board);
            transaction.commit();
        } catch (Exception e) {
            if (transaction != null) {
                transaction.rollback();
            }
            e.printStackTrace();
        } finally {
            em.close();
        }
    }

    public Optional<Board> findById(Long id) {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            Board board = em.find(Board.class, id);
            return Optional.ofNullable(board);
        } finally {
            em.close();
        }
    }

    public List<Board> findAll() {
        EntityManager em = HibernateUtil.getEntityManager();
        try {
            return em.createQuery("FROM Board", Board.class).getResultList();
        } finally {
            em.close();
        }
    }

    public void deleteById(Long boardId) {
        EntityManager em = HibernateUtil.getEntityManager();
        EntityTransaction transaction = null;
        try {
            transaction = em.getTransaction();
            transaction.begin();

            Board board = em.find(Board.class, boardId);
            if (board != null) {
                for (ColumnEntity column : board.getColumns()) {
                    List<Card> cardsToRemove = new java.util.ArrayList<>(column.getCards());
                    for (Card card : cardsToRemove) {
                        card.getMovements().clear();
                        card.getBlocks().clear();
                        em.remove(card);
                    }
                }
                em.remove(board);
            }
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
}
