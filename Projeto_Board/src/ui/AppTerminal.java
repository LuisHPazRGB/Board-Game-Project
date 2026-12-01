package ui;

import engine.GameEngine;
import engine.GameLoader;
import modelo.Jogador;
import modelo.Tabuleiro;
import excecoes.MovimentoInvalido;
import excecoes.PosicaoInvalida;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Scanner;

public class AppTerminal
{
    public static void iniciarSessao(String caminhoArquivo)
    {
        Scanner scanner = new Scanner(System.in);

        // Mapa dinâmico para armazenar as vitórias de qualquer quantidade de jogadores do JSON
        Map<String, Integer> vitoriasPorJogador = new LinkedHashMap<>();
        int empates = 0;
        boolean continuarJogando = true;

        while (continuarJogando)
        {
            try
            {
                // Carrega uma nova instância da Engine a cada partida (tabuleiro limpo e novo sorteio)
                GameEngine engine = GameLoader.carregarJogo(caminhoArquivo);

                // Garante que todos os jogadores carregados estejam registrados no placar acumulado
                for (Jogador j : engine.getJogadores())
                {
                    vitoriasPorJogador.putIfAbsent(j.getNome(), 0);
                }

                jogarPartida(engine, scanner);

                // Atualização dinâmica do placar ao término da partida
                if (engine.isEmpate())
                {
                    empates++;
                }
                else if (engine.getVencedor() != null)
                {
                    String nomeVencedor = engine.getVencedor().getNome();
                    vitoriasPorJogador.put(nomeVencedor, vitoriasPorJogador.getOrDefault(nomeVencedor, 0) + 1);
                }

                // Exibição do placar acumulado para todos os jogadores da sessão
                System.out.println("\n==================================");
                System.out.println("              PLACAR");
                System.out.println("==================================");
                for (Jogador j : engine.getJogadores())
                {
                    int v = vitoriasPorJogador.getOrDefault(j.getNome(), 0);
                    System.out.println(j.getNome() + " (" + j.getPeca().getSimbolo() + "): " + v + " vitória(s)");
                }
                System.out.println("Empates:   " + empates);
                System.out.println("==================================");

                // Menu de Revanche / Voltar
                System.out.println("\nDeseja jogar novamente?");
                System.out.println("1 - Revanche");
                System.out.println("2 - Voltar ao Menu Principal");
                System.out.print("Escolha uma opção: ");

                int opcao = scanner.nextInt();
                if (opcao != 1)
                {
                    continuarJogando = false;
                }
            }
            catch (Exception e)
            {
                System.out.println("\n[ERRO NA SESSÃO] " + e.getMessage());
                break;
            }
        }
    }

    public static void jogarPartida(GameEngine engine, Scanner scanner)
    {
        System.out.println("=== Partida Iniciada ===");

        // Limpa a quebra de linha que sobrou do scanner.nextInt() do menu anterior
        scanner.nextLine();

        // Calcula dinamicamente o último índice válido de linha e coluna baseado no JSON
        int maxLinha = engine.getTabuleiro().getLinhas() - 1;
        int maxColuna = engine.getTabuleiro().getColunas() - 1;

        while (!engine.isFimDeJogo())
        {
            imprimirTabuleiro(engine.getTabuleiro());
            System.out.println("\nVez do jogador: " + engine.getJogadorAtual().getNome() +
                    " (Peça: " + engine.getJogadorAtual().getPeca().getSimbolo() + ")");

            try
            {
                if (engine.isAguardandoCaptura())
                {
                    System.out.print("Captura pendente! Digite a LINHA e COLUNA da peça alvo (ex: 0 " + maxColuna + "): ");
                    String linhaLida = scanner.nextLine().trim();
                    String[] entrada = linhaLida.split("\\s+");

                    if (entrada.length != 2) throw new Exception("Formato inválido.");

                    int linha = Integer.parseInt(entrada[0]);
                    int coluna = Integer.parseInt(entrada[1]);
                    engine.realizarCaptura(linha, coluna);
                }
                else
                {
                    // 1 número para coluna (gravidade), 2 para colocar, 4 para mover
                    System.out.print("Digite a jogada (1 coluna [0-" + maxColuna + "], 2 linha/coluna ou 4 origem/destino): ");

                    String linhaLida = scanner.nextLine().trim();
                    if (linhaLida.isEmpty()) continue;

                    String[] entrada = linhaLida.split("\\s+");

                    if (entrada.length == 1)
                    {
                        // Modo Gravidade (ex: Connect 4 — informa apenas a coluna)
                        int coluna = Integer.parseInt(entrada[0]);
                        engine.realizarJogada(-1, coluna);
                    }
                    else if (entrada.length == 2)
                    {
                        // Modo Colocação
                        int linha = Integer.parseInt(entrada[0]);
                        int coluna = Integer.parseInt(entrada[1]);
                        engine.realizarJogada(linha, coluna);
                    }
                    else if (entrada.length == 4)
                    {
                        // Modo Movimento
                        int lOrigem = Integer.parseInt(entrada[0]);
                        int cOrigem = Integer.parseInt(entrada[1]);
                        int lDestino = Integer.parseInt(entrada[2]);
                        int cDestino = Integer.parseInt(entrada[3]);
                        engine.realizarJogada(lOrigem, cOrigem, lDestino, cDestino);
                    }
                    else
                    {
                        throw new Exception("Quantidade de coordenadas inválida. Use 1, 2 ou 4 números.");
                    }
                }
            }
            catch (PosicaoInvalida | MovimentoInvalido e)
            {
                // Erros de regra de jogo ou posição fora do tabuleiro: permite nova tentativa no mesmo turno
                System.out.println("\n[ERRO] " + e.getMessage() + " Tente novamente.");
            }
            catch (Exception e)
            {
                // Falha de conversão numérica ou formato de entrada; não consome linha extra pois usamos nextLine()
                System.out.println("\n[ERRO] Entrada inválida. Digite apenas números.");
            }
        }

        imprimirTabuleiro(engine.getTabuleiro());

        System.out.println("\n=== FIM DE JOGO ===");
        if (engine.isEmpate())
        {
            System.out.println("A partida terminou em EMPATE!");
        }
        else
        {
            System.out.println("Parabéns! O vencedor é: " + engine.getVencedor().getNome());
        }
    }

    private static void imprimirTabuleiro(Tabuleiro tab)
    {
        System.out.println();

        // 1. Imprime os números das colunas no cabeçalho
        System.out.print("    "); // Espaço para alinhar com o número da linha
        for (int j = 0; j < tab.getColunas(); j++)
        {
            System.out.print(" " + j + "  ");
        }
        System.out.println();

        // 2. Imprime cada linha com o seu respectivo número na lateral
        for (int i = 0; i < tab.getLinhas(); i++)
        {
            System.out.print(i + "  "); // Imprime o número da linha no início
            for (int j = 0; j < tab.getColunas(); j++)
            {
                try
                {
                    if (tab.getCasa(i, j).estaVazia())
                    {
                        System.out.print("[ ] ");
                    }
                    else
                    {
                        System.out.print("[" + tab.getCasa(i, j).getPeca().getSimbolo() + "] ");
                    }
                }
                catch (PosicaoInvalida e)
                {
                    System.out.print("    ");
                }
            }
            System.out.println();
        }
    }
}