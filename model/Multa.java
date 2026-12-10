package model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Multa {
    private int id;
    private int emprestimoId;
    private Integer tomadorId;
    private String nomeTomador;
    private String tituloLivro;
    private BigDecimal valor;
    private int diasAtraso;
    private String status;
    private String observacoes;
    private LocalDateTime dataMulta;
    private LocalDateTime dataPagamento;

    public Multa() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getEmprestimoId() { return emprestimoId; }
    public void setEmprestimoId(int emprestimoId) { this.emprestimoId = emprestimoId; }
    public Integer getTomadorId() { return tomadorId; }
    public void setTomadorId(Integer tomadorId) { this.tomadorId = tomadorId; }
    public String getNomeTomador() { return nomeTomador; }
    public void setNomeTomador(String nomeTomador) { this.nomeTomador = nomeTomador; }
    public String getTituloLivro() { return tituloLivro; }
    public void setTituloLivro(String tituloLivro) { this.tituloLivro = tituloLivro; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public int getDiasAtraso() { return diasAtraso; }
    public void setDiasAtraso(int diasAtraso) { this.diasAtraso = diasAtraso; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    public LocalDateTime getDataMulta() { return dataMulta; }
    public void setDataMulta(LocalDateTime dataMulta) { this.dataMulta = dataMulta; }
    public LocalDateTime getDataPagamento() { return dataPagamento; }
    public void setDataPagamento(LocalDateTime dataPagamento) { this.dataPagamento = dataPagamento; }
}
