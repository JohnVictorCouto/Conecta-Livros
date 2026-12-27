package view;

import dao.LivroDAO;
import dao.EstanteDAO;
import dao.EmprestimoDAO;
import dao.DashboardDAO;
import model.DashboardResumo;
import model.Emprestimo;
import model.Livro;
import util.Tradutor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

/**
 * Painel inicial com indicadores resumidos do acervo;
 * a atualização dos dados ocorre sem bloquear a interface.
 */
public class DashboardView extends JPanel {

    private JPanel painelStats;
    private JLabel lblTotalLivros, lblDisponiveis, lblEmprestados, lblEstantes;
    private JLabel lblEmprestimosAtivos, lblAtrasados;
    private JLabel lblReservasAguardando, lblReservasDisponiveis, lblDevolucoesProximas;
    /**
     * Cria o painel inicial dos indicadores do acervo.
     */
    public DashboardView() {
        setLayout(new BorderLayout());
        setBackground(UITheme.BG_APP);

        JScrollPane scroll = ComponenteUI.scrollLimpo(criarConteudo());
        scroll.setBackground(UITheme.BG_APP);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED);
        scroll.getViewport().setBackground(UITheme.BG_APP);
        add(scroll, BorderLayout.CENTER);

        recarregar();
    }

    private JPanel criarConteudo() {
        JPanel conteudo = new JPanel();
        conteudo.setLayout(new BoxLayout(conteudo, BoxLayout.Y_AXIS));
        conteudo.setBackground(UITheme.BG_APP);
        conteudo.setBorder(BorderFactory.createEmptyBorder(28, 32, 32, 32));

        // Título
        JPanel secTitulo = new JPanel(new BorderLayout());
        secTitulo.setOpaque(false);
        secTitulo.setAlignmentX(LEFT_ALIGNMENT);
        secTitulo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));

        JLabel titulo = new JLabel(Tradutor.t("dashboard.title"));
        titulo.setFont(UITheme.fontPageTitle());
        titulo.setForeground(UITheme.TEXT_PRIMARY);

        JLabel subtitulo = new JLabel(Tradutor.t("dashboard.subtitle"));
        subtitulo.setFont(UITheme.fontSubtitle());
        subtitulo.setForeground(UITheme.TEXT_SECONDARY);

        JPanel tituloBox = new JPanel();
        tituloBox.setOpaque(false);
        tituloBox.setLayout(new BoxLayout(tituloBox, BoxLayout.Y_AXIS));
        tituloBox.add(titulo);
        tituloBox.add(Box.createRigidArea(new Dimension(0, 2)));
        tituloBox.add(subtitulo);
        secTitulo.add(tituloBox, BorderLayout.WEST);
        conteudo.add(secTitulo);
        conteudo.add(Box.createRigidArea(new Dimension(0, 20)));

        // Indicadores resumidos do acervo para consulta rápida no painel inicial.
        painelStats = new JPanel(new GridLayout(0, 3, 16, 16));
        painelStats.setOpaque(false);
        painelStats.setAlignmentX(LEFT_ALIGNMENT);
        painelStats.setMaximumSize(new Dimension(Integer.MAX_VALUE, 350));

        lblTotalLivros  = new JLabel("...");
        lblDisponiveis  = new JLabel("...");
        lblEmprestados  = new JLabel("...");
        lblEstantes     = new JLabel("...");
        lblEmprestimosAtivos = new JLabel("...");
        lblAtrasados = new JLabel("...");
        lblReservasAguardando = new JLabel("...");
        lblReservasDisponiveis = new JLabel("...");
        lblDevolucoesProximas = new JLabel("...");

        painelStats.add(criarStatCard(Tradutor.t("dashboard.books"),     lblTotalLivros, "📚", UITheme.STAT_BLUE_BG, UITheme.STAT_BLUE_FG));
        painelStats.add(criarStatCard(Tradutor.t("dashboard.available"), lblDisponiveis, "✅", UITheme.STAT_GREEN_BG, UITheme.STAT_GREEN_FG));
        painelStats.add(criarStatCard(Tradutor.t("dashboard.borrowed"),  lblEmprestados, "📤", UITheme.STAT_RED_BG, UITheme.STAT_RED_FG));
        painelStats.add(criarStatCard(Tradutor.t("dashboard.shelves"),   lblEstantes,    "📦", UITheme.STAT_PURPLE_BG, UITheme.STAT_PURPLE_FG));
        painelStats.add(criarStatCard(Tradutor.t("dashboard.active_loans"), lblEmprestimosAtivos, "📖", UITheme.STAT_BLUE_BG, UITheme.STAT_BLUE_FG));
        painelStats.add(criarStatCard(Tradutor.t("dashboard.overdue_loans"), lblAtrasados, "⏰", UITheme.STAT_RED_BG, UITheme.STAT_RED_FG));
        painelStats.add(criarStatCard(Tradutor.t("dashboard.reservations_waiting"), lblReservasAguardando,
            "⏳", UITheme.STAT_PURPLE_BG, UITheme.STAT_PURPLE_FG));
        painelStats.add(criarStatCard(Tradutor.t("dashboard.reservations_available"), lblReservasDisponiveis,
            "📌", UITheme.STAT_GREEN_BG, UITheme.STAT_GREEN_FG));
        painelStats.add(criarStatCard(Tradutor.t("dashboard.upcoming_returns"), lblDevolucoesProximas,
            "📅", UITheme.STAT_BLUE_BG, UITheme.STAT_BLUE_FG));

        conteudo.add(painelStats);
        conteudo.add(Box.createRigidArea(new Dimension(0, 28)));

        return conteudo;
    }

    // Cartão que resume uma métrica do acervo, como quantidade de livros ou estantes.
    private JPanel criarStatCard(String label, JLabel valor, String emoji, Color bg, Color fg) {
        ComponenteUI.CardPanel card = new ComponenteUI.CardPanel();
        card.setLayout(new BorderLayout());
        card.setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JPanel conteudo = new JPanel(new BorderLayout());
        conteudo.setOpaque(false);

        JLabel icone = new JLabel(emoji) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                UITheme.enableAA(g2);
                UITheme.fillRounded(g2, bg, 0, 0, getWidth(), getHeight(), 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        icone.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 20));
        icone.setHorizontalAlignment(JLabel.CENTER);
        icone.setPreferredSize(new Dimension(44, 44));
        icone.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel textoPanel = new JPanel();
        textoPanel.setOpaque(false);
        textoPanel.setLayout(new BoxLayout(textoPanel, BoxLayout.Y_AXIS));
        textoPanel.setBorder(BorderFactory.createEmptyBorder(0, 14, 0, 0));

        valor.setFont(UITheme.fontStat());
        valor.setForeground(fg);
        valor.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbl = new JLabel(label);
        lbl.setFont(UITheme.fontStatLabel());
        lbl.setForeground(UITheme.TEXT_SECONDARY);
        lbl.setAlignmentX(LEFT_ALIGNMENT);

        textoPanel.add(valor);
        textoPanel.add(lbl);

        conteudo.add(icone, BorderLayout.WEST);
        conteudo.add(textoPanel, BorderLayout.CENTER);
        card.add(conteudo, BorderLayout.CENTER);
        return card;
    }

    /** Atualiza os indicadores do acervo sem bloquear o Swing. */
    public void recarregar() {
        new SwingWorker<int[], Void>() {
            protected int[] doInBackground() {
                List<Livro> todos = LivroDAO.obterTodos();
                int estantes = EstanteDAO.obterTodos().size();
                List<Emprestimo> emprestimos = EmprestimoDAO.obterTodos();
                int[] nums = calcularEstatisticas(todos, emprestimos, estantes);
                DashboardResumo resumo = DashboardDAO.obterResumo();
                int[] completo = new int[9];
                System.arraycopy(nums, 0, completo, 0, nums.length);
                completo[6] = resumo.getReservasAguardando();
                completo[7] = resumo.getReservasDisponiveis();
                completo[8] = resumo.getDevolucoesNosProximosDias();
                return completo;
            }
            protected void done() {
                try {
                    int[] nums = get();
                    lblTotalLivros.setText(String.valueOf(nums[0]));
                    lblDisponiveis.setText(String.valueOf(nums[1]));
                    lblEmprestados.setText(String.valueOf(nums[2]));
                    lblEstantes.setText(String.valueOf(nums[3]));
                    lblEmprestimosAtivos.setText(String.valueOf(nums[4]));
                    lblAtrasados.setText(String.valueOf(nums[5]));
                    lblReservasAguardando.setText(String.valueOf(nums[6]));
                    lblReservasDisponiveis.setText(String.valueOf(nums[7]));
                    lblDevolucoesProximas.setText(String.valueOf(nums[8]));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    mostrarErroCarregamento(e);
                } catch (java.util.concurrent.ExecutionException e) {
                    mostrarErroCarregamento(e.getCause() == null ? e : e.getCause());
                }
            }
        }.execute();

    }

    static int[] calcularEstatisticas(List<Livro> livros, List<Emprestimo> emprestimos,
                                      int quantidadeEstantes) {
        int disponiveis = (int) livros.stream().filter(Livro::isDisponibilidade).count();
        int emprestados = (int) livros.stream()
            .filter(livro -> livro.getExemplaresEmprestados() > 0).count();
        int emprestimosAtivos = (int) emprestimos.stream().filter(Emprestimo::isAtivo).count();
        int atrasados = (int) emprestimos.stream().filter(Emprestimo::isAtrasado).count();
        return new int[] {
            livros.size(), disponiveis, emprestados, quantidadeEstantes, emprestimosAtivos, atrasados
        };
    }

    private void mostrarErroCarregamento(Throwable erro) {
        String detalhe = erro.getMessage();
        if (detalhe == null || detalhe.isBlank()) detalhe = erro.getClass().getSimpleName();
        JOptionPane.showMessageDialog(this,
            Tradutor.formatar("message.error_detail", detalhe),
            Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
    }
}
