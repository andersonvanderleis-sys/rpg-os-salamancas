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
    private static final String BRANCO = "\u001B[97m";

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

                    int totalLinhasSave = saves.size() + 2;
                    int passoSave = 0;
                    System.out.println("\n" + corDegradeCaixa(passoSave++, totalLinhasSave) + "╔════════════════════════════════ SAVES DISPONÍVEIS ═══════════════════════════════╗" + RESET);
                    for (int i = 0; i < saves.size(); i++) {
                        Jogador s = saves.get(i);
                        String linhaSave = String.format("  %s[%d]%s %s%-18s%s | %s%-22s%s | $%7.2f | Resp: %d",
                                DOURADO, (i + 1), RESET,
                                NEGRITO, s.getNome(), RESET,
                                CIANO, s.getGangue().getNome(), RESET,
                                s.getDinheiro(), s.getNivelRespeito());
                        linhaCaixa(corDegradeCaixa(passoSave++, totalLinhasSave), linhaSave, 82);
                    }
                    linhaCaixa(corDegradeCaixa(passoSave++, totalLinhasSave), "  " + VERMELHO_FORTE + "[0]" + RESET + " Cancelar e criar Novo Jogo", 82);
                    System.out.println(corDegradeCaixa(passoSave, totalLinhasSave) + "╚══════════════════════════════════════════════════════════════════════════════════╝" + RESET);

                    int escolhaSave = lerOpcao(scanner, BRANCO + NEGRITO + "  > Selecione o save: " + RESET, 0, saves.size());
                    scanner.nextLine();

                    if (escolhaSave == 0) {
                        break;
                    }

                    Jogador saveSelecionado = saves.get(escolhaSave - 1);
                    System.out.println("\n  " + VERDE_FORTE + "[1]" + RESET + " ▶️  Carregar e Jogar com " + NEGRITO + saveSelecionado.getNome() + RESET);
                    System.out.println("  " + VERMELHO_FORTE + "[2]" + RESET + " 🗑️  Apagar este save permanentemente");
                    System.out.println("  " + CINZA + "[0]" + RESET + " Voltar");
                    int acaoSave = lerOpcao(scanner, BRANCO + NEGRITO + "  > Ação: " + RESET, 0, 2);
                    scanner.nextLine();

                    if (acaoSave == 1) {
                        jogador = saveSelecionado;
                        idJogadorBanco = jogador.getId();
                        dao.carregarInventarioJogador(idJogadorBanco, jogador);
                        avisoDeaAtivo = jogador.getDinheiroSujo() > 700;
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
                System.out.print("\n" + BRANCO + NEGRITO + "  > Digite o nome do seu personagem: " + RESET);
                String nomeJogador = scanner.nextLine();
                if (nomeJogador.trim().isEmpty()) {
                    nomeJogador = "Salamanca";
                }

                int totalLinhasGangue = gangues.size() + 1;
                int passoGangue = 0;
                System.out.println("\n" + corDegradeCaixa(passoGangue++, totalLinhasGangue) + "╔══════════════════════════════ ESCOLHA SUA GANGUE ══════════════════════════════╗" + RESET);
                for (int i = 0; i < gangues.size(); i++) {
                    Gangue g = gangues.get(i);
                    String linha = String.format("  %s[%d]%s %s%-27s%s | Ataque: %s+%2d%s | Caixa Inicial: %s$%6.2f%s",
                            CIANO, (i + 1), RESET,
                            NEGRITO, g.getNome(), RESET,
                            VERMELHO_FORTE, g.getBonusAtaque(), RESET,
                            VERDE_FORTE, g.getDinheiroInicial(), RESET);
                    linhaCaixa(corDegradeCaixa(passoGangue++, totalLinhasGangue), linha, 80);
                }
                System.out.println(corDegradeCaixa(passoGangue, totalLinhasGangue) + "╚════════════════════════════════════════════════════════════════════════════════╝" + RESET);

                int escolhaGangue = lerOpcao(scanner, BRANCO + NEGRITO + "  > Opção: " + RESET, 1, gangues.size()) - 1;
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

                int totalStatus = 14;
                int pStatus = 0;
                System.out.println("\n" + corDegradeCaixa(pStatus++, totalStatus) + "╔═══════════════════════════════════ STATUS DO CARTEL ═══════════════════════════════════╗" + RESET);
                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), String.format("  Chefe:    %s%-24s%s  Patente:%s%s%s",
                        NEGRITO, jogador.getNome(), RESET, DOURADO, patente, RESET), 88);
                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), String.format("  Domínio:  %s%d/%d territórios%s           Mochila: %s%d item(ns)%s",
                        VERDE_FORTE, dominados, territorios.size(), RESET, AMARELO, jogador.getInventario().size(), RESET), 88);

                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), String.format("  Vida:     %s (%3d/%3d)",
                        gerarBarraVida(jogador.getVidaAtual(), jogador.getVidaMaxima()), jogador.getVidaAtual(), jogador.getVidaMaxima()), 88);
                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), String.format("  Limpo:    %s$%-12.2f%s             Respeito: %s%d%s",
                        VERDE_FORTE, jogador.getDinheiro(), RESET, CIANO, jogador.getNivelRespeito(), RESET), 88);

                String alertaSujo = jogador.getDinheiroSujo() > 700
                        ? VERMELHO_FORTE + NEGRITO + "(⚠️ RADAR DEA! Lave antes de invadir!)" + RESET
                        : "(Lave no Lava-Jato A1A!)";
                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), String.format("  Sujo:     %s$%-12.2f%s             %s",
                        AMARELO, jogador.getDinheiroSujo(), RESET, alertaSujo), 88);

                System.out.println(corDegradeCaixa(pStatus++, totalStatus) + "╠════════════════════════════════════════ AÇÕES ═════════════════════════════════════════╣" + RESET);
                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), "  " + CIANO + "[1]" + RESET + " 🔫 Invadir Território (Ganha Dinheiro Sujo)", 88);
                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), "  " + CIANO + "[2]" + RESET + " 🎒 Abrir Mochila (Usar Item)", 88);
                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), "  " + CIANO + "[3]" + RESET + " 💉 Médico Clandestino (Recuperar Vida Total - " + VERDE + "$200 Limpo" + RESET + ")", 88);
                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), "  " + CIANO + "[4]" + RESET + " 💼 Mercado Negro (Saul Goodman - Usa Dinheiro Limpo)", 88);
                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), "  " + CIANO + "[5]" + RESET + " 🏆 Ranking dos Chefões de Albuquerque", 88);
                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), "  " + CIANO + "[6]" + RESET + " 🧼 Lavar Dinheiro (Lava-Jato A1A - Taxa 25%)", 88);
                linhaCaixa(corDegradeCaixa(pStatus++, totalStatus), "  " + VERMELHO_FORTE + "[0]" + RESET + " 💾 Salvar e Sair do Jogo", 88);
                System.out.println(corDegradeCaixa(pStatus, totalStatus) + "╚════════════════════════════════════════════════════════════════════════════════════════╝" + RESET);

                int opcao = lerOpcao(scanner, BRANCO + NEGRITO + "  > Escolha uma ação: " + RESET, 0, 6);

                if (opcao == 1) {
                    if (avisoDeaAtivo && jogador.getDinheiroSujo() > 700) {
                        double confiscado = jogador.getDinheiroSujo() * 0.40;
                        jogador.setDinheiroSujo(jogador.getDinheiroSujo() - confiscado);
                        avisoDeaAtivo = false;
                        dao.atualizarJogador(idJogadorBanco, jogador);
                        registrarHistorico(String.format("DEA apreendeu $%.2f (40%%) antes da invasão!", confiscado));

                        System.out.println("\n" + VERMELHO_FORTE + NEGRITO + "╔═══════════════════════════ OPERAÇÃO DA DEA (APREENSÃO) ══════════════════════════╗" + RESET);
                        linhaCaixa(VERMELHO_FORTE + NEGRITO, "  🚔 VOCÊ IGNOROU O ALERTA E SAIU PARA INVADIR COM MAIS DE $700 SUJOS!", 82);
                        linhaCaixa(VERMELHO_FORTE + NEGRITO, String.format("  💸 A DEA interceptou seu caixa e apreendeu 40%%: -$%.2f (Restou: $%.2f)", confiscado, jogador.getDinheiroSujo()), 82);
                        System.out.println(VERMELHO_FORTE + NEGRITO + "╚══════════════════════════════════════════════════════════════════════════════════╝" + RESET);
                    } else if (jogador.getDinheiroSujo() <= 700) {
                        avisoDeaAtivo = false;
                    }

                    int totalAlvos = territorios.size() + 2;
                    int pAlvo = 0;
                    System.out.println("\n" + corDegradeCaixa(pAlvo++, totalAlvos) + "╔═════════════════════════════ ESCOLHA O ALVO DA INVASÃO ═════════════════════════════╗" + RESET);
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
                        linhaCaixa(corDegradeCaixa(pAlvo++, totalAlvos), linhaAlvo, 85);
                    }
                    linhaCaixa(corDegradeCaixa(pAlvo++, totalAlvos), "  " + VERMELHO_FORTE + "[0]" + RESET + " Voltar", 85);
                    System.out.println(corDegradeCaixa(pAlvo, totalAlvos) + "╚═════════════════════════════════════════════════════════════════════════════════════╝" + RESET);

                    int escolhaTerritorio = lerOpcao(scanner, BRANCO + NEGRITO + "  > Alvo: " + RESET, 0, territorios.size());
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
        System.out.println("\n" + corDegradeCaixa(0, 3) + "╔═══════════════════════════ LAVA-JATO A1A (LAVAGEM) ════════════════════════════╗" + RESET);
        linhaCaixa(corDegradeCaixa(1, 3), String.format("  💰 Dinheiro Sujo EXATO disponível: %s$%.2f%s  |  Dinheiro Limpo: %s$%.2f%s",
                AMARELO + NEGRITO, sujo, RESET, VERDE_FORTE, jogador.getDinheiro(), RESET), 80);
        linhaCaixa(corDegradeCaixa(2, 3), String.format("  ⚠️  Limite máximo para lavar agora:  %s$%.2f%s  |  Taxa do Saul: %s25%%%s",
                DOURADO + NEGRITO, sujo, RESET, VERMELHO_FORTE, RESET), 80);
        System.out.println(corDegradeCaixa(3, 3) + "╚════════════════════════════════════════════════════════════════════════════════╝" + RESET);

        if (sujo <= 0) {
            System.out.println("\n" + VERMELHO_FORTE + NEGRITO + "╔════════════════════════════════════════════════════════════════════════════════╗" + RESET);
            linhaCaixa(VERMELHO_FORTE + NEGRITO, "  🚨 SALDO SUJO ZERADO ($0.00)! Invada territórios antes de lavar dinheiro.", 80);
            System.out.println(VERMELHO_FORTE + NEGRITO + "╚════════════════════════════════════════════════════════════════════════════════╝" + RESET);
            return;
        }

        System.out.println("  " + CIANO + "[1]" + RESET + String.format(" 🧼 Lavar TUDO ($%.2f)", sujo));
        System.out.println("  " + CIANO + "[2]" + RESET + " 💵 Escolher valor específico (Limite: $" + String.format("%.2f", sujo) + ")");
        System.out.println("  " + VERMELHO_FORTE + "[0]" + RESET + " Voltar ao Menu Principal");
        int escolha = lerOpcao(scanner, BRANCO + NEGRITO + "  > Opção: " + RESET, 0, 2);

        if (escolha == 0) return;

        double valorParaLavar = 0;
        if (escolha == 1) {
            valorParaLavar = sujo;
        } else {
            scanner.nextLine();
            while (true) {
                System.out.printf(BRANCO + NEGRITO + "  > Digite o valor para lavar (Máx $%.2f ou 0 para cancelar): $" + RESET, sujo);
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

                break;
            }
        }

        double taxa = valorParaLavar * 0.25;
        double limpoRecebido = valorParaLavar - taxa;

        jogador.setDinheiroSujo(sujo - valorParaLavar);
        if (jogador.getDinheiroSujo() <= 700) {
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

        int totalRank = Math.max(2, ranking.size() + 1);
        int pRank = 0;
        System.out.println(corDegradeCaixa(pRank++, totalRank) + "╔═══════════════════════════ TOP 5 CHEFÕES DE ALBUQUERQUE ═══════════════════════════╗" + RESET);
        if (ranking.isEmpty()) {
            linhaCaixa(corDegradeCaixa(pRank++, totalRank), "  Nenhum registro encontrado no ranking ainda.", 84);
        } else {
            for (String linha : ranking) {
                linhaCaixa(corDegradeCaixa(pRank++, totalRank), "  " + NEGRITO + linha + RESET, 84);
            }
        }
        System.out.println(corDegradeCaixa(pRank, totalRank) + "╚════════════════════════════════════════════════════════════════════════════════════╝" + RESET);
        scanner.nextLine();
        System.out.print(CINZA + "  Pressione ENTER para voltar ao menu..." + RESET);
        scanner.nextLine();
    }

    private static void imprimirRadarTerritorios(List<Territorio> territorios, Gangue minhaGangue) {
        int totalRadar = territorios.size() + 1;
        int pRadar = 0;
        System.out.println("\n" + corDegradeCaixa(pRadar++, totalRadar) + "╔══════════════════════════════ RADAR DE ALBUQUERQUE ══════════════════════════════╗" + RESET);
        for (Territorio t : territorios) {
            boolean dominado = t.getGangueDominante() != null
                    && t.getGangueDominante().getIdGangue() == minhaGangue.getIdGangue();
            String badge = dominado
                    ? VERDE_FORTE + "[✔ DOMINADO] " + RESET
                    : VERMELHO_FORTE + "[☠ RIVAL]   " + RESET;
            String dono = t.getGangueDominante() != null ? t.getGangueDominante().getNome() : "Neutro";
            String linha = String.format("  %s %s%-32s%s | %s", badge, NEGRITO, t.getNome(), RESET, dono);
            linhaCaixa(corDegradeCaixa(pRadar++, totalRadar), linha, 82);
        }
        System.out.println(corDegradeCaixa(pRadar, totalRadar) + "╚══════════════════════════════════════════════════════════════════════════════════╝" + RESET);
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
        System.out.println("\n" + corDegradeCaixa(0, 7) + "╔═══════════════════════════ MERCADO NEGRO (SAUL GOODMAN) ═══════════════════════════╗" + RESET);
        linhaCaixa(corDegradeCaixa(1, 7), String.format("  Seu saldo limpo atual: %s$%.2f%s", VERDE_FORTE, jogador.getDinheiro(), RESET), 84);
        System.out.println(corDegradeCaixa(2, 7) + "╠════════════════════════════════════════════════════════════════════════════════════╣" + RESET);
        linhaCaixa(corDegradeCaixa(3, 7), "  " + CIANO + "[1]" + RESET + " 🦺 Colete Balístico (+25 Vida Máxima imediata)              - " + VERDE_FORTE + "$300.00" + RESET, 84);
        linhaCaixa(corDegradeCaixa(4, 7), "  " + CIANO + "[2]" + RESET + " 🍗 Balde Los Pollos (Cura +40 na mochila)                    - " + VERDE_FORTE + "$150.00" + RESET, 84);
        linhaCaixa(corDegradeCaixa(5, 7), "  " + CIANO + "[3]" + RESET + " 💎 Cristal Azul (Buff 1.5x Dano por 2 turnos na mochila)      - " + VERDE_FORTE + "$400.00" + RESET, 84);
        linhaCaixa(corDegradeCaixa(6, 7), "  " + VERMELHO_FORTE + "[0]" + RESET + " Voltar", 84);
        System.out.println(corDegradeCaixa(7, 7) + "╚════════════════════════════════════════════════════════════════════════════════════╝" + RESET);

        int escolha = lerOpcao(scanner, BRANCO + NEGRITO + "  > Comprar item: " + RESET, 0, 3);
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
            int escolha = lerOpcao(scanner, BRANCO + NEGRITO + "  > Decisão: " + RESET, 1, 2);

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

        if (jogador.getDinheiroSujo() > 700 && !avisoDeaAtivo) {
            avisoDeaAtivo = true;
            registrarHistorico("ALERTA DEA: Dinheiro sujo passou de $700!");
            System.out.println("\n" + VERMELHO_FORTE + NEGRITO + "╔═══════════════════════════════ ALERTA VERMELHO: DEA ═══════════════════════════════╗" + RESET);
            linhaCaixa(VERMELHO_FORTE + NEGRITO, String.format("  ⚠️  ATENÇÃO! Você acumulou $%.2f em DINHEIRO SUJO (passou de $700,00)!", jogador.getDinheiroSujo()), 82);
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
        System.out.println("\n" + corDegradeCaixa(0, 10) + "╔══════════════════════════════════════════════════════════════════════════════╗" + RESET);
        linhaCaixa(corDegradeCaixa(1, 10), "                 IMPÉRIO CONQUISTADO • FIM DE JOGO (VITÓRIA)", 78);
        System.out.println(corDegradeCaixa(2, 10) + "╠══════════════════════════════════════════════════════════════════════════════╣" + RESET);
        linhaCaixa(corDegradeCaixa(3, 10), "  Você derrotou todas as gangues rivais e agora é o DONO DE ALBUQUERQUE!", 78);
        linhaCaixa(corDegradeCaixa(4, 10), "  Não sobrou ninguém para desafiar o trono do cartel.", 78);
        System.out.println(corDegradeCaixa(5, 10) + "╠══════════════════════════════════════════════════════════════════════════════╣" + RESET);
        linhaCaixa(corDegradeCaixa(6, 10), "  Chefe Supremo:    " + jogador.getNome(), 78);
        linhaCaixa(corDegradeCaixa(7, 10), "  Facção Vencedora: " + jogador.getGangue().getNome(), 78);
        linhaCaixa(corDegradeCaixa(8, 10), String.format("  Fortuna Limpa:    $%.2f", jogador.getDinheiro()), 78);
        linhaCaixa(corDegradeCaixa(9, 10), "  Respeito Total:   " + jogador.getNivelRespeito(), 78);
        System.out.println(corDegradeCaixa(10, 10) + "╚══════════════════════════════════════════════════════════════════════════════╝" + RESET);
    }

    private static int lerOpcao(Scanner scanner, String mensagem, int min, int max) {
        String msgBranca = mensagem.replace(DOURADO, BRANCO).replace("➤", ">");
        while (true) {
            System.out.print(msgBranca);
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

            int acao = lerOpcao(scanner, BRANCO + NEGRITO + "  > Ação: " + RESET, 1, 4);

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
        int totalMochila = mochila.size() + 2;
        int pMochila = 0;
        System.out.println("\n" + corDegradeCaixa(pMochila++, totalMochila) + "╔════════════════════════════ MOCHILA ════════════════════════════╗" + RESET);
        for (int i = 0; i < mochila.size(); i++) {
            linhaCaixa(corDegradeCaixa(pMochila++, totalMochila), "  " + DOURADO + "[" + (i + 1) + "]" + RESET + " " + NEGRITO + mochila.get(i).getNome() + RESET, 65);
        }
        linhaCaixa(corDegradeCaixa(pMochila++, totalMochila), "  " + VERMELHO_FORTE + "[0]" + RESET + " Voltar", 65);
        System.out.println(corDegradeCaixa(pMochila, totalMochila) + "╚═════════════════════════════════════════════════════════════════╝" + RESET);
        int escolha = lerOpcao(scanner, BRANCO + NEGRITO + "  > Escolha o item para usar: " + RESET, 0, mochila.size());
        if (escolha > 0) {
            jogador.usarItem(escolha - 1);
        }
    }

    private static String corDegradeCaixa(int passo, int totalPassos) {
        if (totalPassos <= 0) return NEGRITO + "\u001B[38;2;255;255;255m";
        double fator = Math.min(1.0, Math.max(0.0, (double) passo / totalPassos));
        int r = (int) Math.round(65 + (255 - 65) * fator);
        int g = (int) Math.round(65 + (255 - 65) * fator);
        int b = (int) Math.round(70 + (255 - 70) * fator);
        return NEGRITO + String.format("\u001B[38;2;%d;%d;%dm", r, g, b);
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
        String[] banner = {
                "╔════════════════════════════════════════════════════════════════════════════════════════════════════════╗",
                "║                                           ██████╗  ███████╗                                            ║",
                "║                                          ██╔═══██╗ ██╔════╝                                            ║",
                "║                                          ██║   ██║ ███████╗                                            ║",
                "║                                          ██║   ██║ ╚════██║                                            ║",
                "║                                          ╚██████╔╝ ███████║                                            ║",
                "║                                           ╚═════╝  ╚══════╝                                            ║",
                "║                                                                                                        ║",
                "║   ███████╗  █████╗  ██╗      █████╗  ███╗   ███╗  █████╗  ███╗   ██╗  ██████╗  █████╗  ███████╗        ║",
                "║   ██╔════╝ ██╔══██╗ ██║     ██╔══██╗ ████╗ ████║ ██╔══██╗ ████╗  ██║ ██╔════╝ ██╔══██╗ ██╔════╝        ║",
                "║   ███████╗ ███████║ ██║     ███████║ ██╔████╔██║ ███████║ ██╔██╗ ██║ ██║      ███████║ ███████╗        ║",
                "║   ╚════██║ ██╔══██║ ██║     ██╔══██║ ██║╚██╔╝██║ ██╔══██║ ██║╚██╗██║ ██║      ██╔══██║ ╚════██║        ║",
                "║   ███████║ ██║  ██║ ███████╗██║  ██║ ██║ ╚═╝ ██║ ██║  ██║ ██║ ╚████║ ╚██████╗ ██║  ██║ ███████║        ║",
                "║   ╚══════╝ ╚═╝  ╚═╝ ╚══════╝╚═╝  ╚═╝ ╚═╝     ╚═╝ ╚═╝  ╚═╝ ╚═╝  ╚═══╝  ╚═════╝ ╚═╝  ╚═╝ ╚══════╝        ║",
                "╠════════════════════════════════════════════════════════════════════════════════════════════════════════╣",
                "║            [35 Br]   GUERRA DE TERRITÓRIOS: ALBUQUERQUE   [56 Ba]   •   99.1% DE PUREZA                ║",
                "╠════════════════════════════════════════════════════════════════════════════════════════════════════════╣",
                "║                                                                                                        ║",
                "║                   [ 1 ] NOVO JOGO                         [ 2 ] CARREGAR / SAVES                       ║",
                "║                                                                                                        ║",
                "╚════════════════════════════════════════════════════════════════════════════════════════════════════════╝"
        };

        String[] degrade = {
                "\u001B[38;2;55;55;60m",
                "\u001B[38;2;65;65;70m",
                "\u001B[38;2;75;75;82m",
                "\u001B[38;2;88;88;95m",
                "\u001B[38;2;100;100;108m",
                "\u001B[38;2;115;115;122m",
                "\u001B[38;2;130;130;138m",
                "\u001B[38;2;140;140;148m",
                "\u001B[38;2;155;155;162m",
                "\u001B[38;2;170;170;178m",
                "\u001B[38;2;185;185;192m",
                "\u001B[38;2;200;200;208m",
                "\u001B[38;2;215;215;222m",
                "\u001B[38;2;230;230;235m",
                "\u001B[38;2;240;240;245m",
                "\u001B[38;2;245;245;248m",
                "\u001B[38;2;250;250;252m",
                "\u001B[38;2;252;252;254m",
                BRANCO,
                "\u001B[38;2;255;255;255m",
                "\u001B[38;2;255;255;255m"
        };

        System.out.println();
        for (int i = 0; i < banner.length; i++) {
            System.out.println("  " + NEGRITO + degrade[i] + banner[i] + RESET);
        }

        System.out.println();
        System.out.print("  " + BRANCO + NEGRITO + "> ESCOLHA UMA OPÇÃO [1 ou 2]: " + RESET);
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
