import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;
import java.util.Scanner;

public class Main {
    private static boolean avisoDeaAtivo = false;
    private static final Random random = new Random();
    private static final JogadorDAO dao = new JogadorDAO();
    private static int idJogadorBanco = -1;
    private static final LinkedList<String> historicoAcoes = new LinkedList<>();

    private static final String RESET = "\u001B[0m";
    private static final String VERMELHO = "\u001B[31m";
    private static final String VERMELHO_FORTE = "\u001B[91m";
    private static final String VERDE = "\u001B[32m";
    private static final String VERDE_FORTE = "\u001B[38;2;255;165;0m";
    private static final String AMARELO = "\u001B[33m";
    private static final String DOURADO = "\u001B[38;2;255;215;0m";
    private static final String ROXO = "\u001B[38;2;235;90;5m";
    private static final String CIANO = "\u001B[38;2;255;140;0m";
    private static final String CINZA = "\u001B[90m";
    private static final String NEGRITO = "\u001B[1m";

    public static void main(String[] args) {
        TelaCapa.mostrarJanela();
        Scanner scanner = new Scanner(System.in);

        try {
            List<Gangue> gangues = dao.listarGangues();
            List<Territorio> territorios = dao.listarTerritorios(gangues);
            List<Inimigo> inimigos = dao.listarInimigos();

            Jogador jogador = null;
            boolean iniciarNovoJogo = true;

            imprimirTelaInicial();
            int modoInicio = lerOpcao(scanner, "", 1, 2);
            scanner.nextLine();

            if (modoInicio == 2) {
                while (true) {
                    List<Jogador> saves = dao.listarJogadoresSalvos(gangues);
                    if (saves.isEmpty()) {
                        System.out.println("\n" + AMARELO + NEGRITO + "  ⚠️  Você ainda não possui nenhum save registrado! Iniciando um Novo Jogo..." + RESET);
                        break;
                    }

                    System.out.println("\n" + CIANO + "╔════════════════════════════════ SAVES DISPONÍVEIS ═══════════════════════════════╗" + RESET);
                    for (int i = 0; i < saves.size(); i++) {
                        Jogador s = saves.get(i);
                        String linhaSave = String.format("  %s[%d]%s %s%-18s%s | %s%-22s%s | $%7.2f | Resp: %d",
                                DOURADO, (i + 1), RESET,
                                NEGRITO, s.getNome(), RESET,
                                CIANO, s.getGangue().getNome(), RESET,
                                s.getDinheiro(), s.getNivelRespeito());
                        linhaCaixa(CIANO, linhaSave, 82);
                    }
                    linhaCaixa(CIANO, "  " + VERMELHO_FORTE + "[0]" + RESET + " Cancelar e criar Novo Jogo", 82);
                    System.out.println(CIANO + "╚══════════════════════════════════════════════════════════════════════════════════╝" + RESET);

                    int escolhaSave = lerOpcao(scanner, DOURADO + NEGRITO + "  ➤ Selecione o save: " + RESET, 0, saves.size());
                    scanner.nextLine();

                    if (escolhaSave == 0) {
                        break;
                    }

                    Jogador saveSelecionado = saves.get(escolhaSave - 1);
                    System.out.println("\n  " + VERDE_FORTE + "[1]" + RESET + " ▶️  Carregar e Jogar com " + NEGRITO + saveSelecionado.getNome() + RESET);
                    System.out.println("  " + VERMELHO_FORTE + "[2]" + RESET + " 🗑️  Apagar este save permanentemente");
                    System.out.println("  " + CINZA + "[0]" + RESET + " Voltar");
                    int acaoSave = lerOpcao(scanner, DOURADO + NEGRITO + "  ➤ Ação: " + RESET, 0, 2);
                    scanner.nextLine();

                    if (acaoSave == 1) {
                        jogador = saveSelecionado;
                        idJogadorBanco = jogador.getId();
                        dao.carregarInventarioJogador(idJogadorBanco, jogador);
                        avisoDeaAtivo = jogador.getDinheiroSujo() > 5000;
                        iniciarNovoJogo = false;

                        registrarHistorico("Save carregado: " + jogador.getNome() + " retornou a Albuquerque.");
                        animarCarregamento("Carregando progresso do cartel de " + jogador.getNome());
                        digitarLento("\n" + VERDE_FORTE + NEGRITO + "✔ Save carregado com sucesso! Bem-vindo de volta, "
                                + jogador.getNome() + " [ID #" + idJogadorBanco + "]" + RESET, 15);
                        break;
                    } else if (acaoSave == 2) {
                        dao.deletarSaveJogador(saveSelecionado.getId());
                        System.out.println(VERMELHO_FORTE + "  🗑️  Save de '" + saveSelecionado.getNome() + "' removido do banco de dados!" + RESET);
                    }
                }
            }

            if (iniciarNovoJogo) {
                System.out.print("\n" + DOURADO + NEGRITO + "  ➤ Digite o nome do seu personagem: " + RESET);
                String nomeJogador = scanner.nextLine();
                if (nomeJogador.trim().isEmpty()) {
                    nomeJogador = "Salamanca";
                }

                System.out.println("\n" + DOURADO + "╔══════════════════════════════ ESCOLHA SUA GANGUE ══════════════════════════════╗" + RESET);
                for (int i = 0; i < gangues.size(); i++) {
                    Gangue g = gangues.get(i);
                    String linha = String.format("  %s[%d]%s %s%-27s%s | Ataque: %s+%2d%s | Caixa Inicial: %s$%6.2f%s",
                            CIANO, (i + 1), RESET,
                            NEGRITO, g.getNome(), RESET,
                            VERMELHO_FORTE, g.getBonusAtaque(), RESET,
                            VERDE_FORTE, g.getDinheiroInicial(), RESET);
                    linhaCaixa(DOURADO, linha, 80);
                }
                System.out.println(DOURADO + "╚════════════════════════════════════════════════════════════════════════════════╝" + RESET);
                int escolhaGangue = lerOpcao(scanner, DOURADO + NEGRITO + "  ➤ Opção: " + RESET, 1, gangues.size()) - 1;
                Gangue gangueEscolhida = gangues.get(escolhaGangue);

                animarCarregamento("Registrando cartel no banco de dados de Albuquerque");

                jogador = new Jogador(1, nomeJogador, 100, 100, gangueEscolhida.getDinheiroInicial(), 0, gangueEscolhida);
                idJogadorBanco = dao.salvarNovoJogador(jogador);
                avisoDeaAtivo = false;

                for (int i = 0; i < territorios.size(); i++) {
                    Territorio t = territorios.get(i);
                    Gangue rival = gangues.get((escolhaGangue + 1 + i) % gangues.size());
                    t.setGangueDominante(rival);
                    dao.atualizarDonoTerritorio(t.getIdTerritorio(), rival.getIdGangue());
                }

                registrarHistorico("Cartel fundado por " + jogador.getNome() + " (" + gangueEscolhida.getNome() + ").");
                digitarLento("\n" + VERDE_FORTE + NEGRITO + "✔ Bem-vindo ao cartel, " + jogador.getNome()
                        + " (" + jogador.getGangue().getNome() + ")! [ID #" + idJogadorBanco + "]" + RESET, 15);
            }

            boolean jogando = true;
            boolean zerouJogo = false;

            while (jogando && jogador.estaVivo()) {
                if (todosTerritoriosDominados(territorios, jogador.getGangue())) {
                    zerouJogo = true;
                    jogando = false;
                    break;
                }

                int dominados = contarTerritoriosDominados(territorios, jogador.getGangue());
                String patente = obterPatente(jogador.getNivelRespeito());

                imprimirRadarTerritorios(territorios, jogador.getGangue());
                imprimirHistoricoRecente();

                System.out.println("\n" + ROXO + "╔═══════════════════════════════════ STATUS DO CARTEL ═══════════════════════════════════╗" + RESET);
                linhaCaixa(ROXO, String.format("  Chefe:    %s%-24s%s  Patente: %s%s%s",
                        NEGRITO, jogador.getNome(), RESET, DOURADO, patente, RESET), 88);
                linhaCaixa(ROXO, String.format("  Domínio:  %s%d/%d territórios%s           Mochila: %s%d item(ns)%s",
                        VERDE_FORTE, dominados, territorios.size(), RESET, AMARELO, jogador.getInventario().size(), RESET), 88);

                linhaCaixa(ROXO, String.format("  Vida:     %s (%3d/%3d)",
                        gerarBarraVida(jogador.getVidaAtual(), jogador.getVidaMaxima()), jogador.getVidaAtual(), jogador.getVidaMaxima()), 88);
                linhaCaixa(ROXO, String.format("  Limpo:    %s$%-12.2f%s             Respeito: %s%d%s",
                        VERDE_FORTE, jogador.getDinheiro(), RESET, CIANO, jogador.getNivelRespeito(), RESET), 88);

                String alertaSujo = jogador.getDinheiroSujo() > 5000
                        ? VERMELHO_FORTE + NEGRITO + "(⚠️ RADAR DEA! Lave antes de invadir!)" + RESET
                        : "(Lave no Lava-Jato A1A!)";
                linhaCaixa(ROXO, String.format("  Sujo:     %s$%-12.2f%s             %s",
                        AMARELO, jogador.getDinheiroSujo(), RESET, alertaSujo), 88);

                System.out.println(ROXO + "╠════════════════════════════════════════ AÇÕES ═════════════════════════════════════════╣" + RESET);
                linhaCaixa(ROXO, "  " + CIANO + "[1]" + RESET + " 🔫 Invadir Território (Ganha Dinheiro Sujo)", 88);
                linhaCaixa(ROXO, "  " + CIANO + "[2]" + RESET + " 🎒 Abrir Mochila (Usar Item)", 88);
                linhaCaixa(ROXO, "  " + CIANO + "[3]" + RESET + " 💉 Médico Clandestino (Recuperar Vida Total - " + VERDE + "$200 Limpo" + RESET + ")", 88);
                linhaCaixa(ROXO, "  " + CIANO + "[4]" + RESET + " 💼 Mercado Negro (Saul Goodman - Usa Dinheiro Limpo)", 88);
                linhaCaixa(ROXO, "  " + CIANO + "[5]" + RESET + " 🏆 Ranking dos Chefões de Albuquerque", 88);
                linhaCaixa(ROXO, "  " + CIANO + "[6]" + RESET + " 🧼 Lavar Dinheiro (Lava-Jato A1A - Taxa 25%)", 88);
                linhaCaixa(ROXO, "  " + VERMELHO_FORTE + "[0]" + RESET + " 💾 Salvar e Sair do Jogo", 88);
                System.out.println(ROXO + "╚════════════════════════════════════════════════════════════════════════════════════════╝" + RESET);
                int opcao = lerOpcao(scanner, DOURADO + NEGRITO + "  ➤ Escolha uma ação: " + RESET, 0, 6);

                if (opcao == 1) {
                    if (avisoDeaAtivo && jogador.getDinheiroSujo() > 5000) {
                        double confiscado = jogador.getDinheiroSujo() * 0.40;
                        jogador.setDinheiroSujo(jogador.getDinheiroSujo() - confiscado);
                        avisoDeaAtivo = false;
                        dao.atualizarJogador(idJogadorBanco, jogador);
                        registrarHistorico(String.format("DEA apreendeu $%.2f (40%%) antes da invasão!", confiscado));

                        System.out.println("\n" + VERMELHO_FORTE + NEGRITO + "╔═══════════════════════════ OPERAÇÃO DA DEA (APREENSÃO) ══════════════════════════╗" + RESET);
                        linhaCaixa(VERMELHO_FORTE + NEGRITO, "  🚔 VOCÊ IGNOROU O ALERTA E SAIU PARA INVADIR COM MAIS DE $5.000 SUJOS!", 82);
                        linhaCaixa(VERMELHO_FORTE + NEGRITO, String.format("  💸 A DEA interceptou seu caixa e apreendeu 40%%: -$%.2f (Restou: $%.2f)", confiscado, jogador.getDinheiroSujo()), 82);
                        System.out.println(VERMELHO_FORTE + NEGRITO + "╚══════════════════════════════════════════════════════════════════════════════════╝" + RESET);
                    } else if (jogador.getDinheiroSujo() <= 5000) {
                        avisoDeaAtivo = false;
                    }

                    System.out.println("\n" + AMARELO + "╔═════════════════════════════ ESCOLHA O ALVO DA INVASÃO ═════════════════════════════╗" + RESET);
                    for (int i = 0; i < territorios.size(); i++) {
                        Territorio t = territorios.get(i);
                        boolean meu = t.getGangueDominante().getIdGangue() == jogador.getGangue().getIdGangue();
                        String statusDono = meu
                                ? VERDE_FORTE + String.format("%-26s", "✔ SEU TERRITÓRIO") + RESET
                                : VERMELHO_FORTE + String.format("%-26s", t.getGangueDominante().getNome()) + RESET;
                        String linhaAlvo = String.format("  %s[%d]%s %s%-31s%s [%s] | Loot: %s$%6.2f%s",
                                CIANO, (i + 1), RESET,
                                NEGRITO, t.getNome(), RESET,
                                statusDono,
                                AMARELO, t.getRecompensaDinheiro(), RESET);
                        linhaCaixa(AMARELO, linhaAlvo, 85);
                    }
                    linhaCaixa(AMARELO, "  " + VERMELHO_FORTE + "[0]" + RESET + " Voltar", 88);
                    System.out.println(AMARELO + "╚═════════════════════════════════════════════════════════════════════════════════════╝" + RESET);

                    int escolhaTerritorio = lerOpcao(scanner, DOURADO + NEGRITO + "  ➤ Alvo: " + RESET, 0, territorios.size());
                    if (escolhaTerritorio == 0) continue;

                    Territorio alvo = territorios.get(escolhaTerritorio - 1);

                    if (alvo.getGangueDominante().getIdGangue() == jogador.getGangue().getIdGangue()) {
                        System.out.println(VERDE + "  ✔ Este território já pertence à sua gangue!" + RESET);
                        continue;
                    }

                    Inimigo chefeBase = null;
                    for (Inimigo ini : inimigos) {
                        if (ini.getIdTerritorio() == alvo.getIdTerritorio() && ini.estaVivo()) {
                            chefeBase = ini;
                            break;
                        }
                    }

                    if (chefeBase != null) {
                        animarCarregamento("Mobilizando soldados para " + alvo.getNome());

                        int vidaCapanga = 65 + (alvo.getIdTerritorio() * 15);
                        int danoCapanga = 11 + (alvo.getIdTerritorio() * 3);
                        Inimigo capanga = new Inimigo(900 + alvo.getIdTerritorio(), "Capanga de " + alvo.getGangueDominante().getNome(), vidaCapanga, danoCapanga, alvo.getIdTerritorio());

                        digitarLento("\n" + AMARELO + NEGRITO + "  ⚠️  ONDA 1/2: Um capanga fortemente armado bloqueia a entrada de " + alvo.getNome() + "!" + RESET, 12);
                        boolean venceuCapanga = lutarContraInimigo(scanner, jogador, capanga, alvo, false);

                        if (venceuCapanga && jogador.estaVivo()) {
                            int vidaChefeReforcada = (int) Math.round(chefeBase.getVidaAtual() * 1.45);
                            int danoChefeReforcado = chefeBase.atacar() + 4;
                            Inimigo chefe = new Inimigo(chefeBase.getId(), chefeBase.getNome(), vidaChefeReforcada, danoChefeReforcado, alvo.getIdTerritorio());

                            digitarLento("\n" + VERMELHO_FORTE + NEGRITO + "  🔥 ONDA 2/2: " + chefe.getNome() + " apareceu pessoalmente para defender o ponto!" + RESET, 15);
                            boolean venceuChefe = lutarContraInimigo(scanner, jogador, chefe, alvo, true);

                            if (venceuChefe && jogador.estaVivo()) {
                                chefeBase.setVidaAtual(0);
                                verificarContraAtaqueRival(scanner, jogador, territorios, gangues);
                            }
                        }
                    } else {
                        System.out.println(VERDE + "  🚩 Território sem chefe vivo! Você assumiu o controle." + RESET);
                        alvo.setGangueDominante(jogador.getGangue());
                        dao.atualizarDonoTerritorio(alvo.getIdTerritorio(), jogador.getGangue().getIdGangue());
                    }

                } else if (opcao == 2) {
                    abrirMochila(scanner, jogador);
                    dao.atualizarJogador(idJogadorBanco, jogador);
                } else if (opcao == 3) {
                    if (jogador.getDinheiro() >= 200) {
                        jogador.setDinheiro(jogador.getDinheiro() - 200);
                        jogador.setVidaAtual(jogador.getVidaMaxima());
                        dao.atualizarJogador(idJogadorBanco, jogador);
                        registrarHistorico("Tratamento médico clandestino realizado (-$200).");
                        arteMedico();
                        animarCarregamento("Realizando tratamento clandestino");
                        System.out.println(VERDE_FORTE + "  ✔ Vida restaurada ao máximo e salva no banco!" + RESET);
                    } else {
                        System.out.println(VERMELHO_FORTE + "  ✖ Dinheiro limpo insuficiente! Lave seu dinheiro sujo primeiro." + RESET);
                    }
                } else if (opcao == 4) {
                    abrirMercadoNegro(scanner, jogador);
                    dao.atualizarJogador(idJogadorBanco, jogador);
                } else if (opcao == 5) {
                    imprimirRankingChefes(scanner);
                } else if (opcao == 6) {
                    lavarDinheiro(scanner, jogador);
                    dao.atualizarJogador(idJogadorBanco, jogador);
                } else if (opcao == 0) {
                    dao.atualizarJogador(idJogadorBanco, jogador);
                    jogando = false;
                }
            }

            if (zerouJogo) {
                dao.atualizarJogador(idJogadorBanco, jogador);
                imprimirTelaVitoriaFinal(jogador);
            } else if (!jogador.estaVivo()) {
                dao.atualizarJogador(idJogadorBanco, jogador);
                arteGameOver();
                System.out.println("\n" + VERMELHO_FORTE + NEGRITO + "╔════════════════════════════════════════════════════════════════╗" + RESET);
                linhaCaixa(VERMELHO_FORTE + NEGRITO, "         💀 VOCÊ MORREU! Fim de jogo em Albuquerque.", 64);
                System.out.println(VERMELHO_FORTE + NEGRITO + "╚════════════════════════════════════════════════════════════════╝" + RESET);
            } else {
                System.out.println("\n" + VERDE_FORTE + "  💾 Jogo encerrado. Progresso salvo no MySQL!" + RESET);
            }

        } catch (SQLException e) {
            System.out.println(VERMELHO_FORTE + "Erro ao conectar ou salvar no banco de dados MySQL: " + e.getMessage() + RESET);
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }

    private static void lavarDinheiro(Scanner scanner, Jogador jogador) {
        double sujo = jogador.getDinheiroSujo();
        System.out.println("\n" + CIANO + "╔═══════════════════════════ LAVA-JATO A1A (LAVAGEM) ════════════════════════════╗" + RESET);
        linhaCaixa(CIANO, String.format("  💰 Dinheiro Sujo EXATO disponível: %s$%.2f%s  |  Dinheiro Limpo: %s$%.2f%s",
                AMARELO + NEGRITO, sujo, RESET, VERDE_FORTE, jogador.getDinheiro(), RESET), 80);
        linhaCaixa(CIANO, String.format("  ⚠️  Limite máximo para lavar agora:  %s$%.2f%s  |  Taxa do Saul: %s25%%%s",
                DOURADO + NEGRITO, sujo, RESET, VERMELHO_FORTE, RESET), 80);
        System.out.println(CIANO + "╚════════════════════════════════════════════════════════════════════════════════╝" + RESET);

        if (sujo <= 0) {
            System.out.println("\n" + VERMELHO_FORTE + NEGRITO + "╔════════════════════════════════════════════════════════════════════════════════╗" + RESET);
            linhaCaixa(VERMELHO_FORTE + NEGRITO, "  🚨 SALDO SUJO ZERADO ($0.00)! Invada territórios antes de lavar dinheiro.", 80);
            System.out.println(VERMELHO_FORTE + NEGRITO + "╚════════════════════════════════════════════════════════════════════════════════╝" + RESET);
            return;
        }

        System.out.println("  " + CIANO + "[1]" + RESET + String.format(" 🧼 Lavar TUDO ($%.2f)", sujo));
        System.out.println("  " + CIANO + "[2]" + RESET + " 💵 Escolher valor específico (Limite: $" + String.format("%.2f", sujo) + ")");
        System.out.println("  " + VERMELHO_FORTE + "[0]" + RESET + " Voltar ao Menu Principal");
        int escolha = lerOpcao(scanner, DOURADO + NEGRITO + "  ➤ Opção: " + RESET, 0, 2);

        if (escolha == 0) return;

        double valorParaLavar = 0;
        if (escolha == 1) {
            valorParaLavar = sujo;
        } else {
            scanner.nextLine(); // limpa buffer
            while (true) {
                System.out.printf(DOURADO + NEGRITO + "  ➤ Digite o valor para lavar (Máx $%.2f ou 0 para cancelar): $" + RESET, sujo);
                String entrada = scanner.nextLine().trim().replace(",", ".");

                try {
                    valorParaLavar = Double.parseDouble(entrada);
                } catch (NumberFormatException e) {
                    System.out.println(VERMELHO_FORTE + "  ✖ Digite apenas números válidos!" + RESET);
                    continue;
                }

                if (valorParaLavar == 0) {
                    System.out.println(AMARELO + "  ↩ Operação cancelada." + RESET);
                    return;
                }

                if (valorParaLavar < 0) {
                    System.out.println("\n" + VERMELHO_FORTE + NEGRITO + "╔═══════════════════════════════ ERRO DE OPERAÇÃO ═══════════════════════════════╗" + RESET);
                    linhaCaixa(VERMELHO_FORTE + NEGRITO, "  🚨 VALOR INVÁLIDO! Não é permitido lavar valores negativos.", 80);
                    System.out.println(VERMELHO_FORTE + NEGRITO + "╚════════════════════════════════════════════════════════════════════════════════╝" + RESET);
                    continue;
                }

                if (valorParaLavar > sujo) {
                    double excesso = valorParaLavar - sujo;
                    System.out.println("\n" + VERMELHO_FORTE + NEGRITO + "╔════════════════════════════ ALERTA: LIMITE EXCEDIDO ═══════════════════════════╗" + RESET);
                    linhaCaixa(VERMELHO_FORTE + NEGRITO, String.format("  🚨 VOCÊ NÃO TEM ESSE DINHEIRO SUJO TODO! (Passou $%.2f do limite)", excesso), 80);
                    linhaCaixa(VERMELHO_FORTE + NEGRITO, String.format("  💰 Seu saldo sujo exato é: $%.2f | Tentativa: $%.2f", sujo, valorParaLavar), 80);
                    System.out.println(VERMELHO_FORTE + NEGRITO + "╚════════════════════════════════════════════════════════════════════════════════╝" + RESET);
                    continue;
                }

                break; // valor dentro do limite!
            }
        }

        double taxa = valorParaLavar * 0.25;
        double limpoRecebido = valorParaLavar - taxa;

        jogador.setDinheiroSujo(sujo - valorParaLavar);
        if (jogador.getDinheiroSujo() <= 5000) {
            avisoDeaAtivo = false;
        }
        jogador.setDinheiro(jogador.getDinheiro() + limpoRecebido);

        animarCarregamento("Passando notas pelo caixa do Lava-Jato A1A");
        registrarHistorico(String.format("Lavou $%.2f (recebeu $%.2f limpos).", valorParaLavar, limpoRecebido));
        System.out.printf(VERDE_FORTE + NEGRITO + "  ✔ Lavagem concluída! Taxa (25%%): -$%.2f | Dinheiro Limpo ganho: +$%.2f%n" + RESET, taxa, limpoRecebido);
        System.out.printf(CIANO + "  📊 Saldo atualizado -> Dinheiro Sujo: $%.2f | Dinheiro Limpo: $%.2f%n" + RESET,
                jogador.getDinheiroSujo(), jogador.getDinheiro());
    }

    private static void registrarHistorico(String evento) {
        if (historicoAcoes.size() >= 3) {
            historicoAcoes.removeFirst();
        }
        historicoAcoes.addLast(evento);
    }

    private static void imprimirHistoricoRecente() {
        if (historicoAcoes.isEmpty()) return;
        System.out.println(CINZA + "  📜 Últimas movimentações: " + RESET + AMARELO + historicoAcoes.getLast() + RESET);
    }

    private static void imprimirRankingChefes(Scanner scanner) throws SQLException {
        List<String> ranking = dao.listarRankingChefes();
        System.out.println("\n" + DOURADO + NEGRITO);
        System.out.println("                           _.+._");
        System.out.println("                         (^\\/^\\/^)   HALL DA FAMA");
        System.out.println("                          \\@*@*@/    CARTEL DE ALBUQUERQUE");
        System.out.println("                          {_____}" + RESET);
        System.out.println(DOURADO + "╔═══════════════════════════ TOP 5 CHEFÕES DE ALBUQUERQUE ═══════════════════════════╗" + RESET);
        if (ranking.isEmpty()) {
            linhaCaixa(DOURADO, "  Nenhum registro encontrado no ranking ainda.", 84);
        } else {
            for (String linha : ranking) {
                linhaCaixa(DOURADO, "  " + NEGRITO + linha + RESET, 84);
            }
        }
        System.out.println(DOURADO + "╚════════════════════════════════════════════════════════════════════════════════════╝" + RESET);
        scanner.nextLine();
        System.out.print(CINZA + "  Pressione ENTER para voltar ao menu..." + RESET);
        scanner.nextLine();
    }

    private static void imprimirRadarTerritorios(List<Territorio> territorios, Gangue minhaGangue) {
        System.out.println("\n" + CIANO + "╔══════════════════════════════ RADAR DE ALBUQUERQUE ══════════════════════════════╗" + RESET);
        for (Territorio t : territorios) {
            boolean dominado = t.getGangueDominante() != null
                    && t.getGangueDominante().getIdGangue() == minhaGangue.getIdGangue();
            String badge = dominado
                    ? VERDE_FORTE + "[✔ DOMINADO] " + RESET
                    : VERMELHO_FORTE + "[☠ RIVAL]   " + RESET;
            String dono = t.getGangueDominante() != null ? t.getGangueDominante().getNome() : "Neutro";
            String linha = String.format("  %s %s%-32s%s | %s", badge, NEGRITO, t.getNome(), RESET, dono);
            linhaCaixa(CIANO, linha, dominado ? 82 : 81);
        }
        System.out.println(CIANO + "╚══════════════════════════════════════════════════════════════════════════════════╝" + RESET);
    }

    private static int calcularRespeitoGanho(Territorio territorio) {
        int bonusGangueRival = (territorio.getGangueDominante() != null)
                ? territorio.getGangueDominante().getBonusAtaque()
                : 10;
        int id = territorio.getIdTerritorio();

        if (bonusGangueRival >= 14 || id >= 4) {
            return 12 + random.nextInt(5);
        } else if (bonusGangueRival >= 11 || id >= 2) {
            return 8 + random.nextInt(4);
        } else {
            return 5 + random.nextInt(4);
        }
    }

    private static int contarTerritoriosDominados(List<Territorio> territorios, Gangue gangueJogador) {
        int count = 0;
        for (Territorio t : territorios) {
            if (t.getGangueDominante() != null && t.getGangueDominante().getIdGangue() == gangueJogador.getIdGangue()) {
                count++;
            }
        }
        return count;
    }

    private static String obterPatente(int respeito) {
        if (respeito >= 50) return "👑 Dono de Albuquerque";
        if (respeito >= 30) return "💀 Chefão do Cartel";
        if (respeito >= 20) return "⭐ Tenente";
        if (respeito >= 10) return "🔫 Soldado";
        return "📦 Aviãozinho";
    }

    private static void abrirMercadoNegro(Scanner scanner, Jogador jogador) throws SQLException {
        arteMercadoNegro();
        System.out.println("\n" + DOURADO + "╔═══════════════════════════ MERCADO NEGRO (SAUL GOODMAN) ═══════════════════════════╗" + RESET);
        linhaCaixa(DOURADO, String.format("  Seu saldo limpo atual: %s$%.2f%s", VERDE_FORTE, jogador.getDinheiro(), RESET), 84);
        System.out.println(DOURADO + "╠════════════════════════════════════════════════════════════════════════════════════╣" + RESET);
        linhaCaixa(DOURADO, "  " + CIANO + "[1]" + RESET + " 🦺 Colete Balístico (+25 Vida Máxima imediata)              - " + VERDE_FORTE + "$300.00" + RESET, 84);
        linhaCaixa(DOURADO, "  " + CIANO + "[2]" + RESET + " 🍗 Balde Los Pollos (Cura +40 na mochila)                    - " + VERDE_FORTE + "$150.00" + RESET, 84);
        linhaCaixa(DOURADO, "  " + CIANO + "[3]" + RESET + " 💎 Cristal Azul (Buff 1.5x Dano por 2 turnos na mochila)      - " + VERDE_FORTE + "$400.00" + RESET, 84);
        linhaCaixa(DOURADO, "  " + VERMELHO_FORTE + "[0]" + RESET + " Voltar", 84);
        System.out.println(DOURADO + "╚════════════════════════════════════════════════════════════════════════════════════╝" + RESET);
        int escolha = lerOpcao(scanner, DOURADO + NEGRITO + "  ➤ Comprar item: " + RESET, 0, 3);
        if (escolha == 0) return;

        if (escolha == 1) {
            if (jogador.getDinheiro() >= 300) {
                jogador.setDinheiro(jogador.getDinheiro() - 300);
                jogador.setVidaMaxima(jogador.getVidaMaxima() + 25);
                jogador.setVidaAtual(jogador.getVidaAtual() + 25);
                registrarHistorico("Comprou Colete Balístico (+25 Vida Máx) com Saul Goodman.");
                System.out.println(VERDE_FORTE + "  ✔ Colete equipado! Vida máxima subiu para " + jogador.getVidaMaxima() + "." + RESET);
            } else {
                System.out.println(VERMELHO_FORTE + "  ✖ Dinheiro limpo insuficiente! Lave seu dinheiro sujo primeiro." + RESET);
            }
        } else if (escolha == 2) {
            if (jogador.getDinheiro() >= 150) {
                jogador.setDinheiro(jogador.getDinheiro() - 150);
                jogador.adicionarItem(new Item(1, "Balde do Los Pollos Hermanos", "CURA", 40, 0));
                dao.adicionarItemInventario(idJogadorBanco, 1);
                registrarHistorico("Comprou Balde Los Pollos no Mercado Negro.");
                System.out.println(VERDE_FORTE + "  ✔ Balde do Los Pollos adicionado à mochila!" + RESET);
            } else {
                System.out.println(VERMELHO_FORTE + "  ✖ Dinheiro limpo insuficiente! Lave seu dinheiro sujo primeiro." + RESET);
            }
        } else if (escolha == 3) {
            if (jogador.getDinheiro() >= 400) {
                jogador.setDinheiro(jogador.getDinheiro() - 400);
                jogador.adicionarItem(new Item(3, "Cristal Azul (Metanfetamina)", "BUFF_DANO", 2, 2));
                dao.adicionarItemInventario(idJogadorBanco, 3);
                registrarHistorico("Comprou Cristal Azul no Mercado Negro.");
                System.out.println(VERDE_FORTE + "  ✔ Cristal Azul adicionado à mochila!" + RESET);
            } else {
                System.out.println(VERMELHO_FORTE + "  ✖ Dinheiro limpo insuficiente! Lave seu dinheiro sujo primeiro." + RESET);
            }
        }
    }

    private static void verificarContraAtaqueRival(Scanner scanner, Jogador jogador, List<Territorio> territorios, List<Gangue> gangues) throws SQLException {
        List<Territorio> meusTerritorios = new ArrayList<>();
        for (Territorio t : territorios) {
            if (t.getGangueDominante().getIdGangue() == jogador.getGangue().getIdGangue()) {
                meusTerritorios.add(t);
            }
        }

        if (meusTerritorios.size() >= 2 && meusTerritorios.size() < territorios.size() && random.nextInt(100) < 40) {
            Territorio atacado = meusTerritorios.get(random.nextInt(meusTerritorios.size()));
            Gangue invasora = gangues.get(random.nextInt(gangues.size()));
            while (invasora.getIdGangue() == jogador.getGangue().getIdGangue()) {
                invasora = gangues.get(random.nextInt(gangues.size()));
            }

            System.out.println("\n" + VERMELHO_FORTE + NEGRITO + "╔══════════════════════════════ ALERTA DE CONTRA-ATAQUE ══════════════════════════════╗" + RESET);
            linhaCaixa(VERMELHO_FORTE + NEGRITO, "  🚨 A gangue " + invasora.getNome() + " está atacando: " + atacado.getNome() + "!", 85);
            System.out.println(VERMELHO_FORTE + NEGRITO + "╚═════════════════════════════════════════════════════════════════════════════════════╝" + RESET);
            System.out.println("  " + CIANO + "[1]" + RESET + " 🛡️ Defender o território agora");
            System.out.println("  " + AMARELO + "[2]" + RESET + " 🏳️ Abandonar o território para eles");
            int escolha = lerOpcao(scanner, DOURADO + NEGRITO + "  ➤ Decisão: " + RESET, 1, 2);

            if (escolha == 1) {
                Inimigo liderAtaque = new Inimigo(999, "Tenente de " + invasora.getNome(), 110, 17, atacado.getIdTerritorio());
                boolean defendeu = lutarContraInimigo(scanner, jogador, liderAtaque, atacado, false);
                if (defendeu && jogador.estaVivo()) {
                    int respeitoDefesa = invasora.getBonusAtaque() >= 14 ? 8 : 4;
                    System.out.println(VERDE_FORTE + "  ✔ Você repeliu o contra-ataque de " + invasora.getNome() + " e manteve " + atacado.getNome() + " (+" + respeitoDefesa + " Respeito)!" + RESET);
                    jogador.setNivelRespeito(jogador.getNivelRespeito() + respeitoDefesa);
                    registrarHistorico("Defendeu " + atacado.getNome() + " contra " + invasora.getNome() + ".");
                    dao.atualizarJogador(idJogadorBanco, jogador);
                } else if (jogador.estaVivo()) {
                    atacado.setGangueDominante(invasora);
                    dao.atualizarDonoTerritorio(atacado.getIdTerritorio(), invasora.getIdGangue());
                    registrarHistorico("Perdeu " + atacado.getNome() + " para " + invasora.getNome() + ".");
                    System.out.println(VERMELHO_FORTE + "  ✖ Você recuou e perdeu o controle de " + atacado.getNome() + "!" + RESET);
                }
            } else {
                atacado.setGangueDominante(invasora);
                dao.atualizarDonoTerritorio(atacado.getIdTerritorio(), invasora.getIdGangue());
                registrarHistorico("Abandonou " + atacado.getNome() + " para " + invasora.getNome() + ".");
                System.out.println(AMARELO + "  🏳️ Você abandonou " + atacado.getNome() + " para " + invasora.getNome() + "." + RESET);
            }
        }
    }

    private static void verificarEventoAleatorio(Jogador jogador) {
        int sorteio = random.nextInt(100) + 1;

        if (sorteio <= 25) {
            double suborno = Math.min(jogador.getDinheiro(), 100);
            if (suborno > 0) {
                jogador.setDinheiro(jogador.getDinheiro() - suborno);
                registrarHistorico("Pagou $" + suborno + " de suborno em blitz local.");
                digitarLento("\n" + VERMELHO_FORTE + "  🚨 BLITZ POLICIAL! Você pagou $" + suborno + " de suborno para passar sem problemas." + RESET, 12);
            } else {
                int dano = 18;
                jogador.setVidaAtual(Math.max(1, jogador.getVidaAtual() - dano));
                registrarHistorico("Fugiu de blitz sem suborno (-" + dano + " HP).");
                digitarLento("\n" + VERMELHO_FORTE + "  🚨 BLITZ POLICIAL! Sem dinheiro limpo para suborno, você fugiu trocando tiros (-" + dano + " de vida)." + RESET, 12);
            }
        } else if (sorteio <= 50) {
            double bonus = 150;
            jogador.setDinheiroSujo(jogador.getDinheiroSujo() + bonus);
            registrarHistorico("Encontrou carregamento extra (+$" + bonus + " sujos).");
            digitarLento("\n" + AMARELO + "  💰 CARREGAMENTO EXTRA! Um informante deixou $" + bonus + " em DINHEIRO SUJO escondidos no território!" + RESET, 12);
        }

        if (jogador.getDinheiroSujo() > 5000 && !avisoDeaAtivo) {
            avisoDeaAtivo = true;
            registrarHistorico("ALERTA DEA: Dinheiro sujo passou de $5.000!");
            System.out.println("\n" + VERMELHO_FORTE + NEGRITO + "╔═══════════════════════════════ ALERTA VERMELHO: DEA ═══════════════════════════════╗" + RESET);
            linhaCaixa(VERMELHO_FORTE + NEGRITO, String.format("  ⚠️  ATENÇÃO! Você acumulou $%.2f em DINHEIRO SUJO (passou de $5.000,00)!", jogador.getDinheiroSujo()), 82);
            linhaCaixa(VERMELHO_FORTE + NEGRITO, "  🚔 A DEA está monitorando suas movimentações financeiras em Albuquerque.", 82);
            linhaCaixa(VERMELHO_FORTE + NEGRITO, "  🧼 LAVE ESSE DINHEIRO NO LAVA-JATO A1A ANTES DA PRÓXIMA INVASÃO,", 82);
            linhaCaixa(VERMELHO_FORTE + NEGRITO, "     ou 40% DO SEU DINHEIRO SUJO SERÁ APREENDIDO!", 82);
            System.out.println(VERMELHO_FORTE + NEGRITO + "╚════════════════════════════════════════════════════════════════════════════════════╝" + RESET);
        }
    }

    private static boolean todosTerritoriosDominados(List<Territorio> territorios, Gangue gangueJogador) {
        for (Territorio t : territorios) {
            if (t.getGangueDominante() == null || t.getGangueDominante().getIdGangue() != gangueJogador.getIdGangue()) {
                return false;
            }
        }
        return true;
    }

    private static void imprimirTelaVitoriaFinal(Jogador jogador) {
        arteVitoriaFinal();
        System.out.println("\n" + DOURADO + NEGRITO + "╔══════════════════════════════════════════════════════════════════════════════╗" + RESET);
        linhaCaixa(DOURADO + NEGRITO, "                 IMPÉRIO CONQUISTADO • FIM DE JOGO (VITÓRIA)", 78);
        System.out.println(DOURADO + NEGRITO + "╠══════════════════════════════════════════════════════════════════════════════╣" + RESET);
        linhaCaixa(DOURADO + NEGRITO, "  Você derrotou todas as gangues rivais e agora é o DONO DE ALBUQUERQUE!", 78);
        linhaCaixa(DOURADO + NEGRITO, "  Não sobrou ninguém para desafiar o trono do cartel.", 78);
        System.out.println(DOURADO + NEGRITO + "╠══════════════════════════════════════════════════════════════════════════════╣" + RESET);
        linhaCaixa(DOURADO + NEGRITO, "  Chefe Supremo:    " + jogador.getNome(), 78);
        linhaCaixa(DOURADO + NEGRITO, "  Facção Vencedora: " + jogador.getGangue().getNome(), 78);
        linhaCaixa(DOURADO + NEGRITO, String.format("  Fortuna Limpa:    $%.2f", jogador.getDinheiro()), 78);
        linhaCaixa(DOURADO + NEGRITO, "  Respeito Total:   " + jogador.getNivelRespeito(), 78);
        System.out.println(DOURADO + NEGRITO + "╚══════════════════════════════════════════════════════════════════════════════╝" + RESET);
    }

    private static int lerOpcao(Scanner scanner, String mensagem, int min, int max) {
        while (true) {
            System.out.print(mensagem);
            if (scanner.hasNextInt()) {
                int valor = scanner.nextInt();
                if (valor >= min && valor <= max) {
                    return valor;
                }
            } else {
                scanner.next();
            }
            System.out.println(VERMELHO_FORTE + "  ✖ Opção inválida! Digite um número entre " + min + " e " + max + "." + RESET);
        }
    }

    private static boolean lutarContraInimigo(Scanner scanner, Jogador jogador, Inimigo inimigo, Territorio territorio, boolean conquistarAoVencer) throws SQLException {
        int vidaMaxInimigo = Math.max(50, inimigo.getVidaAtual());

        arteConfronto();
        System.out.println("\n" + VERMELHO_FORTE + NEGRITO + "╔══════════════════════════════════════════════════════════════════════╗" + RESET);
        linhaCaixa(VERMELHO_FORTE + NEGRITO, "  ⚔️  CONFRONTO EM: " + territorio.getNome().toUpperCase(), 70);
        linhaCaixa(VERMELHO_FORTE + NEGRITO, "  💀 ALVO: " + inimigo.getNome() + "  |  ❤️  VIDA: " + inimigo.getVidaAtual(), 70);
        System.out.println(VERMELHO_FORTE + NEGRITO + "╚══════════════════════════════════════════════════════════════════════╝" + RESET);

        while (jogador.estaVivo() && inimigo.estaVivo()) {
            System.out.println("\n" + CINZA + "────────────────────────────────────────────────────────────────────────" + RESET);
            System.out.printf("  %-22s %s (%3d/%3d)%n",
                    NEGRITO + jogador.getNome() + RESET,
                    gerarBarraVida(jogador.getVidaAtual(), jogador.getVidaMaxima()),
                    jogador.getVidaAtual(), jogador.getVidaMaxima());
            System.out.printf("  %-22s %s (%3d/%3d)%n",
                    VERMELHO_FORTE + inimigo.getNome() + RESET,
                    gerarBarraVida(inimigo.getVidaAtual(), vidaMaxInimigo),
                    Math.max(0, inimigo.getVidaAtual()), vidaMaxInimigo);
            System.out.println(CINZA + "────────────────────────────────────────────────────────────────────────" + RESET);
            System.out.println("  " + CIANO + "[1]" + RESET + " 🔫 Atacar   |   "
                    + ROXO + "[2]" + RESET + " 🎯 Tiro Certeiro (45% Crítico)   |   "
                    + CIANO + "[3]" + RESET + " 🎒 Mochila   |   "
                    + AMARELO + "[4]" + RESET + " 🏃 Fugir");

            int acao = lerOpcao(scanner, DOURADO + NEGRITO + "  ➤ Ação: " + RESET, 1, 4);

            if (acao == 1) {
                int bonusPatente = jogador.getNivelRespeito() / 15;
                int danoJogador = jogador.atacar() + bonusPatente;
                inimigo.setVidaAtual(inimigo.getVidaAtual() - danoJogador);
                System.out.println(VERDE_FORTE + "  💥 Você atacou " + inimigo.getNome() + " e causou " + danoJogador + " de dano!" + RESET);

                if (inimigo.estaVivo()) {
                    int danoInimigo = inimigo.atacar();
                    jogador.setVidaAtual(jogador.getVidaAtual() - danoInimigo);
                    System.out.println(VERMELHO_FORTE + "  🩸 " + inimigo.getNome() + " revidou e causou " + danoInimigo + " de dano!" + RESET);
                }
            } else if (acao == 2) {
                if (random.nextInt(100) < 45) {
                    int bonusPatente = jogador.getNivelRespeito() / 15;
                    int danoCritico = (int) Math.round((jogador.atacar() + bonusPatente) * 1.6);
                    inimigo.setVidaAtual(inimigo.getVidaAtual() - danoCritico);
                    System.out.println(DOURADO + NEGRITO + "  🎯 TIRO CERTEIRO! Dano crítico de " + danoCritico + " em " + inimigo.getNome() + "!" + RESET);
                } else {
                    System.out.println(AMARELO + "  💨 Você errou o tiro certeiro e perdeu a abertura!" + RESET);
                }

                if (inimigo.estaVivo()) {
                    int danoInimigo = inimigo.atacar();
                    jogador.setVidaAtual(jogador.getVidaAtual() - danoInimigo);
                    System.out.println(VERMELHO_FORTE + "  🩸 " + inimigo.getNome() + " revidou e causou " + danoInimigo + " de dano!" + RESET);
                }
            } else if (acao == 3) {
                abrirMochila(scanner, jogador);
            } else {
                System.out.println(AMARELO + "  🏃 Você recuou do confronto!" + RESET);
                dao.atualizarJogador(idJogadorBanco, jogador);
                return false;
            }
        }

        if (jogador.estaVivo() && !inimigo.estaVivo()) {
            if (conquistarAoVencer) {
                int respeitoGanho = calcularRespeitoGanho(territorio);
                String gangueDerrotada = (territorio.getGangueDominante() != null) ? territorio.getGangueDominante().getNome() : "Rival";

                arteConquista();
                System.out.println("\n" + VERDE_FORTE + NEGRITO + "  🏆 VITÓRIA! Você derrotou " + inimigo.getNome() + " (" + gangueDerrotada + ") e dominou " + territorio.getNome() + "!" + RESET);
                System.out.println(AMARELO + "  💵 Saque obtido: +$" + String.format("%.2f", territorio.getRecompensaDinheiro()) + " em DINHEIRO SUJO (lave no Lava-Jato A1A!)" + RESET);
                System.out.println(CIANO + "  ⭐ Respeito ganho: +" + respeitoGanho + " (Total: " + (jogador.getNivelRespeito() + respeitoGanho) + ")" + RESET);

                territorio.setGangueDominante(jogador.getGangue());
                jogador.setDinheiroSujo(jogador.getDinheiroSujo() + territorio.getRecompensaDinheiro());
                jogador.setNivelRespeito(jogador.getNivelRespeito() + respeitoGanho);
                registrarHistorico("Dominou " + territorio.getNome() + " (+$" + territorio.getRecompensaDinheiro() + " sujos).");

                sortearLootTerritorio(jogador, territorio);
                verificarEventoAleatorio(jogador);

                dao.atualizarDonoTerritorio(territorio.getIdTerritorio(), jogador.getGangue().getIdGangue());
                dao.atualizarJogador(idJogadorBanco, jogador);
            } else {
                System.out.println(VERDE_FORTE + "  ✔ Você eliminou " + inimigo.getNome() + "!" + RESET);
            }
            return true;
        }
        return false;
    }

    private static void sortearLootTerritorio(Jogador jogador, Territorio territorio) throws SQLException {
        int chance = random.nextInt(100) + 1;

        if (territorio.getIdTerritorio() == 2) {
            if (chance <= 50) {
                jogador.adicionarItem(new Item(1, "Balde do Los Pollos Hermanos", "CURA", 40, 0));
                dao.adicionarItemInventario(idJogadorBanco, 1);
            } else {
                System.out.println(AMARELO + "  Nenhum item encontrado na cozinha do Los Pollos desta vez." + RESET);
            }
        } else if (territorio.getIdTerritorio() == 3) {
            if (chance <= 10) {
                jogador.adicionarItem(new Item(3, "Cristal Azul (Metanfetamina)", "BUFF_DANO", 2, 2));
                dao.adicionarItemInventario(idJogadorBanco, 3);
            } else if (chance <= 30) {
                jogador.adicionarItem(new Item(2, "Chá de Camomila da Lydia", "CURA", 25, 0));
                dao.adicionarItemInventario(idJogadorBanco, 2);
            } else {
                System.out.println(AMARELO + "  Nenhum item encontrado no laboratório subterrâneo desta vez." + RESET);
            }
        } else {
            if (chance <= 45) {
                jogador.adicionarItem(new Item(4, "Cantil do Deserto", "CURA", 30, 0));
                dao.adicionarItemInventario(idJogadorBanco, 4);
            }
        }
    }

    private static void abrirMochila(Scanner scanner, Jogador jogador) {
        List<Item> mochila = jogador.getInventario();
        if (mochila.isEmpty()) {
            System.out.println(AMARELO + "  [!] Sua mochila está vazia!" + RESET);
            return;
        }
        System.out.println("\n" + CIANO + "╔════════════════════════════ MOCHILA ════════════════════════════╗" + RESET);
        for (int i = 0; i < mochila.size(); i++) {
            linhaCaixa(CIANO, "  " + DOURADO + "[" + (i + 1) + "]" + RESET + " " + NEGRITO + mochila.get(i).getNome() + RESET, 65);
        }
        linhaCaixa(CIANO, "  " + VERMELHO_FORTE + "[0]" + RESET + " Voltar", 65);
        System.out.println(CIANO + "╚═════════════════════════════════════════════════════════════════╝" + RESET);
        int escolha = lerOpcao(scanner, DOURADO + NEGRITO + "  ➤ Escolha o item para usar: " + RESET, 0, mochila.size());
        if (escolha > 0) {
            jogador.usarItem(escolha - 1);
        }
    }

    private static void linhaCaixa(String corBorda, String conteudo, int larguraInterna) {
        String limpo = conteudo.replaceAll("\u001B\\[[;\\d]*m", "").replace("\uFE0F", "");
        double larguraVisual = 0.0;
        for (int i = 0; i < limpo.length(); ) {
            int cp = limpo.codePointAt(i);
            if (cp >= 0x1F300) {
                larguraVisual += 1.5;
            } else {
                larguraVisual += 1.0;
            }
            i += Character.charCount(cp);
        }
        int espacos = Math.max(0, (int) Math.floor(larguraInterna - larguraVisual));
        StringBuilder preenchimento = new StringBuilder();
        for (int i = 0; i < espacos; i++) {
            preenchimento.append(" ");
        }
        System.out.println(corBorda + "║" + RESET + conteudo + preenchimento.toString() + corBorda + "║" + RESET);
    }

    private static void digitarLento(String texto, int atrasoMs) {
        for (char c : texto.toCharArray()) {
            System.out.print(c);
            try {
                Thread.sleep(atrasoMs);
            } catch (InterruptedException ignored) {}
        }
        System.out.println();
    }

    private static void animarCarregamento(String acao) {
        System.out.print("\n" + DOURADO + "  ⏳ " + acao + " " + RESET + VERDE_FORTE);
        for (int i = 0; i < 16; i++) {
            System.out.print("█");
            try {
                Thread.sleep(30);
            } catch (InterruptedException ignored) {}
        }
        System.out.println(" ✔" + RESET);
    }

    private static void imprimirTelaInicial() {
        String CINZA_OSSO = "\u001B[38;2;175;175;180m";
        String SOMBRA     = "\u001B[38;2;95;95;105m";
        String BRANCO     = "\u001B[97m";
        String FUMACA     = "\u001B[38;2;0;220;255m";
        String TRAILER    = "\u001B[38;2;235;200;130m";
        String FAIXA      = "\u001B[38;2;200;110;40m";
        String VERDE      = "\u001B[38;2;0;230;130m";
        String CINZA      = "\u001B[90m";
        String DOURADO    = "\u001B[38;2;255;215;0m";

        String[] caveira = {
                "              " + SOMBRA + "..:::////XXXXXXXX\\\\\\\\\\\\:::.." + RESET + "              ",
                "          " + SOMBRA + ".::///XXX" + CINZA_OSSO + "################" + SOMBRA + "XXX\\\\\\::." + RESET + "          ",
                "        " + SOMBRA + ".://XX" + CINZA_OSSO + "####////\\\\\\\\////\\\\\\\\####" + SOMBRA + "XX\\\\:." + RESET + "        ",
                "      " + SOMBRA + ".://X" + CINZA_OSSO + "###///XXXX\\\\\\\\////XXXX\\\\\\###" + SOMBRA + "X\\\\:." + RESET + "      ",
                "     " + SOMBRA + ".//X" + CINZA_OSSO + "###//XX" + SOMBRA + "::::::::::::::" + CINZA_OSSO + "XX\\\\###" + SOMBRA + "X\\\\." + RESET + "     ",
                "    " + SOMBRA + ".//X" + CINZA_OSSO + "##//XX" + SOMBRA + "::" + CINZA_OSSO + "####\\\\//####" + SOMBRA + "::" + CINZA_OSSO + "XX\\\\##" + SOMBRA + "X\\\\." + RESET + "    ",
                "    " + SOMBRA + "//X" + CINZA_OSSO + "##//XX" + SOMBRA + ":" + CINZA_OSSO + "###/        \\###" + SOMBRA + ":" + CINZA_OSSO + "XX\\\\##" + SOMBRA + "X\\\\" + RESET + "    ",
                "   " + SOMBRA + "//X" + CINZA_OSSO + "##/        \\##/          \\##/\\##" + SOMBRA + "X\\\\" + RESET + "   ",
                "   " + SOMBRA + "//X" + CINZA_OSSO + "#|          |#/            \\#|\\##" + SOMBRA + "X\\\\" + RESET + "   ",
                "   " + SOMBRA + "//X" + CINZA_OSSO + "#|          |#\\            /#|/##" + SOMBRA + "X\\\\" + RESET + "   ",
                "   " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\        /##\\          /##//##" + SOMBRA + "X//" + RESET + "   ",
                "    " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\\\XX/###/  /\\  \\###\\XX//##" + SOMBRA + "X//" + RESET + "    ",
                "     " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\\\XX##/  /  \\  \\##XX//##" + SOMBRA + "X//" + RESET + "     ",
                "      " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\\\XX#|  /    \\  |#XX//##" + SOMBRA + "X//" + RESET + "      ",
                "       " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\\\X#|_/      \\_|#X//##" + SOMBRA + "X//" + RESET + "       ",
                "        " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\\\XXXXXXXXXXXXXXXX//##" + SOMBRA + "X//" + RESET + "        ",
                "         " + SOMBRA + "\\\\X" + CINZA_OSSO + "##" + BRANCO + "U  U  U  U  U  U" + CINZA_OSSO + "##" + SOMBRA + "X//" + RESET + "         ",
                "          " + SOMBRA + "\\\\X" + CINZA_OSSO + "#" + BRANCO + "▀▀ ▀▀ ▀▀ ▀▀ ▀▀ ▀▀" + CINZA_OSSO + "#" + SOMBRA + "X//" + RESET + "          ",
                "           " + SOMBRA + "\\\\X" + CINZA_OSSO + "##/            \\##" + SOMBRA + "X//" + RESET + "           ",
                "            " + SOMBRA + "\\\\X" + CINZA_OSSO + "#|              |#" + SOMBRA + "X//" + RESET + "            ",
                "             " + SOMBRA + "\\\\X" + CINZA_OSSO + "|              |" + SOMBRA + "X//" + RESET + "             ",
                "              " + SOMBRA + "\\\\X" + CINZA_OSSO + "|            |" + SOMBRA + "X//" + RESET + "              ",
                "               " + SOMBRA + "\\\\X" + CINZA_OSSO + "\\          /" + SOMBRA + "X//" + RESET + "               ",
                "                " + SOMBRA + "\\\\X" + CINZA_OSSO + "#" + BRANCO + "▄▄ ▄▄ ▄▄ ▄▄" + CINZA_OSSO + "#" + SOMBRA + "X//" + RESET + "                ",
                "                 " + SOMBRA + "\\\\X" + CINZA_OSSO + "##########" + SOMBRA + "X//" + RESET + "                 ",
                "                  " + SOMBRA + "'::\\\\XXXXXX//::'" + RESET + "                  "
        };

        // Bordas esquerda e direita calibradas para formar um retângulo perfeitamente reto
        String[] banner = {
                "     ╔═══════════════════════════════════════════════════════════════════════════════════════════════════════════╗",
                "      ║  ██████╗ ███████╗   ███████╗ █████╗ ██╗      █████╗ ███╗   ███╗ █████╗ ███╗   ██╗ ██████╗ █████╗ ███████╗   ║",
                "       ║ ██╔═══██╗██╔════╝   ██╔════╝██╔══██╗██║     ██╔══██╗████╗ ████║██╔══██╗████╗  ██║██╔════╝██╔══██╗██╔════╝   ║",
                "        ║ ██║   ██║███████╗   ███████╗███████║██║     ███████║██╔████╔██║███████║██╔██╗ ██║██║     ███████║███████╗    ║",
                "        ║ ██║   ██║╚════██║   ╚════██║██╔══██║██║     ██╔══██║██║╚██╔╝██║██╔══██║██║╚██╗██║██║     ██╔══██║╚════██║    ║",
                "        ║ ╚██████╔╝███████║   ███████║██║  ██║███████╗██║  ██║██║ ╚═╝ ██║██║  ██║██║ ╚████║╚██████╗██║  ██║███████║     ║",
                "       ║  ╚═════╝ ╚══════╝   ╚══════╝╚═╝  ╚═╝╚══════╝╚═╝  ╚═╝╚═╝     ╚═╝╚═╝  ╚═╝╚═╝  ╚═══╝ ╚═════╝╚═╝  ╚═╝╚══════╝      ║",
                "       ╠═══════════════════════════════════════════════════════════════════════════════════════════════════════════╣",
                "       ║          [35 Br]   GUERRA DE TERRITÓRIOS: ALBUQUERQUE   [56 Ba]   •   99.1% DE PUREZA                         ║",
                "     ╚═══════════════════════════════════════════════════════════════════════════════════════════════════════════╝"
        };

        // Degradê monocromático: preto/chumbo escuro -> cinza -> branco
        String[] degrade = {
                "\u001B[38;2;45;45;50m",
                "\u001B[38;2;70;70;75m",
                "\u001B[38;2;95;95;102m",
                "\u001B[38;2;125;125;132m",
                "\u001B[38;2;155;155;162m",
                "\u001B[38;2;185;185;192m",
                "\u001B[38;2;210;210;215m",
                "\u001B[38;2;230;230;235m",
                "\u001B[38;2;245;245;248m",
                "\u001B[38;2;255;255;255m"
        };

        // Caminhãozinho compacto
        String[] trailer = {
                FUMACA  + "                   (  ) ( )" + RESET,
                TRAILER + "      .-----------'" + CINZA + "|__|" + TRAILER + "'-----------." + RESET,
                TRAILER + "     /  _______________________   \\" + RESET,
                TRAILER + "    |  | " + VERDE + NEGRITO + "[1] NOVO JOGO" + RESET + TRAILER + "         |   \\___" + RESET,
                TRAILER + "    |  | " + VERDE + NEGRITO + "[2] CARREGAR / SAVES" + RESET + TRAILER + "  |   |" + FUMACA + "[]" + TRAILER + "\\" + RESET,
                FAIXA   + "    |==|=======================|======|" + RESET,
                CINZA   + "    '-----( O )-------------( O )-----'" + RESET
        };

        System.out.println();
        for (int i = 0; i < caveira.length; i++) {
            String direita = "";

            if (i >= 1 && i <= 10) {
                int idxBanner = i - 1;
                direita = NEGRITO + degrade[idxBanner] + banner[idxBanner] + RESET;
            }
            else if (i >= 14 && i <= 20) {
                int idxTrailer = i - 14;
                direita = "                           " + trailer[idxTrailer];
            }

            System.out.println(caveira[i] + direita);
        }

        System.out.println("                                                                      " + DOURADO + NEGRITO + "+------------------------------------------------+" + RESET);
        System.out.print("                                                                      " + DOURADO + NEGRITO + "|  ➤ ESCOLHA UMA OPÇÃO [1 ou 2]: " + RESET);
    }

    private static void arteConfronto() {
        System.out.println();
        System.out.println(CINZA + NEGRITO + "                 (  )  ) )  ( " + RESET);
        System.out.println("   " + DOURADO + NEGRITO + "[███]" + VERMELHO_FORTE + "=≡*   " + CINZA + "( (   )  ) )  " + VERMELHO_FORTE + NEGRITO + ",_______________________________________" + RESET);
        System.out.println(VERMELHO_FORTE + NEGRITO + "                       |_________________,----------._ [____]  \"\"-,__  __....-----=====" + RESET);
        System.out.println(VERMELHO_FORTE + NEGRITO + "                                      (_(||||||||||||)___________/   \"\"                |" + RESET);
        System.out.println(VERMELHO_FORTE + NEGRITO + "                                         `----------'        [ ))\"-,                   |" + RESET);
        System.out.println(VERMELHO_FORTE + NEGRITO + "                                                              \"\"    `,  _,--....___    |" + RESET);
        System.out.println(VERMELHO_FORTE + NEGRITO + "                                                                      `/           \"\"\"\"" + RESET);
        System.out.println();
    }

    private static void arteMercadoNegro() {
        String[] arte = {
                "                        .-------.",
                "                   .----'-------'----.",
                "                   |  [SAUL GOODMAN]  |    \"Melhor ligar para o Saul!\"",
                "                   |  $$$  $$$  $$$   |       Mercado Negro & Lavagem",
                "                   |__________________|"
        };
        System.out.println(DOURADO + NEGRITO);
        for (String linha : arte) System.out.println(linha);
        System.out.println(RESET);
    }

    private static void arteMedico() {
        String[] arte = {
                "                     [ + ]",
                "                 .-----------.",
                "                |   _     _   |",
                "                |  | |___| |  |        [ CLÍNICA CLANDESTINA ]",
                "                |  |  ___  |  |      \"Sem perguntas. Só dinheiro.\"",
                "                |  |_|   |_|  |",
                "                 '-----------'"
        };
        System.out.println(VERDE_FORTE + NEGRITO);
        for (String linha : arte) System.out.println(linha);
        System.out.println(RESET);
    }

    private static void arteConquista() {
        String[] arte = {
                "                   |\\_______________ (_____\\\\______________",
                "           HH======#H###############H#######################",
                "                   ' ~\"\"\"\"\"\"\"\"\"\"\"\"\"\"`##(_))#H\\\"\"\"\"\"Y########",
                "                                     ))    \\#H\\       `\"Y###",
                "                                     \"      }#H)"
        };
        System.out.println(CIANO + NEGRITO);
        for (String linha : arte) System.out.println(linha);
        System.out.println(RESET);
    }

    private static void arteVitoriaFinal() {
        String[] arte = {
                "                         _.+._",
                "                       (^\\/^\\/^)",
                "                        \\@*@*@/",
                "                        {_____}",
                "           .-------------------------------.",
                "           |   REI DO CARTEL DE ALBUQUERQUE |",
                "           '-------------------------------'"
        };
        System.out.println(DOURADO + NEGRITO);
        for (String linha : arte) System.out.println(linha);
        System.out.println(RESET);
    }

    private static void arteGameOver() {
        String CINZA_OSSO = "\u001B[38;2;175;175;180m";
        String SOMBRA     = "\u001B[38;2;95;95;105m";
        String BRANCO     = "\u001B[97m";

        String[] arte = {
                "                  " + SOMBRA + "..:::////XXXXXXXX\\\\\\\\\\\\:::.." + RESET,
                "              " + SOMBRA + ".::///XXX" + CINZA_OSSO + "################" + SOMBRA + "XXX\\\\\\::." + RESET,
                "            " + SOMBRA + ".://XX" + CINZA_OSSO + "####////\\\\\\\\////\\\\\\\\####" + SOMBRA + "XX\\\\:." + RESET,
                "          " + SOMBRA + ".://X" + CINZA_OSSO + "###///XXXX\\\\\\\\////XXXX\\\\\\###" + SOMBRA + "X\\\\:." + RESET + "      " + VERMELHO_FORTE + NEGRITO + " ██████╗  █████╗ ███╗   ███╗███████╗" + RESET,
                "         " + SOMBRA + ".//X" + CINZA_OSSO + "###//XX" + SOMBRA + "::::::::::::::" + CINZA_OSSO + "XX\\\\###" + SOMBRA + "X\\\\.     " + VERMELHO_FORTE + NEGRITO + "██╔════╝ ██╔══██╗████╗ ████║██╔════╝" + RESET,
                "        " + SOMBRA + ".//X" + CINZA_OSSO + "##//XX" + SOMBRA + "::" + CINZA_OSSO + "####\\\\//####" + SOMBRA + "::" + CINZA_OSSO + "XX\\\\##" + SOMBRA + "X\\\\.    " + VERMELHO_FORTE + NEGRITO + "██║  ███╗███████║██╔████╔██║█████╗  " + RESET,
                "        " + SOMBRA + "//X" + CINZA_OSSO + "##//XX" + SOMBRA + ":" + CINZA_OSSO + "###/        \\###" + SOMBRA + ":" + CINZA_OSSO + "XX\\\\##" + SOMBRA + "X\\\\    " + VERMELHO_FORTE + NEGRITO + "██║   ██║██╔══██║██║╚██╔╝██║██╔══╝  " + RESET,
                "       " + SOMBRA + "//X" + CINZA_OSSO + "##/        \\##/          \\##/\\##" + SOMBRA + "X\\\\   " + VERMELHO_FORTE + NEGRITO + "╚██████╔╝██║  ██║██║ ╚═╝ ██║███████╗" + RESET,
                "       " + SOMBRA + "//X" + CINZA_OSSO + "#|          |#/            \\#|\\##" + SOMBRA + "X\\\\   " + VERMELHO_FORTE + NEGRITO + " ╚═════╝ ╚═╝  ╚═╝╚═╝     ╚═╝╚══════╝" + RESET,
                "       " + SOMBRA + "//X" + CINZA_OSSO + "#|          |#\\            /#|/##" + SOMBRA + "X\\\\" + RESET,
                "       " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\        /##\\          /##//##" + SOMBRA + "X//    " + VERMELHO_FORTE + NEGRITO + " ██████╗ ██╗   ██╗███████╗██████╗ " + RESET,
                "        " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\\\XX/###/  /\\  \\###\\XX//##" + SOMBRA + "X//     " + VERMELHO_FORTE + NEGRITO + "██╔═══██╗██║   ██║██╔════╝██╔══██╗" + RESET,
                "         " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\\\XX##/  /  \\  \\##XX//##" + SOMBRA + "X//      " + VERMELHO_FORTE + NEGRITO + "██║   ██║██║   ██║█████╗  ██████╔╝" + RESET,
                "          " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\\\XX#|  /    \\  |#XX//##" + SOMBRA + "X//       " + VERMELHO_FORTE + NEGRITO + "██║   ██║╚██╗ ██╔╝██╔══╝  ██╔══██╗" + RESET,
                "           " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\\\X#|_/      \\_|#X//##" + SOMBRA + "X//        " + VERMELHO_FORTE + NEGRITO + "╚██████╔╝ ╚████╔╝ ███████╗██║  ██║" + RESET,
                "            " + SOMBRA + "\\\\X" + CINZA_OSSO + "##\\\\XXXXXXXXXXXXXXXX//##" + SOMBRA + "X//          " + VERMELHO_FORTE + NEGRITO + "╚═════╝   ╚═══╝  ╚══════╝╚═╝  ╚═╝" + RESET,
                "             " + SOMBRA + "\\\\X" + CINZA_OSSO + "##" + BRANCO + "U  U  U  U  U  U" + CINZA_OSSO + "##" + SOMBRA + "X//" + RESET,
                "              " + SOMBRA + "\\\\X" + CINZA_OSSO + "#" + BRANCO + "▀▀ ▀▀ ▀▀ ▀▀ ▀▀ ▀▀" + CINZA_OSSO + "#" + SOMBRA + "X//        "     + VERMELHO_FORTE + NEGRITO + "[  V O C Ê   M O R R E U  ]" + RESET,
                "               " + SOMBRA + "\\\\X" + CINZA_OSSO + "##/            \\##" + SOMBRA + "X//" + RESET,
                "                 " + SOMBRA + "\\\\X" + CINZA_OSSO + "#|              |#" + SOMBRA + "X//" + RESET,
                "                 " + SOMBRA + "\\\\X" + CINZA_OSSO + "|              |" + SOMBRA + "X//" + RESET,
                "                  " + SOMBRA + "\\\\X" + CINZA_OSSO + "|            |" + SOMBRA + "X//" + RESET,
                "                   " + SOMBRA + "\\\\X" + CINZA_OSSO + "\\          /" + SOMBRA + "X//" + RESET,
                "                    " + SOMBRA + "\\\\X" + CINZA_OSSO + "#" + BRANCO + "▄▄ ▄▄ ▄▄ ▄▄" + CINZA_OSSO + "#" + SOMBRA + "X//" + RESET,
                "                     " + SOMBRA + "\\\\X" + CINZA_OSSO + "##########" + SOMBRA + "X//" + RESET,
                "                      " + SOMBRA + "'::\\\\XXXXXX//::'" + RESET
        };

        System.out.println();
        for (String linha : arte) {
            System.out.println(linha);
        }
        System.out.println();
    }

    private static String gerarBarraVida(int atual, int maxima) {
        int blocos = 12;
        int preenchidos = (int) Math.round(((double) Math.max(0, atual) / maxima) * blocos);
        String cor = atual > maxima * 0.5 ? VERDE_FORTE : (atual > maxima * 0.25 ? AMARELO : VERMELHO_FORTE);
        StringBuilder sb = new StringBuilder(cor + "[");
        for (int i = 0; i < blocos; i++) {
            sb.append(i < preenchidos ? "█" : "░");
        }
        sb.append("]" + RESET);
        return sb.toString();
    }
}