package ui;

import engine.GameEngine;
import engine.GameLoader;
import excecoes.ConfiguracaoInvalida;
import excecoes.MovimentoInvalido;
import excecoes.PosicaoInvalida;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import modelo.Casa;
import modelo.Jogador;
import modelo.Peca;
import modelo.Tabuleiro;
import org.json.JSONObject;

import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AppGrafico extends Application
{
    private static final String CAMINHO_VELHA = "Projeto_Board/jogos/jogo_da_velha.json";
    private static final String CAMINHO_TRILHA = "Projeto_Board/jogos/trilha.json";
    private static final String CAMINHO_CONNECT4 = "Projeto_Board/jogos/connect4.json";

    private static final String COR_FUNDO = "-fx-background-color: #263238;";

    // Paleta de cores distinta para suportar múltiplos jogadores sem repetição imediata
    private static final List<Color> PALETA_CORES = List.of(
            Color.web("#42a5f5"), // Azul
            Color.web("#ef5350"), // Vermelho
            Color.web("#66bb6a"), // Verde
            Color.web("#ffa726"), // Laranja
            Color.web("#ab47bc"), // Roxo
            Color.web("#26c6da"), // Ciano
            Color.web("#ffee58"), // Amarelo
            Color.web("#ec407a")  // Rosa
    );

    private Stage stage;
    private String caminhoAtual;
    private GameEngine engine;

    // Flags detectadas a partir do JSON para adaptar a interação do clique no tabuleiro
    private boolean movimentoHabilitado;
    private boolean gravidadeHabilitada;
    private int selLinha = -1;
    private int selColuna = -1;

    // Estruturas dinâmicas para contabilizar vitórias e associar uma cor única a cada jogador
    private final Map<String, Integer> vitoriasPorJogador = new LinkedHashMap<>();
    private final Map<String, Color> corPorJogador = new LinkedHashMap<>();
    private int empates;
    private boolean resultadoContabilizado;

    private Label lblStatus;
    private Label lblMensagem;
    private Label lblPlacar;
    private StackPane[][] celulas;
    private int tamanhoCelula;

    // Chamado pelo Main. Bloqueia até a janela ser fechada (JavaFX só pode ser lançado uma vez por execução).
    public static void abrir()
    {
        Application.launch(AppGrafico.class);
    }

    @Override
    public void start(Stage primaryStage)
    {
        this.stage = primaryStage;
        stage.setTitle("Motor de Jogos de Tabuleiro");
        mostrarMenu();
        stage.show();
    }

    //MENU
    private void mostrarMenu()
    {
        Label titulo = new Label("MOTOR DE JOGOS DE TABULEIRO");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 22));
        titulo.setTextFill(Color.WHITE);

        Label sub = new Label("Escolha o jogo:");
        sub.setTextFill(Color.LIGHTGRAY);

        Button btnVelha = botao("Jogo da Velha");
        btnVelha.setOnAction(e -> iniciarSessao(CAMINHO_VELHA));

        Button btnTrilha = botao("Trilha");
        btnTrilha.setOnAction(e -> iniciarSessao(CAMINHO_TRILHA));

        Button btnConnect4 = botao("Connect 4");
        btnConnect4.setOnAction(e -> iniciarSessao(CAMINHO_CONNECT4));

        Button btnSair = botao("Sair");
        btnSair.setOnAction(e -> stage.close());

        VBox raiz = new VBox(15, titulo, sub, btnVelha, btnTrilha, btnConnect4, btnSair);
        raiz.setAlignment(Pos.CENTER);
        raiz.setPadding(new Insets(30));
        raiz.setStyle(COR_FUNDO);

        stage.setScene(new Scene(raiz, 460, 360));
        stage.centerOnScreen();
    }

    private Button botao(String texto)
    {
        Button b = new Button(texto);
        b.setPrefWidth(220);
        b.setPrefHeight(36);
        b.setStyle("-fx-font-size: 14px; -fx-background-radius: 8;");
        return b;
    }

    //Sessão
    private void iniciarSessao(String caminho)
    {
        this.caminhoAtual = caminho;
        this.vitoriasPorJogador.clear();
        this.corPorJogador.clear();
        this.empates = 0;
        this.movimentoHabilitado = detectarMovimento(caminho);
        this.gravidadeHabilitada = detectarGravidade(caminho);
        novaPartida();
    }

    // Verifica no JSON se o jogo utiliza captura/movimentação de peças já posicionadas
    private boolean detectarMovimento(String caminho)
    {
        try
        {
            String json = new String(Files.readAllBytes(Paths.get(caminho)));
            return new JSONObject(json).getJSONObject("rules").has("captureRule");
        }
        catch (Exception e)
        {
            return false;
        }
    }

    // Verifica no JSON se as peças caem até a base da coluna escolhida (ex.: Connect 4)
    private boolean detectarGravidade(String caminho)
    {
        try
        {
            String json = new String(Files.readAllBytes(Paths.get(caminho)));
            return "GRAVITY_DROP".equals(new JSONObject(json).getJSONObject("rules").optString("placement"));
        }
        catch (Exception e)
        {
            return false;
        }
    }

    private void novaPartida()
    {
        try
        {
            // Recarrega o tabuleiro limpo e realiza novo sorteio de ordem dos jogadores
            engine = GameLoader.carregarJogo(caminhoAtual);
        }
        catch (ConfiguracaoInvalida e)
        {
            Alert alerta = new Alert(Alert.AlertType.ERROR, "Não foi possível carregar o jogo:\n" + e.getMessage());
            alerta.showAndWait();
            mostrarMenu();
            return;
        }

        // Registra todos os jogadores definidos no JSON no placar e atribui uma cor pelo índice
        List<Jogador> jogadores = engine.getJogadores();
        for (int i = 0; i < jogadores.size(); i++)
        {
            String nome = jogadores.get(i).getNome();
            vitoriasPorJogador.putIfAbsent(nome, 0);
            corPorJogador.put(nome, PALETA_CORES.get(i % PALETA_CORES.size()));
        }

        selLinha = -1;
        selColuna = -1;
        resultadoContabilizado = false;
        construirTelaJogo();
        atualizarTela();
    }

    //Tela do jogo
    private void construirTelaJogo()
    {
        Tabuleiro tab = engine.getTabuleiro();
        int linhas = tab.getLinhas();
        int colunas = tab.getColunas();

        // Ajusta o tamanho das células proporcionalmente às dimensões definidas no JSON
        tamanhoCelula = Math.min(120, 560 / Math.max(linhas, colunas));

        lblStatus = new Label();
        lblStatus.setFont(Font.font("System", FontWeight.BOLD, 18));
        lblStatus.setTextFill(Color.WHITE);

        lblMensagem = new Label(" ");
        lblMensagem.setTextFill(Color.web("#ffab91"));

        VBox topo = new VBox(4, lblStatus, lblMensagem);
        topo.setAlignment(Pos.CENTER);
        topo.setPadding(new Insets(15, 10, 5, 10));

        GridPane gridTab = new GridPane();
        gridTab.setAlignment(Pos.CENTER);
        gridTab.setHgap(3);
        gridTab.setVgap(3);
        celulas = new StackPane[linhas][colunas];

        for (int i = 0; i < linhas; i++)
        {
            for (int j = 0; j < colunas; j++)
            {
                StackPane celula = new StackPane();
                final int l = i;
                final int c = j;
                celula.setOnMouseClicked(e -> aoClicarCasa(l, c));
                celulas[i][j] = celula;
                gridTab.add(celula, j, i);
            }
        }

        lblPlacar = new Label();
        lblPlacar.setTextFill(Color.WHITE);
        lblPlacar.setFont(Font.font("System", FontWeight.BOLD, 14));
        lblPlacar.setWrapText(true);

        Button btnRevanche = botao("Revanche");
        btnRevanche.setPrefWidth(140);
        btnRevanche.setOnAction(e -> novaPartida());

        Button btnMenu = botao("Menu");
        btnMenu.setPrefWidth(140);
        btnMenu.setOnAction(e -> mostrarMenu());

        HBox botoes = new HBox(12, btnRevanche, btnMenu);
        botoes.setAlignment(Pos.CENTER);

        VBox rodape = new VBox(10, lblPlacar, botoes);
        rodape.setAlignment(Pos.CENTER);
        rodape.setPadding(new Insets(10, 10, 15, 10));

        BorderPane raiz = new BorderPane();
        raiz.setTop(topo);
        raiz.setCenter(gridTab);
        raiz.setBottom(rodape);
        raiz.setStyle(COR_FUNDO);

        double largura = Math.max(520, colunas * (tamanhoCelula + 3) + 80);
        double altura = linhas * (tamanhoCelula + 3) + 210;
        stage.setScene(new Scene(raiz, largura, altura));
        stage.centerOnScreen();
    }

    //Interação
    private void aoClicarCasa(int linha, int coluna)
    {
        if (engine.isFimDeJogo()) return;

        lblMensagem.setText(" ");

        try
        {
            // Caso 1: Jogador formou alinhamento na Trilha e precisa remover uma peça adversária
            if (engine.isAguardandoCaptura())
            {
                engine.realizarCaptura(linha, coluna);
                selLinha = -1;
                selColuna = -1;
            }
            else
            {
                Casa casa = engine.getTabuleiro().getCasa(linha, coluna);
                char simboloAtual = engine.getJogadorAtual().getPeca().getSimbolo();
                boolean ehPecaPropria = !casa.estaVazia() && casa.getPeca().getSimbolo() == simboloAtual;

                // Caso 2: Jogo com movimentação de peças — seleciona ou desseleciona peça própria
                if (movimentoHabilitado && ehPecaPropria)
                {
                    if (selLinha == linha && selColuna == coluna)
                    {
                        selLinha = -1;
                        selColuna = -1;
                    }
                    else
                    {
                        selLinha = linha;
                        selColuna = coluna;
                    }
                }
                // Caso 3: Peça própria já selecionada — executa o deslocamento até o destino clicado
                else if (movimentoHabilitado && selLinha != -1)
                {
                    int lo = selLinha;
                    int co = selColuna;
                    selLinha = -1;
                    selColuna = -1;
                    engine.realizarJogada(lo, co, linha, coluna);
                }
                // Caso 4: Jogo com gravidade — envia apenas a coluna escolhida
                else if (gravidadeHabilitada)
                {
                    engine.realizarJogada(-1, coluna);
                }
                // Caso 5: Colocação direta na célula clicada
                else
                {
                    engine.realizarJogada(linha, coluna);
                }
            }
        }
        catch (PosicaoInvalida | MovimentoInvalido e)
        {
            lblMensagem.setText("[ERRO] " + e.getMessage());
        }

        atualizarTela();
    }

    //Renderização
    private void atualizarTela()
    {
        Tabuleiro tab = engine.getTabuleiro();

        // Redesenha cada célula e as peças posicionadas no tabuleiro
        for (int i = 0; i < tab.getLinhas(); i++)
        {
            for (int j = 0; j < tab.getColunas(); j++)
            {
                StackPane celula = celulas[i][j];
                celula.getChildren().clear();

                Rectangle fundo = new Rectangle(tamanhoCelula, tamanhoCelula);
                fundo.setArcWidth(10);
                fundo.setArcHeight(10);
                fundo.setFill(Color.web("#37474f"));

                // Destaca com borda dourada a peça atualmente selecionada para movimento
                boolean selecionada = (i == selLinha && j == selColuna);
                fundo.setStroke(selecionada ? Color.GOLD : Color.web("#546e7a"));
                fundo.setStrokeWidth(selecionada ? 4 : 1.5);
                celula.getChildren().add(fundo);

                try
                {
                    Casa casa = tab.getCasa(i, j);
                    if (!casa.estaVazia())
                    {
                        celula.getChildren().add(desenharPeca(casa.getPeca()));
                    }
                }
                catch (PosicaoInvalida e)
                {
                    // Índices válidos do tabuleiro
                }
            }
        }

        // Atualiza o cabeçalho com o status da partida (turno atual, captura pendente ou fim de jogo)
        if (engine.isFimDeJogo())
        {
            if (engine.isEmpate())
            {
                lblStatus.setText("Empate!");
            }
            else
            {
                lblStatus.setText("Vencedor: " + engine.getVencedor().getNome() + " 🎉");
            }
            contabilizarResultado();
        }
        else
        {
            String texto = "Vez de " + engine.getJogadorAtual().getNome()
                    + " (" + engine.getJogadorAtual().getPeca().getSimbolo() + ")";
            if (engine.isAguardandoCaptura())
            {
                texto += " — clique em uma peça adversária para capturar";
            }
            lblStatus.setText(texto);
        }

        // Monta o placar dinamicamente percorrendo todos os jogadores ativos na sessão
        StringBuilder sbPlacar = new StringBuilder();
        for (Jogador j : engine.getJogadores())
        {
            if (sbPlacar.length() > 0) sbPlacar.append("   |   ");
            int v = vitoriasPorJogador.getOrDefault(j.getNome(), 0);
            sbPlacar.append(j.getNome()).append(" (").append(j.getPeca().getSimbolo()).append("): ").append(v);
        }
        sbPlacar.append("   |   Empates: ").append(empates);
        lblPlacar.setText(sbPlacar.toString());
    }

    private StackPane desenharPeca(Peca peca)
    {
        // Obtém a cor exclusiva associada ao dono da peça
        Color cor = Color.web("#90a4ae");
        if (peca.getDono() != null)
        {
            cor = corPorJogador.getOrDefault(peca.getDono().getNome(), PALETA_CORES.get(0));
        }

        double raio = tamanhoCelula * 0.38;
        Circle circulo = new Circle(raio, cor);
        circulo.setStroke(Color.WHITE);
        circulo.setStrokeWidth(2);

        Text simbolo = new Text(String.valueOf(peca.getSimbolo()));
        simbolo.setFill(Color.WHITE);
        simbolo.setFont(Font.font("System", FontWeight.BOLD, raio * 1.1));

        return new StackPane(circulo, simbolo);
    }

    private void contabilizarResultado()
    {
        // Garante que cada partida encerrada seja somada apenas uma vez no placar
        if (resultadoContabilizado) return;
        resultadoContabilizado = true;

        if (engine.isEmpate())
        {
            empates++;
        }
        else if (engine.getVencedor() != null)
        {
            String nomeVencedor = engine.getVencedor().getNome();
            vitoriasPorJogador.put(nomeVencedor, vitoriasPorJogador.getOrDefault(nomeVencedor, 0) + 1);
        }
    }
}