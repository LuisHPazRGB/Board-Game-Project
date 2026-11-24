package regras;

import excecoes.PosicaoInvalida;
import modelo.Casa;
import modelo.Jogador;
import modelo.Tabuleiro;

// Verifica vitória por eliminação quando o adversário fica com peças abaixo ou iguais ao limite mínimo
public class CondicaoVitoriaPecasInsuficientes implements CondicaoDeVitoria
{
    private int minimoPecasAdversario;// Limite máximo de peças restantes que configura derrota do oponente
    private int turnosAvaliados;// Conta quantas avaliações de turno já ocorreram na partida

    public CondicaoVitoriaPecasInsuficientes(int minimoPecasAdversario)
    {
        this.minimoPecasAdversario = minimoPecasAdversario;
        this.turnosAvaliados = 0;
    }

    @Override
    public boolean verificarVitoria(Tabuleiro tabuleiro, Jogador jogadorAtual)
    {
        turnosAvaliados++;

        // Ignora a contagem nos 18 primeiros turnos (colocação das 9 peças iniciais de cada jogador na Trilha)
        if (turnosAvaliados <= 18)
        {
            return false;
        }

        int contagemPecasAdversario = 0;
        char simboloAtual = jogadorAtual.getPeca().getSimbolo();

        // Conta quantas peças pertencentes ao adversário ainda estão no tabuleiro
        for (int i = 0; i < tabuleiro.getLinhas(); i++)
        {
            for (int j = 0; j < tabuleiro.getColunas(); j++)
            {
                try
                {
                    Casa casa = tabuleiro.getCasa(i, j);
                    if (!casa.estaVazia() && casa.getPeca().getSimbolo() != simboloAtual)
                    {
                        contagemPecasAdversario++;
                    }
                }
                catch (PosicaoInvalida e)
                {
                    // Ignora posições fora dos limites durante a varredura
                }
            }
        }
        // Garante que o oponente ainda tenha alguma peça e esteja dentro ou abaixo do limite de eliminação
        return contagemPecasAdversario > 0 && contagemPecasAdversario <= minimoPecasAdversario;
    }
}