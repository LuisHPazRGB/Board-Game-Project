# Board-Game-Project

Motor genérico de jogos de tabuleiro em **Java**, orientado a objetos e configurado através de arquivos **JSON**, com suporte a execução via **Terminal** e **Interface Gráfica (JavaFX)**.

## Funcionalidades

- **Configuração dinâmica via JSON:** Permite definir dimensões do tabuleiro, quantidade de jogadores, símbolos das peças, regras de posicionamento/movimentação, regras de captura e condições de vitória sem alterar o código-fonte.
- **Jogos incluídos (`Projeto_Board/jogos/`):**
  - **Jogo da Velha** (`jogo_da_velha.json`) — colocação em posição livre e vitória por alinhamento.
  - **Connect 4** (`connect4.json`) — queda por gravidade (`GRAVITY_DROP`) e vitória por alinhamento.
  - **Trilha** (`trilha.json`) — movimentação de peças, captura ao formar alinhamento e vitória por eliminação.
- **Suporte a *N* jogadores:** Sorteio da ordem de turno, placar acumulado dinâmico no terminal e na interface gráfica, e cores distintas por jogador na interface JavaFX.
- **Portabilidade:** Dependências (`org.json` e `JavaFX SDK` para Windows) incluídas em `Projeto_Board/lib/`, além de configurações prontas para **VS Code** (`.vscode/`) e **IntelliJ IDEA** (`.idea/` e `.run/`).

---

## Estrutura do Projeto

```text
Board-Game-Project/
├── .idea/
├── .run/
│   └── Main.run.xml
├── .vscode/
│   ├── launch.json
│   └── settings.json
├── Projeto_Board/
│   ├── jogos/
│   │   ├── connect4.json
│   │   ├── jogo_da_velha.json
│   │   └── trilha.json
│   ├── lib/
│   └── src/
│       ├── engine/
│       ├── excecoes/
│       ├── modelo/
│       ├── regras/
│       ├── ui/
│       └── Main.java
├── Diagrama de Classes.jpg
├── LICENSE
└── README.md
```

---

## Como Executar

### Qual é a pasta raiz do projeto?

A **pasta raiz** é o diretório onde aparecem diretamente a pasta **`Projeto_Board`** e o arquivo **`README.md`** (não entre dentro de `Projeto_Board`).

> **Atenção ao baixar via ZIP:** Ao extrair o arquivo compactado do GitHub no Windows, geralmente é criada uma pasta dentro da outra (`Board-Game-Project-main\Board-Game-Project-main`). Abra sempre a **pasta interna** (aquela que contém `Projeto_Board`, `README.md`, `.vscode` e `.run`), pois os caminhos dos arquivos JSON no código apontam para `Projeto_Board/jogos/...`.

---

### 1. VS Code
1. Abra a pasta raiz do projeto no VS Code (com a extensão *Extension Pack for Java* instalada).
2. Vá em **Run and Debug** (`Ctrl+Shift+D`), escolha **`Run Main`** e pressione **F5**.

### 2. IntelliJ IDEA
1. Abra a pasta raiz do projeto no IntelliJ IDEA.
2. Caso apareça uma barra no topo pedindo para configurar o Java (*Setup SDK*), selecione o JDK instalado na máquina.
3. Clique em **Run (`Main`)** na barra superior (as *VM options* e bibliotecas já estão configuradas em `.run/` e `.idea/`).

### 3. Terminal / PowerShell (Windows)
Abra o terminal diretamente na **pasta raiz** do projeto (onde ficam `Projeto_Board` e `README.md`):

**Compilar:**
```powershell
javac -cp "Projeto_Board/lib/*" --module-path "Projeto_Board/lib" --add-modules javafx.controls,javafx.graphics,javafx.base -d out Projeto_Board/src/*.java Projeto_Board/src/engine/*.java Projeto_Board/src/excecoes/*.java Projeto_Board/src/modelo/*.java Projeto_Board/src/regras/*.java Projeto_Board/src/ui/*.java
```

**Executar:**
```powershell
java -cp "out;Projeto_Board/lib/*" --module-path "Projeto_Board/lib" --add-modules javafx.controls,javafx.graphics,javafx.base --enable-native-access=javafx.graphics "-Djava.library.path=Projeto_Board/lib" Main
```

---

## Configuração via JSON

Exemplo de estrutura de um arquivo de jogo em `Projeto_Board/jogos/`:

```json
{
  "board": { "rows": 3, "columns": 3 },
  "players": { "count": 2, "symbols": ["X", "O"] },
  "rules": {
    "placement": "EMPTY_POSITION",
    "winCondition": { "type": "ALIGNMENT", "quantity": 3 }
  }
}
```

- **`board.rows` / `board.columns`:** Define o número de linhas e colunas do tabuleiro.
- **`players.count` / `players.symbols`:** Define a quantidade de jogadores e os respectivos símbolos (deve haver o mesmo número de símbolos e jogadores).
- **`rules.placement`:** Aceita `EMPTY_POSITION` ou `GRAVITY_DROP`.
- **`rules.winCondition.type`:** Aceita `ALIGNMENT` (com `quantity`) ou `ELIMINATION` (com `minPieces`).