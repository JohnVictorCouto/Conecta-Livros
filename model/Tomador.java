package model;

public class Tomador {
    private int id;
    private String nome;
    private String contato;
    private String email;
    private String documento;
    private String observacoes;
    private boolean bloqueado;
    private boolean ativo;

    public Tomador() {}

    public Tomador(int id, String nome, String contato, String email, String documento,
                   String observacoes, boolean bloqueado, boolean ativo) {
        this.id = id;
        this.nome = nome;
        this.contato = contato;
        this.email = email;
        this.documento = documento;
        this.observacoes = observacoes;
        this.bloqueado = bloqueado;
        this.ativo = ativo;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getContato() { return contato; }
    public void setContato(String contato) { this.contato = contato; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getDocumento() { return documento; }
    public void setDocumento(String documento) { this.documento = documento; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public boolean isBloqueado() { return bloqueado; }
    public void setBloqueado(boolean bloqueado) { this.bloqueado = bloqueado; }
    public boolean isAtivo() { return ativo; }
    public void setAtivo(boolean ativo) { this.ativo = ativo; }

    @Override
    public String toString() {
        return nome == null ? "" : nome;
    }
}
