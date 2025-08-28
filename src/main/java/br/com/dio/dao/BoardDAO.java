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
                // Passo 1: Dentro da mesma transação, deleta manualmente os CardMovements
                // para quebrar o ciclo de dependência que causa o erro.
                for (ColumnEntity column : board.getColumns()) {
                    for (Card card : column.getCards()) {
                        em.createQuery("DELETE FROM CardMovement cm WHERE cm.card.id = :cardId")
                                .setParameter("cardId", card.getId())
                                .executeUpdate();
                    }
                }

                // Passo 2: Agora, remove o board. A exclusão em cascata cuidará de
                // colunas, cards e blocks sem conflitos.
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
