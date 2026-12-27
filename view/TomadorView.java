package view;

import dao.TomadorDAO;
import model.Tomador;
import util.Tradutor;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class TomadorView extends JPanel {
    private final DefaultTableModel modelo = new DefaultTableModel(
        new Object[0][6], new Object[0]) {
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable tabela = new JTable(modelo);
    private List<Tomador> itens = List.of();

    public TomadorView() {
        setLayout(new BorderLayout(12, 12));
        setBackground(UITheme.BG_APP);
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JLabel titulo = new JLabel(Tradutor.t("borrowers.title"));
        titulo.setFont(UITheme.fontPageTitle());
        titulo.setForeground(UITheme.TEXT_PRIMARY);
        JLabel subtitulo = new JLabel(Tradutor.t("borrowers.subtitle"));
        subtitulo.setFont(UITheme.fontSubtitle());
        subtitulo.setForeground(UITheme.TEXT_SECONDARY);
        JPanel cabecalho = new JPanel();
        cabecalho.setOpaque(false);
        cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
        cabecalho.add(titulo);
        cabecalho.add(subtitulo);

        JButton novo = new ComponenteUI.BotaoPrimario(Tradutor.t("borrowers.new"));
        JButton editar = new ComponenteUI.BotaoContorno(Tradutor.t("action.edit"));
        JButton bloquear = new ComponenteUI.BotaoContorno(Tradutor.t("borrowers.toggle_block"));
        JButton atualizar = new ComponenteUI.BotaoContorno(Tradutor.t("action.refresh"));
        novo.addActionListener(e -> editar(null));
        editar.addActionListener(e -> editar(selecionado()));
        bloquear.addActionListener(e -> alterarBloqueio());
        atualizar.addActionListener(e -> recarregar());
        JPanel acoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acoes.setOpaque(false);
        acoes.add(atualizar);
        acoes.add(bloquear);
        acoes.add(editar);
        acoes.add(novo);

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
        new SwingWorker<List<Tomador>, Void>() {
            @Override protected List<Tomador> doInBackground() {
                return TomadorDAO.obterTodos();
            }
            @Override protected void done() {
                try {
                    itens = get();
                    modelo.setColumnIdentifiers(new Object[]{Tradutor.t("value.id"),
                        Tradutor.t("borrowers.name"), Tradutor.t("borrowers.contact"),
                        Tradutor.t("borrowers.email"), Tradutor.t("borrowers.document"),
                        Tradutor.t("borrowers.status")});
                    modelo.setRowCount(0);
                    for (Tomador tomador : itens) {
                        modelo.addRow(new Object[]{tomador.getId(), tomador.getNome(), tomador.getContato(),
                            tomador.getEmail(), tomador.getDocumento(),
                            Tradutor.t(tomador.isBloqueado() ? "borrowers.blocked" : "borrowers.active")});
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(TomadorView.this,
                        Tradutor.t("borrowers.load_error"),
                        Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private Tomador selecionado() {
        int row = tabela.getSelectedRow();
        if (row < 0) return null;
        int id = (Integer) modelo.getValueAt(tabela.convertRowIndexToModel(row), 0);
        return itens.stream().filter(t -> t.getId() == id).findFirst().orElse(null);
    }

    private void alterarBloqueio() {
        Tomador tomador = selecionado();
        if (tomador == null) return;
        if (TomadorDAO.bloquear(tomador.getId(), !tomador.isBloqueado())) recarregar();
        else JOptionPane.showMessageDialog(this, Tradutor.t("borrowers.block_error"),
            Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
    }

    private void editar(Tomador existente) {
        JTextField nome = new JTextField(existente == null ? "" : existente.getNome(), 24);
        JTextField contato = new JTextField(existente == null ? "" : existente.getContato(), 24);
        JTextField email = new JTextField(existente == null ? "" : valor(existente.getEmail()), 24);
        JTextField documento = new JTextField(existente == null ? "" : valor(existente.getDocumento()), 24);
        JTextArea observacoes = new JTextArea(existente == null ? "" : valor(existente.getObservacoes()), 3, 24);
        JPanel panel = new JPanel(new GridLayout(0, 1, 6, 6));
        panel.add(new JLabel(Tradutor.t("borrowers.name"))); panel.add(nome);
        panel.add(new JLabel(Tradutor.t("borrowers.contact"))); panel.add(contato);
        panel.add(new JLabel(Tradutor.t("borrowers.email"))); panel.add(email);
        panel.add(new JLabel(Tradutor.t("borrowers.document"))); panel.add(documento);
        panel.add(new JLabel(Tradutor.t("borrowers.notes"))); panel.add(new JScrollPane(observacoes));
        if (JOptionPane.showConfirmDialog(this, panel,
            Tradutor.t(existente == null ? "borrowers.new_title" : "borrowers.edit_title"),
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE) != JOptionPane.OK_OPTION) return;
        if (nome.getText().isBlank() || contato.getText().isBlank()) return;
        Tomador tomador = existente == null ? new Tomador() : existente;
        tomador.setNome(nome.getText().trim());
        tomador.setContato(contato.getText().trim());
        tomador.setEmail(email.getText().trim());
        tomador.setDocumento(documento.getText().trim());
        tomador.setObservacoes(observacoes.getText().trim());
        boolean ok = existente == null ? TomadorDAO.inserir(tomador) : TomadorDAO.atualizar(tomador);
        if (ok) recarregar();
        else JOptionPane.showMessageDialog(this, Tradutor.t("borrowers.save_error"),
            Tradutor.t("message.error"), JOptionPane.ERROR_MESSAGE);
    }

    private static String valor(String value) {
        return value == null ? "" : value;
    }
}
