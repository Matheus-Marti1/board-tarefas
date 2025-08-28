package br.com.dio.service;

import br.com.dio.dao.BoardDAO;
import br.com.dio.model.*;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class ReportService {
    private final BoardDAO boardDAO = new BoardDAO();

    public void generateCompletionTimeReport(Long boardId) {
        Optional<Board> boardOptional = boardDAO.findById(boardId);
        if (boardOptional.isEmpty()) {
            System.out.println("Erro: Board com ID " + boardId + " não encontrado.");
            return;
        }

        Board board = boardOptional.get();
        System.out.println("\n--- RELATÓRIO DE TEMPO DE CONCLUSÃO PARA O BOARD: " + board.getName() + " ---");

        Optional<ColumnEntity> finalColumnOpt = board.getColumns().stream()
                .filter(c -> c.getType() == ColumnType.FINAL)
                .findFirst();

        if (finalColumnOpt.isEmpty() || finalColumnOpt.get().getCards().isEmpty()) {
            System.out.println("Nenhum card concluído encontrado neste board.");
            return;
        }

        List<Card> completedCards = finalColumnOpt.get().getCards();

        for (Card card : completedCards) {
            System.out.println("\n--------------------------------------------------");
            System.out.println("Card: '" + card.getTitle() + "' (ID: " + card.getId() + ")");

            List<CardMovement> movements = card.getMovements();
            movements.sort(Comparator.comparing(CardMovement::getMoveTimestamp));

            if (movements.isEmpty()) {
                System.out.println("  - Histórico de movimentação insuficiente para calcular o tempo.");
                continue;
            }

            LocalDateTime startTime = movements.get(0).getMoveTimestamp();
            LocalDateTime endTime = movements.get(movements.size() - 1).getMoveTimestamp();
            Duration totalDuration = Duration.between(startTime, endTime);
            System.out.println("  - Tempo Total para Conclusão: " + formatDuration(totalDuration));

            System.out.println("  - Tempo em cada etapa:");
            for (int i = 0; i < movements.size() - 1; i++) {
                CardMovement currentMove = movements.get(i);
                CardMovement nextMove = movements.get(i + 1);

                Duration stepDuration = Duration.between(currentMove.getMoveTimestamp(), nextMove.getMoveTimestamp());
                String columnName = currentMove.getToColumn().getName();
                System.out.println("    - Coluna '" + columnName + "': " + formatDuration(stepDuration));
            }
        }
        System.out.println("--------------------------------------------------");
    }

    public void generateBlockReport(Long boardId) {
        Optional<Board> boardOptional = boardDAO.findById(boardId);
        if (boardOptional.isEmpty()) {
            System.out.println("Erro: Board com ID " + boardId + " não encontrado.");
            return;
        }

        Board board = boardOptional.get();
        System.out.println("\n--- RELATÓRIO DE BLOQUEIOS PARA O BOARD: " + board.getName() + " ---");

        boolean hasBlocks = false;
        for (ColumnEntity column : board.getColumns()) {
            for (Card card : column.getCards()) {
                if (!card.getBlocks().isEmpty()) {
                    hasBlocks = true;
                    System.out.println("\n--------------------------------------------------");
                    System.out.println("Card: '" + card.getTitle() + "' (ID: " + card.getId() + ")");

                    for (Block block : card.getBlocks()) {
                        System.out.println("  - Bloqueado em: " + block.getBlockTimestamp().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                        System.out.println("    Motivo: " + block.getBlockReason());

                        if (block.getUnblockTimestamp() != null) {
                            System.out.println("  - Desbloqueado em: " + block.getUnblockTimestamp().format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
                            System.out.println("    Motivo: " + block.getUnblockReason());
                            Duration blockDuration = Duration.between(block.getBlockTimestamp(), block.getUnblockTimestamp());
                            System.out.println("    Tempo Bloqueado: " + formatDuration(blockDuration));
                        } else {
                            System.out.println("    Status: Atualmente bloqueado.");
                        }
                    }
                }
            }
        }

        if (!hasBlocks) {
            System.out.println("Nenhum registro de bloqueio encontrado neste board.");
        }
        System.out.println("--------------------------------------------------");
    }

    private String formatDuration(Duration duration) {
        long days = duration.toDays();
        long hours = duration.toHoursPart();
        long minutes = duration.toMinutesPart();
        long seconds = duration.toSecondsPart();

        StringBuilder sb = new StringBuilder();
        if (days > 0) sb.append(days).append("d ");
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        sb.append(seconds).append("s");

        return sb.toString();
    }
}
