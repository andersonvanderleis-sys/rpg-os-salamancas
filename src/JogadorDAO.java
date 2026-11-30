import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JogadorDAO {

    private boolean modoOffline = false;

    public List<Gangue> listarGangues() throws SQLException {
        List<Gangue> lista = new ArrayList<>();
        String sql = "SELECT * FROM gangue";
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Gangue(
                        rs.getInt("id_gangue"),
                        rs.getString("nome"),
                        rs.getInt("bonus_ataque"),
                        rs.getDouble("dinheiro_inicial")
                ));
            }
            modoOffline = false;
        } catch (SQLException e) {
            modoOffline = true;
            System.out.println("⚠️ [AVISO] MySQL desligado neste PC. Iniciando em MODO OFFLINE para testes!");
            lista.add(new Gangue(1, "Cartel Salamanca", 10, 500.0));
            lista.add(new Gangue(2, "Los Pollos Hermanos", 5, 1000.0));
            lista.add(new Gangue(3, "Gangue de Albuquerque", 7, 700.0));
        }
        return lista;
    }

    public List<Territorio> listarTerritorios(List<Gangue> gangues) throws SQLException {
        List<Territorio> lista = new ArrayList<>();
        if (modoOffline) {
            Gangue g1 = gangues.get(0);
            Gangue g2 = gangues.get(1);
            Gangue g3 = gangues.get(2);
            lista.add(new Territorio(1, "Deserto de Tohajiilee", 1, 300.0, g1));
            lista.add(new Territorio(2, "Restaurante Los Pollos Hermanos", 2, 600.0, g2));
            lista.add(new Territorio(3, "Superlaboratório Subterrâneo", 3, 1200.0, g3));
            return lista;
        }

        String sql = "SELECT * FROM territorio";
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int idGangueDom = rs.getInt("gangue_dominante_id");
                Gangue dominante = gangues.stream()
                        .filter(g -> g.getIdGangue() == idGangueDom)
                        .findFirst()
                        .orElse(null);

                lista.add(new Territorio(
                        rs.getInt("id_territorio"),
                        rs.getString("nome"),
                        rs.getInt("nivel_dificuldade"),
                        rs.getDouble("recompensa_dinheiro"),
                        dominante
                ));
            }
        }
        return lista;
    }

    public List<Inimigo> listarInimigos() throws SQLException {
        List<Inimigo> lista = new ArrayList<>();
        if (modoOffline) {
            lista.add(new Inimigo(1, "Tuco Salamanca", 70, 12, 1));
            lista.add(new Inimigo(2, "Mike Ehrmantraut", 100, 18, 2));
            lista.add(new Inimigo(3, "Gus Fring", 130, 22, 3));
            return lista;
        }

        String sql = "SELECT * FROM inimigo";
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Inimigo(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getInt("vida_atual"),
                        rs.getInt("dano"),
                        rs.getInt("id_territorio")
                ));
            }
        }
        return lista;
    }

    public int salvarNovoJogador(Jogador j) throws SQLException {
        if (modoOffline) {
            return 999;
        }
        String sql = "INSERT INTO jogador (nome, vida_atual, vida_maxima, dinheiro, dinheiro_sujo, nivel_respeito, turnos_dobro_dano, gangue_id) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, j.getNome());
            stmt.setInt(2, j.getVidaAtual());
            stmt.setInt(3, j.getVidaMaxima());
            stmt.setDouble(4, j.getDinheiro());
            stmt.setDouble(5, j.getDinheiroSujo());
            stmt.setInt(6, j.getNivelRespeito());
            stmt.setInt(7, 0);
            stmt.setInt(8, j.getGangue().getIdGangue());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public void atualizarJogador(int idJogador, Jogador j) throws SQLException {
        if (modoOffline) return;
        String sql = "UPDATE jogador SET vida_atual = ?, vida_maxima = ?, dinheiro = ?, dinheiro_sujo = ?, nivel_respeito = ? WHERE id = ?";
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, j.getVidaAtual());
            stmt.setInt(2, j.getVidaMaxima());
            stmt.setDouble(3, j.getDinheiro());
            stmt.setDouble(4, j.getDinheiroSujo());
            stmt.setInt(5, j.getNivelRespeito());
            stmt.setInt(6, idJogador);
            stmt.executeUpdate();
        }
    }

    public void atualizarDonoTerritorio(int idTerritorio, int novaGangueId) throws SQLException {
        if (modoOffline) return;
        String sql = "UPDATE territorio SET gangue_dominante_id = ? WHERE id_territorio = ?";
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, novaGangueId);
            stmt.setInt(2, idTerritorio);
            stmt.executeUpdate();
        }
    }

    public void adicionarItemInventario(int idJogador, int idItem) throws SQLException {
        if (modoOffline) return;
        String sql = "INSERT INTO inventario_jogador (jogador_id, item_id) VALUES (?, ?)";
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idJogador);
            stmt.setInt(2, idItem);
            stmt.executeUpdate();
        }
    }

    public List<Jogador> listarJogadoresSalvos(List<Gangue> gangues) throws SQLException {
        List<Jogador> salvos = new ArrayList<>();
        if (modoOffline) return salvos;

        String sql = "SELECT * FROM jogador ORDER BY id DESC";
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                int gangueId = rs.getInt("gangue_id");
                Gangue gangueJogador = gangues.stream()
                        .filter(g -> g.getIdGangue() == gangueId)
                        .findFirst()
                        .orElse(gangues.get(0));

                Jogador j = new Jogador(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getInt("vida_atual"),
                        rs.getInt("vida_maxima"),
                        rs.getDouble("dinheiro"),
                        rs.getInt("nivel_respeito"),
                        gangueJogador
                );
                j.setDinheiroSujo(rs.getDouble("dinheiro_sujo"));
                salvos.add(j);
            }
        }
        return salvos;
    }

    public void carregarInventarioJogador(int idJogador, Jogador jogador) throws SQLException {
        if (modoOffline) return;

        String sql = "SELECT i.id_item, i.nome, i.tipo, i.valor_efeito, i.duracao_turnos " +
                "FROM inventario_jogador ij " +
                "INNER JOIN item i ON ij.item_id = i.id_item " +
                "WHERE ij.jogador_id = ?";
        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idJogador);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    jogador.getInventario().add(new Item(
                            rs.getInt("id_item"),
                            rs.getString("nome"),
                            rs.getString("tipo"),
                            rs.getInt("valor_efeito"),
                            rs.getInt("duracao_turnos")
                    ));
                }
            }
        }
    }

    public void deletarSaveJogador(int idJogador) throws SQLException {
        if (modoOffline) return;

        String sqlInv = "DELETE FROM inventario_jogador WHERE jogador_id = ?";
        String sqlJog = "DELETE FROM jogador WHERE id = ?";

        try (Connection conn = ConexaoDB.conectar()) {
            try (PreparedStatement stmtInv = conn.prepareStatement(sqlInv)) {
                stmtInv.setInt(1, idJogador);
                stmtInv.executeUpdate();
            }
            try (PreparedStatement stmtJog = conn.prepareStatement(sqlJog)) {
                stmtJog.setInt(1, idJogador);
                stmtJog.executeUpdate();
            }
        }
    }

    public List<String> listarRankingChefes() throws SQLException {
        List<String> ranking = new ArrayList<>();
        if (modoOffline) return ranking;

        String sql = "SELECT j.nome, g.nome AS gangue, j.nivel_respeito, j.dinheiro " +
                "FROM jogador j " +
                "INNER JOIN gangue g ON j.gangue_id = g.id_gangue " +
                "ORDER BY j.nivel_respeito DESC, j.dinheiro DESC LIMIT 5";

        try (Connection conn = ConexaoDB.conectar();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            int pos = 1;
            while (rs.next()) {
                ranking.add(String.format("#%d %-16s | %-22s | Resp: %3d | $%8.2f",
                        pos++,
                        rs.getString("nome"),
                        rs.getString("gangue"),
                        rs.getInt("nivel_respeito"),
                        rs.getDouble("dinheiro")));
            }
        }
        return ranking;
    }
}