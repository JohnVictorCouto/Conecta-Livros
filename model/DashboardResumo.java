package model;

public class DashboardResumo {
    private int reservasAguardando;
    private int reservasDisponiveis;
    private int devolucoesNosProximosDias;
    private int emprestimosAtrasados;

    public int getReservasAguardando() { return reservasAguardando; }
    public void setReservasAguardando(int reservasAguardando) { this.reservasAguardando = reservasAguardando; }
    public int getReservasDisponiveis() { return reservasDisponiveis; }
    public void setReservasDisponiveis(int reservasDisponiveis) { this.reservasDisponiveis = reservasDisponiveis; }
    public int getDevolucoesNosProximosDias() { return devolucoesNosProximosDias; }
    public void setDevolucoesNosProximosDias(int devolucoesNosProximosDias) { this.devolucoesNosProximosDias = devolucoesNosProximosDias; }
    public int getEmprestimosAtrasados() { return emprestimosAtrasados; }
    public void setEmprestimosAtrasados(int emprestimosAtrasados) { this.emprestimosAtrasados = emprestimosAtrasados; }
}
