package regras;

import modelo.Jogador;
import modelo.Tabuleiro;
// Interface que define o contrato para qualquer condição de vitória de um jogo
public interface CondicaoDeVitoria
{
    // Interface que define o contrato para qualquer condição de vitória de um jogo
    boolean verificarVitoria(Tabuleiro tabuleiro, Jogador jogador);
}