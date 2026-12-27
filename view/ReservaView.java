package view;

import dao.LivroDAO;
import dao.ReservaDAO;
import dao.TomadorDAO;
import model.Livro;
import model.Reserva;
import model.Tomador;
import util.Tradutor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Date;
import java.util.List;

public class ReservaView extends JPanel {
    private final DefaultTableModel modelo = new DefaultTableModel(new Object[0][7], new Object[0]) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Reserva> reservas = List.of();

    public ReservaView() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));
        JLabel titulo = new JLabel(Tradutor.t("reservations.title"));
        titulo.setFont(UITheme.fontPageTitle());
        titulo.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subtitulo = new JLabel(Tradutor.t("reservations.subtitle"));
        subtitulo.setFont(UITheme.fontSubtitle());
        subtitulo.setForeground(UITheme.TEXT_SECONDARY);
        JPanel cabecalho = new JPanel();
        cabecalho.setOpaque(false);
        cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
        cabecalho.add(titulo);
        cabecalho.add(subtitulo);
        JButton criar = new ComponenteUI.BotaoPrimario(Tradutor.t("reservations.new"));
        JButton confirmar = new ComponenteUI.BotaoContorno(Tradutor.t("reservations.confirm_pickup"));
        JButton cancelar = new ComponenteUI.BotaoContorno(Tradutor.t("action.cancel"));
        JButton atualizar = new ComponenteUI.BotaoContorno(Tradutor.t("action.refresh"));
        criar.addActionListener(e -> criarReserva());
        confirmar.addActionListener(e -> confirmarRetirada());
        cancelar.addActionListener(e -> cancelarReserva());
        atualizar.addActionListener(e -> recarregar());
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        acoes.add(atualizar);
        acoes.add(cancelar);
        acoes.add(confirmar);
        acoes.add(criar);
        JPanel topo = new JPanel(new BorderLayout());
        topo.setOpaque(false);
        topo.add(cabecalho, BorderLayout.WEST);
        topo.add(acoes, BorderLayout.EAST);
        tabela.setRowHeight(32);
        tabela.setAutoCreateRowSorter(true);
        add(topo, BorderLayout.NORTH);
        add(ComponenteUI.scrollLimpo(tabela), BorderLayout.CENTER);
        recarregar();
    }

    public void recarregar() {
        new SwingWorker<List<Reserva>, Void>() {
            @Override protected List<Reserva> doInBackground() {
                return ReservaDAO.obterTodas();
            }
            @Override protected void done() {
                try {
                    reservas = get();
                    modelo.setColumnIdentifiers(new Object[]{Tradutor.t("value.id"),
                        Tradutor.t("borrowers.name"), Tradutor.t("books.title"),
                        Tradutor.t("loans.column_copy"), Tradutor.t("reservations.status"),
                        Tradutor.t("reservations.created"), Tradutor.t("reservations.expires")});
                    modelo.setRowCount(0);
                    for (Reserva reserva : reservas) {
                        modelo.addRow(new Object[]{reserva.getId(), reserva.getNomeTomador(),
                            reserva.getTituloLivro(), reserva.getCodigoExemplar(),
                            Tradutor.t("reservations.status." + reserva.getStatus().toLowerCase(
                                java.util.Locale.ROOT)),
                            Tradutor.formatarDataHora(reserva.getDataReserva()),
                            Tradutor.formatarDataHora(reserva.getValidadeAte())});
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(ReservaView.this,
                        Tradutor.t("reservations.load_error"),
                        Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private Reserva selecionada() {
        int row = tabela.getSelectedRow();
        if (row < 0) return null;
        int id = (Integer) modelo.getValueAt(tabela.convertRowIndexToModel(row), 0);
        return reservas.stream().filter(r -> r.getId() == id).findFirst().orElse(null);
    }

    private void criarReserva() {
        List<Tomador> tomadores = TomadorDAO.obterTodos();
        List<Livro> livros = LivroDAO.obterTodos();
        JComboBox<Tomador> comboTomador = new JComboBox<>(tomadores.toArray(new Tomador[0]));
        comboTomador.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof Tomador) {
                    String nome = ((Tomador) value).getNome();
                    setText(ComponenteUI.truncar(nome, 48));
                    setToolTipText(nome);
                }
                return this;
            }
        });
        JComboBox<Livro> comboLivro = new JComboBox<>(livros.toArray(new Livro[0]));
        comboLivro.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> list, Object value,
                int index, boolean selected, boolean focus) {
                super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof Livro) {
                    String titulo = ((Livro) value).getTitle();
                    setText(ComponenteUI.truncar(titulo, 48));
                    setToolTipText(titulo);
                }
                return this;
            }
        });
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.add(new JLabel(Tradutor.t("borrowers.name"))); panel.add(comboTomador);
        panel.add(new JLabel(Tradutor.t("books.title"))); panel.add(comboLivro);
        if (JOptionPane.showConfirmDialog(this, panel, Tradutor.t("reservations.new_title"),
            JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        Tomador tomador = (Tomador) comboTomador.getSelectedItem();
        Livro livro = (Livro) comboLivro.getSelectedItem();
        if (tomador == null || livro == null) return;
        if (ReservaDAO.criar(tomador.getId(), livro.getId())) recarregar();
        else JOptionPane.showMessageDialog(this,
            Tradutor.t("reservations.create_error"),
            Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
    }

    private void cancelarReserva() {
        Reserva reserva = selecionada();
        if (reserva == null) return;
        if (ReservaDAO.cancelar(reserva.getId())) recarregar();
        else JOptionPane.showMessageDialog(this, Tradutor.t("reservations.cancel_error"),
            Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
    }

    private void confirmarRetirada() {
        Reserva reserva = selecionada();
        if (reserva == null || !"DISPONIVEL".equals(reserva.getStatus())) {
            JOptionPane.showMessageDialog(this, Tradutor.t("reservations.select_available"),
                Tradutor.t("message.info"), JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JSpinner vencimento = new JSpinner(new SpinnerDateModel(
            new Date(System.currentTimeMillis() + 7L * 24 * 60 * 60 * 1000),
            null, null, java.util.Calendar.DAY_OF_MONTH));
        vencimento.setEditor(new JSpinner.DateEditor(vencimento, Tradutor.formatoSpinnerData()));
        if (JOptionPane.showConfirmDialog(this, vencimento, Tradutor.t("reservations.due_date"),
            JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        LocalDateTime data = ((Date) vencimento.getValue()).toInstant()
            .atZone(ZoneId.systemDefault()).toLocalDateTime().withHour(23).withMinute(59).withSecond(0).withNano(0);
        if (ReservaDAO.confirmarRetirada(reserva.getId(), data)) recarregar();
        else JOptionPane.showMessageDialog(this, Tradutor.t("reservations.pickup_error"),
            Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
    }
}
