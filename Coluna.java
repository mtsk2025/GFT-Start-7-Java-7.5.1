import java.util.ArrayList;
import java.util.List;

public class Coluna {
    public enum Tipo {
        INICIAL, PENDENTE, FINAL, CANCELAMENTO
    }

    private int id;
    private String nome;
    private int ordem;
    private Tipo tipo;
    private List<Card> cards;

    public Coluna(String nome, int ordem, Tipo tipo) {
        this.nome = nome;
        this.ordem = ordem;
        this.tipo = tipo;
        this.cards = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public int getOrdem() {
        return ordem;
    }

    public Tipo getTipo() {
        return tipo;
    }

    public List<Card> getCards() {
        return cards;
    }

    public void adicionarCard(Card card) {
        this.cards.add(card);
    }
}
