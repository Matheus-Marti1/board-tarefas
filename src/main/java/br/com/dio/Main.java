package br.com.dio;

import br.com.dio.model.Board;
import br.com.dio.model.Card;
import br.com.dio.model.ColumnEntity;
import br.com.dio.service.*;
import br.com.dio.util.HibernateUtil;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class Main {
    private static final BoardService boardService = new BoardService();
    private static final CardService cardService = new CardService();
    private static final BlockService blockService = new BlockService();
    private static final ReportService reportService = new ReportService();
    private static final ColumnService columnService = new ColumnService();
    private static final Scanner scanner = new Scanner(System.in);
    private static final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static void main(String[] args) {
        HibernateUtil.init();
        runMainMenu();
        HibernateUtil.close();
        scanner.close();
        System.out.println("Aplicação finalizada.");
    }

    private static void runMainMenu() {
        boolean running = true;
        while (running) {
            System.out.println("\n--- MENU PRINCIPAL ---");
            System.out.println("1. Criar novo board");
            System.out.println("2. Selecionar board");
            System.out.println("3. Excluir board");
            System.out.println("4. Sair");
            System.out.print("Escolha uma opção: ");

            int choice = getUserIntInput();

            switch (choice) {
                case 1:
                    createNewBoard();
                    break;
                case 2:
                    selectBoard();
                    break;
                case 3:
                    deleteBoard();
                    break;
                case 4:
                    running = false;
                    break;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        }
    }

    private static void createNewBoard() {
        System.out.print("Digite o nome do novo board: ");
        String boardName = scanner.nextLine();
        boardService.createNewBoard(boardName);
    }

    private static void selectBoard() {
        List<Board> boards = listBoards();
        if (boards.isEmpty()) {
            return;
        }
        System.out.print("Digite o ID do board que deseja selecionar: ");
        long boardId = getUserLongInput();

        Optional<Board> boardOptional = boardService.getBoardById(boardId);
        if (boardOptional.isPresent()) {
            runBoardMenu(boardOptional.get());
        } else {
            System.out.println("Board com ID " + boardId + " não encontrado.");
        }
    }

    private static void deleteBoard() {
        List<Board> boards = listBoards();
        if (boards.isEmpty()) {
            return;
        }
        System.out.print("Digite o ID do board que deseja excluir: ");
        long boardId = getUserLongInput();
        boardService.deleteBoard(boardId);
    }

    private static void runBoardMenu(Board board) {
        boolean running = true;
        while (running) {
            Board currentBoard = boardService.getBoardById(board.getId()).orElse(board);
            displayBoard(currentBoard);

            System.out.println("\n--- MENU DO BOARD: " + currentBoard.getName() + " ---");
            System.out.println("1. Criar novo card");
            System.out.println("2. Mover card para próxima coluna");
            System.out.println("3. Cancelar card");
            System.out.println("4. Bloquear card");
            System.out.println("5. Desbloquear card");
            System.out.println("6. Adicionar Coluna Pendente");
            System.out.println("7. Gerar Relatório de Tempo de Conclusão");
            System.out.println("8. Gerar Relatório de Bloqueios");
            System.out.println("9. Voltar ao menu principal");
            System.out.print("Escolha uma opção: ");

            int choice = getUserIntInput();

            switch (choice) {
                case 1: createCard(currentBoard.getId()); break;
                case 2: moveCard(currentBoard); break;
                case 3: cancelCard(currentBoard); break;
                case 4: blockCard(currentBoard); break;
                case 5: unblockCard(currentBoard); break;
                case 6: addPendingColumn(currentBoard.getId()); break;
                case 7:
                    reportService.generateCompletionTimeReport(currentBoard.getId());
                    pauseForUser();
                    break;
                case 8:
                    reportService.generateBlockReport(currentBoard.getId());
                    pauseForUser();
                    break;
                case 9: running = false; break;
                default: System.out.println("Opção inválida. Tente novamente.");
            }
        }
    }

    private static void pauseForUser() {
        System.out.println("\nPressione Enter para continuar...");
        scanner.nextLine();
    }

    private static void addPendingColumn(Long boardId) {
        System.out.print("Digite o nome da nova coluna pendente (ex: Em Andamento): ");
        String columnName = scanner.nextLine();
        columnService.addPendingColumn(boardId, columnName);
    }

    private static void createCard(Long boardId) {
        System.out.print("Digite o título do card: ");
        String title = scanner.nextLine();
        System.out.print("Digite a descrição do card: ");
        String description = scanner.nextLine();
        cardService.createCard(boardId, title, description);
    }

    private static void moveCard(Board board) {
        System.out.print("Digite o ID do card que deseja mover: ");
        long cardId = getUserLongInput();
        cardService.moveCardToNextColumn(cardId);
    }

    private static void cancelCard(Board board) {
        System.out.print("Digite o ID do card que deseja cancelar: ");
        long cardId = getUserLongInput();
        cardService.cancelCard(cardId);
    }

    private static void blockCard(Board board) {
        System.out.print("Digite o ID do card que deseja bloquear: ");
        long cardId = getUserLongInput();
        System.out.print("Digite o motivo do bloqueio: ");
        String reason = scanner.nextLine();
        cardService.blockCard(cardId, reason);
    }

    private static void unblockCard(Board board) {
        System.out.print("Digite o ID do card que deseja desbloquear: ");
        long cardId = getUserLongInput();
        System.out.print("Digite o motivo do desbloqueio: ");
        String reason = scanner.nextLine();
        cardService.unblockCard(cardId, reason);
    }

    private static List<Board> listBoards() {
        List<Board> boards = boardService.getAllBoards();
        if (boards.isEmpty()) {
            System.out.println("Nenhum board encontrado.");
        } else {
            System.out.println("\n--- Boards Disponíveis ---");
            boards.forEach(b -> System.out.println("ID: " + b.getId() + ", Nome: " + b.getName()));
        }
        return boards;
    }

    private static void displayBoard(Board board) {
        System.out.println("\n==================================================");
        System.out.println("BOARD: " + board.getName().toUpperCase());
        System.out.println("==================================================");
        for (ColumnEntity column : board.getColumns()) {
            System.out.println("\n--- COLUNA: " + column.getName() + " ---");
            if (column.getCards().isEmpty()) {
                System.out.println("(Vazia)");
            } else {
                for (Card card : column.getCards()) {
                    String blockedStatus = card.isBlocked() ? " [BLOQUEADO]" : "";
                    System.out.println("  ---------------------------------");
                    System.out.println("  Card ID: " + card.getId() + " | Título: " + card.getTitle() + blockedStatus);
                    System.out.println("    Descrição: " + card.getDescription());
                    System.out.println("    Criado em: " + card.getCreationDate().format(formatter));
                    if (card.isBlocked()) {
                        System.out.println(blockService.getActiveBlockDetails(card));
                    }
                }
            }
        }
        System.out.println("\n==================================================");
    }

    private static int getUserIntInput() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static long getUserLongInput() {
        try {
            return Long.parseLong(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1L;
        }
    }
}
