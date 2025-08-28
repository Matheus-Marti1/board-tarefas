package br.com.dio.service;

import br.com.dio.dao.BlockDAO;
import br.com.dio.dao.BoardDAO;
import br.com.dio.dao.CardDAO;
import br.com.dio.model.*;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.Optional;

public class CardService {
    private final CardDAO cardDAO = new CardDAO();
    private final BoardDAO boardDAO = new BoardDAO();
    private final BlockDAO blockDAO = new BlockDAO();
    private final CardMovementService movementService = new CardMovementService();

    public void createCard(Long boardId, String title, String description) {
        Optional<Board> boardOptional = boardDAO.findById(boardId);
        if (boardOptional.isEmpty()) {
            System.out.println("Erro: Board com ID " + boardId + " não encontrado.");
            return;
        }

        Board board = boardOptional.get();
        Optional<ColumnEntity> initialColumnOpt = board.getColumns().stream()
                .filter(c -> c.getType() == ColumnType.INICIAL)
                .findFirst();

        if (initialColumnOpt.isEmpty()) {
            System.out.println("Erro: Coluna inicial não encontrada no board!");
            return;
        }

        ColumnEntity initialColumn = initialColumnOpt.get();

        Card card = new Card();
        card.setTitle(title);
        card.setDescription(description);
        card.setCreationDate(LocalDateTime.now());
        card.setCurrentColumn(initialColumnOpt.get());

        cardDAO.save(card);
        movementService.recordMovement(card, null, initialColumn);
        System.out.println("Card '" + title + "' criado com sucesso!");
    }

    public void moveCardToNextColumn(Long cardId) {
        Optional<Card> cardOptional = cardDAO.findById(cardId);
        if (cardOptional.isEmpty()) {
            System.out.println("Erro: Card com ID " + cardId + " não encontrado.");
            return;
        }

        Card card = cardOptional.get();
        if (card.isBlocked()) {
            System.out.println("Ação negada: O card '" + card.getTitle() + "' está bloqueado.");
            return;
        }

        ColumnEntity currentColumn = card.getCurrentColumn();
        if (currentColumn.getType() == ColumnType.FINAL || currentColumn.getType() == ColumnType.CANCELAMENTO) {
            System.out.println("Ação negada: O card já está em uma coluna final.");
            return;
        }

        Long boardId = currentColumn.getBoard().getId();
        Optional<Board> boardOptional = boardDAO.findById(boardId);

        if (boardOptional.isEmpty()) {
            System.out.println("Erro crítico: O board associado ao card não foi encontrado.");
            return;
        }
        Board board = boardOptional.get();
        Optional<ColumnEntity> nextColumnOpt = board.getColumns().stream()
                .filter(c -> c.getColumnIndex() > currentColumn.getColumnIndex())
                .min(Comparator.comparingInt(ColumnEntity::getColumnIndex));

        if (nextColumnOpt.isEmpty()) {
            System.out.println("Erro: Nenhuma próxima coluna encontrada. O card já está na última coluna do fluxo.");
            return;
        }

        ColumnEntity nextColumn = nextColumnOpt.get();

        card.setCurrentColumn(nextColumnOpt.get());
        cardDAO.update(card);
        movementService.recordMovement(card, currentColumn, nextColumn);
        System.out.println("Card '" + card.getTitle() + "' movido para a coluna '" + nextColumnOpt.get().getName() + "'.");
    }

    public void cancelCard(Long cardId) {
        Optional<Card> cardOptional = cardDAO.findById(cardId);
        if (cardOptional.isEmpty()) {
            System.out.println("Erro: Card com ID " + cardId + " não encontrado.");
            return;
        }

        Card card = cardOptional.get();

        if (card.isBlocked()) {
            System.out.println("Ação negada: O card '" + card.getTitle() + "' está bloqueado e não pode ser cancelado.");
            return;
        }
        ColumnEntity currentColumn = card.getCurrentColumn();

        if (currentColumn.getType() == ColumnType.FINAL) {
            System.out.println("Ação negada: Cards concluídos não podem ser cancelados.");
            return;
        }


        Long boardId = currentColumn.getBoard().getId();
        Optional<Board> boardOptional = boardDAO.findById(boardId);
        if (boardOptional.isEmpty()) {
            System.out.println("Erro crítico: O board associado ao card não foi encontrado.");
            return;
        }
        Board board = boardOptional.get();

        Optional<ColumnEntity> cancelColumnOpt = board.getColumns().stream()
                .filter(c -> c.getType() == ColumnType.CANCELAMENTO)
                .findFirst();

        if (cancelColumnOpt.isEmpty()) {
            System.out.println("Erro: Coluna de cancelamento não encontrada no board!");
            return;
        }

        ColumnEntity cancelColumn = cancelColumnOpt.get();

        card.setCurrentColumn(cancelColumnOpt.get());
        cardDAO.update(card);
        movementService.recordMovement(card, currentColumn, cancelColumn);
        System.out.println("Card '" + card.getTitle() + "' movido para a coluna de cancelamento.");
    }

    public void blockCard(Long cardId, String reason) {
        Optional<Card> cardOptional = cardDAO.findById(cardId);
        if (cardOptional.isEmpty()) {
            System.out.println("Erro: Card com ID " + cardId + " não encontrado.");
            return;
        }

        Card card = cardOptional.get();

        ColumnEntity currentColumn = card.getCurrentColumn();
        if (currentColumn.getType() == ColumnType.FINAL || currentColumn.getType() == ColumnType.CANCELAMENTO) {
            System.out.println("Ação negada: Cards em colunas finais não podem ser bloqueados.");
            return;
        }


        if (card.isBlocked()) {
            System.out.println("Ação negada: O card já está bloqueado.");
            return;
        }

        Block block = new Block();
        block.setBlockReason(reason);
        block.setBlockTimestamp(LocalDateTime.now());
        block.setCard(card);

        card.getBlocks().add(block);
        cardDAO.update(card);
        System.out.println("Card '" + card.getTitle() + "' bloqueado. Motivo: " + reason);
    }

    public void unblockCard(Long cardId, String reason) {
        Optional<Card> cardOptional = cardDAO.findById(cardId);
        if (cardOptional.isEmpty()) {
            System.out.println("Erro: Card com ID " + cardId + " não encontrado.");
            return;
        }

        Card card = cardOptional.get();
        Optional<Block> activeBlockOpt = card.getBlocks().stream()
                .filter(b -> b.getUnblockTimestamp() == null)
                .findFirst();

        if (activeBlockOpt.isEmpty()) {
            System.out.println("Ação negada: O card não está bloqueado.");
            return;
        }

        Block activeBlock = activeBlockOpt.get();
        activeBlock.setUnblockReason(reason);
        activeBlock.setUnblockTimestamp(LocalDateTime.now());

        blockDAO.update(activeBlock);
        System.out.println("Card '" + card.getTitle() + "' desbloqueado. Motivo: " + reason);
    }
}
