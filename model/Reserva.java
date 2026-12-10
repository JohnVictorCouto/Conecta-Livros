package model;

import java.time.LocalDateTime;

public class Reserva {
    private int id;
    private int tomadorId;
    private int livroId;
    private Integer exemplarId;
    private String nomeTomador;
    private String contatoTomador;
    private String tituloLivro;
    private String codigoExemplar;
    private String status;
    private LocalDateTime dataReserva;
    private LocalDateTime validadeAte;
    private LocalDateTime dataRetirada;
    private LocalDateTime dataCancelamento;

    public Reserva() {}

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getTomadorId() { return tomadorId; }
    public void setTomadorId(int tomadorId) { this.tomadorId = tomadorId; }
    public int getLivroId() { return livroId; }
    public void setLivroId(int livroId) { this.livroId = livroId; }
    public Integer getExemplarId() { return exemplarId; }
    public void setExemplarId(Integer exemplarId) { this.exemplarId = exemplarId; }
    public String getNomeTomador() { return nomeTomador; }
    public void setNomeTomador(String nomeTomador) { this.nomeTomador = nomeTomador; }
    public String getContatoTomador() { return contatoTomador; }
    public void setContatoTomador(String contatoTomador) { this.contatoTomador = contatoTomador; }
    public String getTituloLivro() { return tituloLivro; }
    public void setTituloLivro(String tituloLivro) { this.tituloLivro = tituloLivro; }
    public String getCodigoExemplar() { return codigoExemplar; }
    public void setCodigoExemplar(String codigoExemplar) { this.codigoExemplar = codigoExemplar; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getDataReserva() { return dataReserva; }
    public void setDataReserva(LocalDateTime dataReserva) { this.dataReserva = dataReserva; }
    public LocalDateTime getValidadeAte() { return validadeAte; }
    public void setValidadeAte(LocalDateTime validadeAte) { this.validadeAte = validadeAte; }
    public LocalDateTime getDataRetirada() { return dataRetirada; }
    public void setDataRetirada(LocalDateTime dataRetirada) { this.dataRetirada = dataRetirada; }
    public LocalDateTime getDataCancelamento() { return dataCancelamento; }
    public void setDataCancelamento(LocalDateTime dataCancelamento) { this.dataCancelamento = dataCancelamento; }
}
