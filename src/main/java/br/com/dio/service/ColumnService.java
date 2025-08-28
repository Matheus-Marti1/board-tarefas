package br.com.dio.service;

import br.com.dio.dao.BoardDAO;
import br.com.dio.dao.ColumnDAO;
import br.com.dio.model.Board;
import br.com.dio.model.ColumnEntity;
import br.com.dio.model.ColumnType;

import java.util.List;
import java.util.Optional;

public class ColumnService {
    private final BoardDAO boardDAO = new BoardDAO();
    private final ColumnDAO columnDAO = new ColumnDAO();

    public void addPendingColumn(Long boardId, String columnName) {
        Optional<Board> boardOpt = boardDAO.findById(boardId);
        if (boardOpt.isEmpty()) {
            System.out.println("Erro: Board com ID " + boardId + " não encontrado.");
            return;
        }

        Board board = boardOpt.get();
        List<ColumnEntity> columns = board.getColumns();

        Optional<ColumnEntity> finalColumnOpt = columns.stream()
                .filter(c -> c.getType() == ColumnType.FINAL)
                .findFirst();

        if (finalColumnOpt.isEmpty()) {
            System.out.println("Erro crítico: Coluna final não encontrada no board.");
            return;
        }
        int insertionIndex = finalColumnOpt.get().getColumnIndex();

        for (ColumnEntity colToShift : columns) {
            if (colToShift.getColumnIndex() >= insertionIndex) {
                colToShift.setColumnIndex(colToShift.getColumnIndex() + 1);
                columnDAO.update(colToShift);
            }
        }

        ColumnEntity newColumn = new ColumnEntity();
        newColumn.setName(columnName);
        newColumn.setBoard(board);
        newColumn.setType(ColumnType.PENDENTE);
        newColumn.setColumnIndex(insertionIndex);

        columnDAO.save(newColumn);

        System.out.println("Coluna '" + columnName + "' adicionada com sucesso!");
    }
}
