package modelo;

// Representa uma peça posicionável no tabuleiro, com símbolo, dono e tipo
public class Peca
{
    private char simbolo; // Caractere exibido no tabuleiro para identificar a peça
    private Jogador dono; // Jogador proprietário da peça
    private String tipo; // Categoria ou tipo da peça (ex.: "COMUM")

    // Inicializa a peça com símbolo, jogador dono e tipo
    public Peca(char simbolo, Jogador dono, String tipo)
    {
        this.simbolo = simbolo;
        this.dono = dono;
        this.tipo = tipo;
    }

    // Retorna o caractere que representa a peça
    public char getSimbolo()
    {
        return simbolo;
    }

    // Retorna o jogador dono da peça
    public Jogador getDono()
    {
        return dono;
    }

    // Retorna o tipo da peça
    public String getTipo()
    {
        return tipo;
    }

}
