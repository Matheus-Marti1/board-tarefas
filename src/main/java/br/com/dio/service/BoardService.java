package br.com.dio.service;

import br.com.dio.dao.BoardDAO;
import br.com.dio.dao.CardMovementDAO;
import br.com.dio.model.Board;
import br.com.dio.model.ColumnEntity;
import br.com.dio.model.ColumnType;

import java.util.List;
import java.util.Optional;

public class BoardService {
    private final BoardDAO boardDAO = new BoardDAO();
    private final CardMovementDAO movementDAO = new CardMovementDAO();

    public void createNewBoard(String boardName) {
        if (boardName == null || boardName.trim().isEmpty()) {
            System.out.println("O nome do board não pode ser vazio.");
            return;
        }

        Board board = new Board();
        board.setName(boardName);

        ColumnEntity initialColumn = new ColumnEntity();
        initialColumn.setName("A Fazer");
        initialColumn.setColumnIndex(0);
        initialColumn.setType(ColumnType.INICIAL);
        initialColumn.setBoard(board);

        ColumnEntity finalColumn = new ColumnEntity();
        finalColumn.setName("Concluído");
        finalColumn.setColumnIndex(1);
        finalColumn.setType(ColumnType.FINAL);
        finalColumn.setBoard(board);

        ColumnEntity canceledColumn = new ColumnEntity();
        canceledColumn.setName("Cancelado");
        canceledColumn.setColumnIndex(2);
        canceledColumn.setType(ColumnType.CANCELAMENTO);
        canceledColumn.setBoard(board);

        board.getColumns().add(initialColumn);
        board.getColumns().add(finalColumn);
        board.getColumns().add(canceledColumn);

        boardDAO.save(board);

        System.out.println("Board '" + boardName + "' criado com sucesso!");
    }

    public List<Board> getAllBoards() {
        return boardDAO.findAll();
    }

    public Optional<Board> getBoardById(Long id) {
        return boardDAO.findById(id);
    }

    public void deleteBoard(Long id) {
        if (boardDAO.findById(id).isPresent()) {
            boardDAO.deleteById(id);
            System.out.println("Board com ID " + id + " deletado com sucesso.");
        } else {
            System.out.println("Erro: Board com ID " + id + " não encontrado.");
        }
    }
}
