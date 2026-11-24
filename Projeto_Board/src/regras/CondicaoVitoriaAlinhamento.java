package regras;

import modelo.Casa;
import modelo.Jogador;
import modelo.Tabuleiro;
import excecoes.PosicaoInvalida;

// Verifica vitória quando o jogador alinha uma quantidade fixa de peças em sequência
public class CondicaoVitoriaAlinhamento implements CondicaoDeVitoria
{
    private int quantidadeParaVencer;// Número de peças consecutivas exigidas para vencer

    public CondicaoVitoriaAlinhamento(int quantidadeParaVencer)
    {
        this.quantidadeParaVencer = quantidadeParaVencer;
    }

    @Override
    public boolean verificarVitoria(Tabuleiro tabuleiro, Jogador jogador)
    {
        char simbolo = jogador.getPeca().getSimbolo();
        int linhas = tabuleiro.getLinhas();
        int colunas = tabuleiro.getColunas();

        // Percorre cada célula do tabuleiro e testa as 4 direções possíveis a partir dela
        for (int i = 0; i < linhas; i++)
        {
            for (int j = 0; j < colunas; j++)
            {
                if (verificarDirecao(tabuleiro, i, j, 0, 1, simbolo) || // Horizontal
                        verificarDirecao(tabuleiro, i, j, 1, 0, simbolo) || // Vertical
                        verificarDirecao(tabuleiro, i, j, 1, 1, simbolo) || // Diagonal Principal
                        verificarDirecao(tabuleiro, i, j, 1, -1, simbolo)) { // Diagonal Secundária
                    return true;
                }
            }
        }
        return false;
    }

    // Verifica se há "quantidadeParaVencer" peças iguais a partir de (linha, coluna) no sentido (dLinha, dColuna)
    private boolean verificarDirecao(Tabuleiro tab, int linha, int coluna, int dLinha, int dColuna, char simbolo)
    {
        for (int i = 0; i < quantidadeParaVencer; i++)
        {
            int r = linha + i * dLinha;
            int c = coluna + i * dColuna;
            if (r < 0 || r >= tab.getLinhas() || c < 0 || c >= tab.getColunas()) return false;

            try
            {
                Casa casa = tab.getCasa(r, c);
                if (casa.estaVazia() || casa.getPeca().getSimbolo() != simbolo) return false;
            }
            catch (PosicaoInvalida e)
            {
                return false;
            }
        }
        return true;
    }
}
