package regras;

import excecoes.MovimentoInvalido;
import excecoes.PosicaoInvalida;
import modelo.Jogador;
import modelo.Tabuleiro;

// Interface que define como uma jogada ou deslocamento de peça é validado e aplicado no tabuleiro
public interface RegraDeMovimento
{
    // Executa a jogada; quando não há origem (colocação ou gravidade), linhaOrigem e colunaOrigem recebem -1
    void executarMovimento(Tabuleiro tabuleiro, Jogador jogador, int linhaOrigem, int colunaOrigem, int linhaDestino, int colunaDestino) throws PosicaoInvalida, MovimentoInvalido;
}