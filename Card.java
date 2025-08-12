import java.util.Date;

public class Card {
    private int id;
    private String titulo;
    private String descricao;
    private Date dataCriacao;
    private boolean bloqueado;
    private String motivoBloqueio;

    public Card(String titulo, String descricao) {
        this.titulo = titulo;
        this.descricao = descricao;
        this.dataCriacao = new Date();
        this.bloqueado = false;
        this.motivoBloqueio = null;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getDescricao() {
        return descricao;
    }

    public Date getDataCriacao() {
        return dataCriacao;
    }

    public boolean isBloqueado() {
        return bloqueado;
    }

    public void bloquear(String motivo) {
        this.bloqueado = true;
        this.motivoBloqueio = motivo;
    }

    public void desbloquear(String motivo) {
        this.bloqueado = false;
        this.motivoBloqueio = motivo;
    }
}