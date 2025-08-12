import java.sql.*;
import java.util.Scanner;

public class GerenciadorDeBoards {
    private static final String URL = "jdbc:mysql://localhost:3306/kanban";
    private static final String USER = "root";
    private static final String PASSWORD = "password";

    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            inicializarBancoDeDados();
        } catch (ClassNotFoundException e) {
            System.out.println("Driver do MySQL não encontrado.");
            e.printStackTrace();
            return;
        }

        Scanner scanner = new Scanner(System.in);
        while (true) {
            exibirMenuPrincipal();
            int opcao = scanner.nextInt();
            scanner.nextLine();

            switch (opcao) {
                case 1:
                    criarNovoBoard(scanner);
                    break;
                case 2:
                    selecionarBoard(scanner);
                    break;
                case 3:
                    excluirBoard(scanner);
                    break;
                case 4:
                    System.out.println("Saindo do programa...");
                    return;
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        }
    }

    private static void exibirMenuPrincipal() {
        System.out.println("\n--- Menu Principal ---");
        System.out.println("1. Criar novo board");
        System.out.println("2. Selecionar board");
        System.out.println("3. Excluir boards");
        System.out.println("4. Sair");
        System.out.print("Escolha uma opção: ");
    }

    private static void criarNovoBoard(Scanner scanner) {
        System.out.print("Digite o nome do novo board: ");
        String nomeBoard = scanner.nextLine();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sqlBoard = "INSERT INTO boards (nome) VALUES (?)";
            PreparedStatement pstmt = conn.prepareStatement(sqlBoard, Statement.RETURN_GENERATED_KEYS);
            pstmt.setString(1, nomeBoard);
            pstmt.executeUpdate();

            ResultSet rs = pstmt.getGeneratedKeys();
            int boardId = -1;
            if (rs.next()) {
                boardId = rs.getInt(1);
            }

            if (boardId != -1) {
                // Adiciona as colunas padrão
                adicionarColuna(conn, "A Fazer", 1, Coluna.Tipo.INICIAL, boardId);
                adicionarColuna(conn, "Feito", 98, Coluna.Tipo.FINAL, boardId);
                adicionarColuna(conn, "Cancelado", 99, Coluna.Tipo.CANCELAMENTO, boardId);
                System.out.println("Board '" + nomeBoard + "' criado com sucesso!");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao criar o board: " + e.getMessage());
        }
    }

    private static void adicionarColuna(Connection conn, String nome, int ordem, Coluna.Tipo tipo, int boardId) throws SQLException {
        String sqlColuna = "INSERT INTO colunas (nome, ordem, tipo, board_id) VALUES (?, ?, ?, ?)";
        PreparedStatement pstmt = conn.prepareStatement(sqlColuna);
        pstmt.setString(1, nome);
        pstmt.setInt(2, ordem);
        pstmt.setString(3, tipo.name());
        pstmt.setInt(4, boardId);
        pstmt.executeUpdate();
    }

    private static void selecionarBoard(Scanner scanner) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT id, nome FROM boards";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            if (!rs.isBeforeFirst()) {
                System.out.println("Nenhum board disponível.");
                return;
            }

            System.out.println("\n--- Boards Disponíveis ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + ". " + rs.getString("nome"));
            }

            System.out.print("Digite o ID do board que deseja selecionar: ");
            int boardId = scanner.nextInt();
            scanner.nextLine();

            gerenciarBoard(boardId, conn, scanner);

        } catch (SQLException e) {
            System.out.println("Erro ao selecionar o board: " + e.getMessage());
        }
    }

    private static void gerenciarBoard(int boardId, Connection conn, Scanner scanner) {
        while (true) {
            exibirMenuGerenciamento(boardId, conn);
            int opcao = scanner.nextInt();
            scanner.nextLine();

            switch (opcao) {
                case 1:
                    criarCard(boardId, conn, scanner);
                    break;
                case 2:
                    moverCard(boardId, conn, scanner);
                    break;
                case 3:
                    cancelarCard(boardId, conn, scanner);
                    break;
                case 4:
                    bloquearCard(boardId, conn, scanner);
                    break;
                case 5:
                    desbloquearCard(boardId, conn, scanner);
                    break;
                case 6:
                    return; // Retorna para o menu principal
                default:
                    System.out.println("Opção inválida. Tente novamente.");
            }
        }
    }

    private static void exibirMenuGerenciamento(int boardId, Connection conn) {
        System.out.println("\n--- Gerenciamento do Board ---");
        try {
            imprimirBoard(boardId, conn);
        } catch (SQLException e) {
            System.out.println("Erro ao exibir o board: " + e.getMessage());
        }
        System.out.println("1. Criar card");
        System.out.println("2. Mover card para próxima coluna");
        System.out.println("3. Cancelar card");
        System.out.println("4. Bloquear card");
        System.out.println("5. Desbloquear card");
        System.out.println("6. Fechar board");
        System.out.print("Escolha uma opção: ");
    }

    private static void imprimirBoard(int boardId, Connection conn) throws SQLException {
        String sqlBoard = "SELECT nome FROM boards WHERE id = ?";
        PreparedStatement pstmtBoard = conn.prepareStatement(sqlBoard);
        pstmtBoard.setInt(1, boardId);
        ResultSet rsBoard = pstmtBoard.executeQuery();
        if (rsBoard.next()) {
            System.out.println("Board: " + rsBoard.getString("nome"));
        }

        String sqlColunas = "SELECT id, nome FROM colunas WHERE board_id = ? ORDER BY ordem";
        PreparedStatement pstmtColunas = conn.prepareStatement(sqlColunas);
        pstmtColunas.setInt(1, boardId);
        ResultSet rsColunas = pstmtColunas.executeQuery();

        while (rsColunas.next()) {
            int colunaId = rsColunas.getInt("id");
            String nomeColuna = rsColunas.getString("nome");
            System.out.println("\n--- " + nomeColuna + " ---");

            String sqlCards = "SELECT id, titulo, bloqueado FROM cards WHERE coluna_id = ?";
            PreparedStatement pstmtCards = conn.prepareStatement(sqlCards);
            pstmtCards.setInt(1, colunaId);
            ResultSet rsCards = pstmtCards.executeQuery();

            if (!rsCards.isBeforeFirst()) {
                System.out.println("  (Nenhum card)");
            } else {
                while (rsCards.next()) {
                    int cardId = rsCards.getInt("id");
                    String titulo = rsCards.getString("titulo");
                    boolean bloqueado = rsCards.getBoolean("bloqueado");
                    String status = bloqueado ? " [BLOQUEADO]" : "";
                    System.out.println("  Card " + cardId + ": " + titulo + status);
                }
            }
        }
        System.out.println("--------------------");
    }

    private static void criarCard(int boardId, Connection conn, Scanner scanner) {
        try {
            String sqlColunaInicial = "SELECT id FROM colunas WHERE board_id = ? AND tipo = 'INICIAL'";
            PreparedStatement pstmt = conn.prepareStatement(sqlColunaInicial);
            pstmt.setInt(1, boardId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                int colunaInicialId = rs.getInt("id");

                System.out.print("Título do novo card: ");
                String titulo = scanner.nextLine();
                System.out.print("Descrição do novo card: ");
                String descricao = scanner.nextLine();

                String sql = "INSERT INTO cards (titulo, descricao, data_criacao, bloqueado, coluna_id) VALUES (?, ?, NOW(), 0, ?)";
                PreparedStatement pstmtInsert = conn.prepareStatement(sql);
                pstmtInsert.setString(1, titulo);
                pstmtInsert.setString(2, descricao);
                pstmtInsert.setInt(3, colunaInicialId);
                pstmtInsert.executeUpdate();

                System.out.println("Card '" + titulo + "' criado com sucesso na coluna inicial!");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao criar card: " + e.getMessage());
        }
    }

    private static void moverCard(int boardId, Connection conn, Scanner scanner) {
        System.out.print("Digite o ID do card para mover: ");
        int cardId = scanner.nextInt();
        scanner.nextLine();

        try {
            String sqlCard = "SELECT c.id, c.bloqueado, col.id as coluna_id, col.ordem, col.tipo FROM cards c JOIN colunas col ON c.coluna_id = col.id WHERE c.id = ?";
            PreparedStatement pstmtCard = conn.prepareStatement(sqlCard);
            pstmtCard.setInt(1, cardId);
            ResultSet rsCard = pstmtCard.executeQuery();

            if (!rsCard.next()) {
                System.out.println("Card não encontrado.");
                return;
            }

            if (rsCard.getBoolean("bloqueado")) {
                System.out.println("Este card está bloqueado e não pode ser movido.");
                return;
            }

            int colunaAtualId = rsCard.getInt("coluna_id");
            int ordemAtual = rsCard.getInt("ordem");
            String tipoAtual = rsCard.getString("tipo");

            if (tipoAtual.equals("FINAL") || tipoAtual.equals("CANCELAMENTO")) {
                System.out.println("Este card já está em uma coluna final/cancelamento e não pode ser movido.");
                return;
            }

            String sqlProximaColuna = "SELECT id FROM colunas WHERE board_id = ? AND ordem > ? AND tipo != 'CANCELAMENTO' ORDER BY ordem ASC LIMIT 1";
            PreparedStatement pstmtProxima = conn.prepareStatement(sqlProximaColuna);
            pstmtProxima.setInt(1, boardId);
            pstmtProxima.setInt(2, ordemAtual);
            ResultSet rsProxima = pstmtProxima.executeQuery();

            if (rsProxima.next()) {
                int proximaColunaId = rsProxima.getInt("id");
                String sqlUpdate = "UPDATE cards SET coluna_id = ? WHERE id = ?";
                PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdate);
                pstmtUpdate.setInt(1, proximaColunaId);
                pstmtUpdate.setInt(2, cardId);
                pstmtUpdate.executeUpdate();
                System.out.println("Card movido com sucesso para a próxima coluna.");
            } else {
                System.out.println("Não há uma próxima coluna para mover este card.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao mover card: " + e.getMessage());
        }
    }

    private static void cancelarCard(int boardId, Connection conn, Scanner scanner) {
        System.out.print("Digite o ID do card para cancelar: ");
        int cardId = scanner.nextInt();
        scanner.nextLine();

        try {
            String sqlCard = "SELECT c.id, c.coluna_id, col.tipo FROM cards c JOIN colunas col ON c.coluna_id = col.id WHERE c.id = ?";
            PreparedStatement pstmtCard = conn.prepareStatement(sqlCard);
            pstmtCard.setInt(1, cardId);
            ResultSet rsCard = pstmtCard.executeQuery();

            if (!rsCard.next()) {
                System.out.println("Card não encontrado.");
                return;
            }

            if (rsCard.getString("tipo").equals("FINAL")) {
                System.out.println("Cards na coluna final não podem ser cancelados.");
                return;
            }

            String sqlColunaCancelamento = "SELECT id FROM colunas WHERE board_id = ? AND tipo = 'CANCELAMENTO'";
            PreparedStatement pstmtCancel = conn.prepareStatement(sqlColunaCancelamento);
            pstmtCancel.setInt(1, boardId);
            ResultSet rsCancel = pstmtCancel.executeQuery();

            if (rsCancel.next()) {
                int colunaCancelamentoId = rsCancel.getInt("id");
                String sqlUpdate = "UPDATE cards SET coluna_id = ? WHERE id = ?";
                PreparedStatement pstmtUpdate = conn.prepareStatement(sqlUpdate);
                pstmtUpdate.setInt(1, colunaCancelamentoId);
                pstmtUpdate.setInt(2, cardId);
                pstmtUpdate.executeUpdate();
                System.out.println("Card cancelado com sucesso.");
            } else {
                System.out.println("Não foi possível encontrar a coluna de cancelamento.");
            }

        } catch (SQLException e) {
            System.out.println("Erro ao cancelar card: " + e.getMessage());
        }
    }

    private static void bloquearCard(int boardId, Connection conn, Scanner scanner) {
        System.out.print("Digite o ID do card para bloquear: ");
        int cardId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Informe o motivo do bloqueio: ");
        String motivo = scanner.nextLine();

        try {
            String sql = "UPDATE cards SET bloqueado = 1, motivo_bloqueio = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, motivo);
            pstmt.setInt(2, cardId);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Card " + cardId + " bloqueado com sucesso. Motivo: " + motivo);
            } else {
                System.out.println("Card não encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao bloquear card: " + e.getMessage());
        }
    }

    private static void desbloquearCard(int boardId, Connection conn, Scanner scanner) {
        System.out.print("Digite o ID do card para desbloquear: ");
        int cardId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Informe o motivo do desbloqueio: ");
        String motivo = scanner.nextLine();

        try {
            String sql = "UPDATE cards SET bloqueado = 0, motivo_bloqueio = ? WHERE id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, motivo);
            pstmt.setInt(2, cardId);
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Card " + cardId + " desbloqueado com sucesso. Motivo: " + motivo);
            } else {
                System.out.println("Card não encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao desbloquear card: " + e.getMessage());
        }
    }

    private static void excluirBoard(Scanner scanner) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            String sql = "SELECT id, nome FROM boards";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);

            if (!rs.isBeforeFirst()) {
                System.out.println("Nenhum board para excluir.");
                return;
            }

            System.out.println("\n--- Boards Disponíveis ---");
            while (rs.next()) {
                System.out.println(rs.getInt("id") + ". " + rs.getString("nome"));
            }

            System.out.print("Digite o ID do board que deseja excluir: ");
            int boardId = scanner.nextInt();
            scanner.nextLine();

            // Excluir cards, colunas e depois o board
            String sqlDeleteCards = "DELETE FROM cards WHERE coluna_id IN (SELECT id FROM colunas WHERE board_id = ?)";
            PreparedStatement pstmtCards = conn.prepareStatement(sqlDeleteCards);
            pstmtCards.setInt(1, boardId);
            pstmtCards.executeUpdate();

            String sqlDeleteColunas = "DELETE FROM colunas WHERE board_id = ?";
            PreparedStatement pstmtColunas = conn.prepareStatement(sqlDeleteColunas);
            pstmtColunas.setInt(1, boardId);
            pstmtColunas.executeUpdate();

            String sqlDeleteBoard = "DELETE FROM boards WHERE id = ?";
            PreparedStatement pstmtBoard = conn.prepareStatement(sqlDeleteBoard);
            pstmtBoard.setInt(1, boardId);
            int rowsAffected = pstmtBoard.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Board e todos os seus conteúdos foram excluídos com sucesso.");
            } else {
                System.out.println("Board não encontrado.");
            }
        } catch (SQLException e) {
            System.out.println("Erro ao excluir o board: " + e.getMessage());
        }
    }

    private static void inicializarBancoDeDados() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Statement stmt = conn.createStatement();
            stmt.execute("CREATE TABLE IF NOT EXISTS boards (" +
                         "id INT AUTO_INCREMENT PRIMARY KEY," +
                         "nome VARCHAR(255) NOT NULL" +
                         ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS colunas (" +
                         "id INT AUTO_INCREMENT PRIMARY KEY," +
                         "nome VARCHAR(255) NOT NULL," +
                         "ordem INT NOT NULL," +
                         "tipo ENUM('INICIAL', 'PENDENTE', 'FINAL', 'CANCELAMENTO') NOT NULL," +
                         "board_id INT NOT NULL," +
                         "FOREIGN KEY (board_id) REFERENCES boards(id) ON DELETE CASCADE" +
                         ")");

            stmt.execute("CREATE TABLE IF NOT EXISTS cards (" +
                         "id INT AUTO_INCREMENT PRIMARY KEY," +
                         "titulo VARCHAR(255) NOT NULL," +
                         "descricao TEXT," +
                         "data_criacao DATETIME NOT NULL," +
                         "bloqueado BOOLEAN NOT NULL DEFAULT 0," +
                         "motivo_bloqueio TEXT," +
                         "coluna_id INT NOT NULL," +
                         "FOREIGN KEY (coluna_id) REFERENCES colunas(id) ON DELETE CASCADE" +
                         ")");
            System.out.println("Estrutura do banco de dados verificada e criada se necessário.");
        } catch (SQLException e) {
            System.out.println("Erro ao inicializar o banco de dados: " + e.getMessage());
        }
    }
}