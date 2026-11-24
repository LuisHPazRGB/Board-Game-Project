package modelo;

// Representa um participante da partida e a peça associada a ele
public class    Jogador
{
    private String nome; //Nome atribuido ao jogador
    private Peca peca; //Peça atribuida ao jogador

    // Cria um jogador sem peça definida inicialmente (associada depois via setPeca)
    public Jogador(String nome)
    {
        this.nome = nome;
    }

    // Cria um jogador já vinculado a uma peça
    public Jogador(String nome, Peca peca)
    {
        this.nome = nome;
        this.peca = peca;
    }

    // Retorna o nome do jogador
    public String getNome()
    {
        return nome;
    }

    // Retorna a peça atual do jogador
    public Peca getPeca()
    {
        return peca;
    }

    // Define ou atualiza a peça do jogador
    public void setPeca(Peca peca)
    {
        this.peca = peca;
    }
}
