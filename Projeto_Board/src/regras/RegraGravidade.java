package regras;

import excecoes.MovimentoInvalido;
import excecoes.PosicaoInvalida;
import modelo.Casa;
import modelo.Jogador;
import modelo.Tabuleiro;

public class RegraGravidade implements RegraDeMovimento
{
    @Override
    public void executarMovimento(Tabuleiro tabuleiro, Jogador jogador, int linhaOrigem, int colunaOrigem, int linhaDestino, int colunaDestino) throws PosicaoInvalida, MovimentoInvalido
    {
        // Valida a coluna usando getCasa na linha 0 para aproveitar a checagem de limites do Tabuleiro
        tabuleiro.getCasa(0, colunaDestino);

        for (int i = tabuleiro.getLinhas() - 1; i >= 0; i--)
        {
            Casa casa = tabuleiro.getCasa(i, colunaDestino);
            if (casa.estaVazia())
            {
                tabuleiro.colocarPeca(i, colunaDestino, jogador.getPeca());
                return;
            }
        }

        throw new MovimentoInvalido("A coluna " + colunaDestino + " já está cheia.");
    }
}