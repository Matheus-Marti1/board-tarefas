package br.com.dio.service;

import br.com.dio.dao.CardMovementDAO;
import br.com.dio.model.Card;
import br.com.dio.model.CardMovement;
import br.com.dio.model.ColumnEntity;

public class CardMovementService {
    private final CardMovementDAO movementDAO = new CardMovementDAO();

    public void recordMovement(Card card, ColumnEntity fromColumn, ColumnEntity toColumn) {
        CardMovement movement = new CardMovement();
        movement.setCard(card);
        movement.setFromColumn(fromColumn);
        movement.setToColumn(toColumn);
        movement.setMoveTimestamp(java.time.LocalDateTime.now());
        movementDAO.save(movement);
    }
}
