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
import modelo.Peca;
import modelo.Tabuleiro;
import org.json.JSONObject;

import java.nio.file.Files;
import java.nio.file.Paths;

public class AppGrafico extends Application
{
    private static final String CAMINHO_VELHA = "Projeto_Board/jogos/jogo_da_velha.json";
    private static final String CAMINHO_TRILHA = "Projeto_Board/jogos/trilha.json";
    private static final String CAMINHO_CONNECT4 = "Projeto_Board/jogos/connect4.json";

    private static final String COR_FUNDO = "-fx-background-color: #263238;";
    private static final Color COR_JOGADOR_1 = Color.web("#42a5f5");
    private static final Color COR_JOGADOR_2 = Color.web("#ef5350");

    private Stage stage;
    private String caminhoAtual;
    private GameEngine engine;

    // Se o JSON tiver "captureRule", o jogo permite mover peças (clicar na peça e depois no destino)
    private boolean movimentoHabilitado;
    private boolean gravidadeHabilitada;
    private int selLinha = -1;
    private int selColuna = -1;

    private int vitoriasJ1, vitoriasJ2, empates;
    private boolean resultadoContabilizado;

    private Label lblStatus;
    private Label lblMensagem;
    private Label lblPlacar;
    private StackPane[][] celulas;
    private int tamanhoCelula;

    /** Chamado pelo Main. Bloqueia até a janela ser fechada (JavaFX só pode ser lançado uma vez por execução). */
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

    // ===================== MENU =====================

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

    // ===================== SESSÃO =====================

    private void iniciarSessao(String caminho)
    {
        this.caminhoAtual = caminho;
        this.vitoriasJ1 = 0;
        this.vitoriasJ2 = 0;
        this.empates = 0;
        this.movimentoHabilitado = detectarMovimento(caminho);
        this.gravidadeHabilitada = detectarGravidade(caminho);
        novaPartida();
    }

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
            engine = GameLoader.carregarJogo(caminhoAtual);
        }
        catch (ConfiguracaoInvalida e)
        {
            Alert alerta = new Alert(Alert.AlertType.ERROR, "Não foi possível carregar o jogo:\n" + e.getMessage());
            alerta.showAndWait();
            mostrarMenu();
            return;
        }

        selLinha = -1;
        selColuna = -1;
        resultadoContabilizado = false;
        construirTelaJogo();
        atualizarTela();
    }

    // ===================== TELA DO JOGO =====================

    private void construirTelaJogo()
    {
        Tabuleiro tab = engine.getTabuleiro();
        int linhas = tab.getLinhas();
        int colunas = tab.getColunas();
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

        double largura = Math.max(460, colunas * (tamanhoCelula + 3) + 60);
        double altura = linhas * (tamanhoCelula + 3) + 190;
        stage.setScene(new Scene(raiz, largura, altura));
        stage.centerOnScreen();
    }

    // ===================== INTERAÇÃO =====================

    private void aoClicarCasa(int linha, int coluna)
    {
        if (engine.isFimDeJogo()) return;

        lblMensagem.setText(" ");

        try
        {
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

                if (movimentoHabilitado && ehPecaPropria)
                {
                    // Seleciona (ou desseleciona) a peça para mover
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
                else if (movimentoHabilitado && selLinha != -1)
                {
                    int lo = selLinha;
                    int co = selColuna;
                    selLinha = -1;
                    selColuna = -1;
                    engine.realizarJogada(lo, co, linha, coluna);
                }
                else if (gravidadeHabilitada)
                {
                    engine.realizarJogada(-1, coluna);
                }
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

    // ===================== RENDERIZAÇÃO =====================

    private void atualizarTela()
    {
        Tabuleiro tab = engine.getTabuleiro();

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
                    // Não ocorre: índices vêm do próprio tabuleiro
                }
            }
        }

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

        lblPlacar.setText("Jogador 1: " + vitoriasJ1 + "   |   Jogador 2: " + vitoriasJ2 + "   |   Empates: " + empates);
    }

    private StackPane desenharPeca(Peca peca)
    {
        boolean jogador1 = peca.getDono() != null && peca.getDono().getNome().equals("Jogador 1");
        Color cor = jogador1 ? COR_JOGADOR_1 : COR_JOGADOR_2;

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
        if (resultadoContabilizado) return;
        resultadoContabilizado = true;

        if (engine.isEmpate())
        {
            empates++;
        }
        else if (engine.getVencedor() != null)
        {
            if (engine.getVencedor().getNome().equals("Jogador 1")) vitoriasJ1++;
            else vitoriasJ2++;
        }
    }
}
