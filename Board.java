import java.util.ArrayList;
import java.util.List;

public class Board {
    private int id;
    private String nome;
    private List<Coluna> colunas;

    public Board(String nome) {
        this.nome = nome;
        this.colunas = new ArrayList<>();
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

    public List<Coluna> getColunas() {
        return colunas;
    }

    public void adicionarColuna(Coluna coluna) {
        this.colunas.add(coluna);
    }
}